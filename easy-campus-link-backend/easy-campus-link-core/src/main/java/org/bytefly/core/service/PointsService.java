package org.bytefly.core.service;

import lombok.RequiredArgsConstructor;
import org.bytefly.common.error.BusinessException;
import org.bytefly.common.error.ErrorCode;
import org.bytefly.core.domain.entity.PointsAccount;
import org.bytefly.core.domain.entity.PointsLedger;
import org.bytefly.core.domain.enums.PointsEntryType;
import org.bytefly.core.mapper.PointsAccountMapper;
import org.bytefly.core.mapper.PointsLedgerMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class PointsService {

    private final PointsAccountMapper accountMapper;
    private final PointsLedgerMapper ledgerMapper;
    private final SystemConfigService systemConfigService;

    @Transactional
    public void createInitialAccount(Long userId) {
        int initialPoints = systemConfigService.intValue("user.initial_points", 100);
        PointsAccount account = new PointsAccount();
        account.setUserId(userId);
        account.setBalance(initialPoints);
        account.setFrozen(0);
        account.setTotalEarned(initialPoints);
        account.setTotalSpent(0);
        account.setUpdatedAt(LocalDateTime.now());
        accountMapper.insert(account);
        writeLedger(userId, null, PointsEntryType.INITIAL, initialPoints, initialPoints, 0,
                "新用户初始积分");
    }

    @Transactional
    public void freeze(Long userId, Long taskId, int amount) {
        if (amount <= 0) {
            return;
        }
        PointsAccount account = getForUpdate(userId);
        if (account.getBalance() < amount) {
            throw new BusinessException(ErrorCode.INSUFFICIENT_POINTS);
        }
        int balance = account.getBalance() - amount;
        int frozen = account.getFrozen() + amount;
        update(account, balance, frozen, account.getTotalEarned(), account.getTotalSpent());
        writeLedger(userId, taskId, PointsEntryType.FREEZE, -amount, balance, frozen, "发布任务冻结积分");
    }

    @Transactional
    public void release(Long userId, Long taskId, int amount, String note) {
        if (amount <= 0) {
            return;
        }
        PointsAccount account = getForUpdate(userId);
        int balance = account.getBalance() + amount;
        int frozen = Math.max(0, account.getFrozen() - amount);
        update(account, balance, frozen, account.getTotalEarned(), account.getTotalSpent());
        writeLedger(userId, taskId, PointsEntryType.RELEASE, amount, balance, frozen, note);
    }

    @Transactional
    public void transfer(Long fromUserId, Long toUserId, Long taskId, int amount) {
        transfer(fromUserId, toUserId, taskId, amount, true);
    }

    @Transactional
    public void transfer(Long fromUserId, Long toUserId, Long taskId, int amount, boolean frozen) {
        if (amount <= 0) {
            return;
        }
        if (fromUserId.equals(toUserId)) {
            PointsAccount account = getForUpdate(fromUserId);
            int released = frozen ? Math.max(0, account.getFrozen() - amount) : account.getFrozen();
            update(account, account.getBalance(), released, account.getTotalEarned(), account.getTotalSpent());
            writeLedger(fromUserId, taskId, PointsEntryType.RELEASE, 0,
                    account.getBalance(), released, "任务双方为同一人，解冻悬赏积分");
            return;
        }
        PointsAccount from = getForUpdate(fromUserId);
        PointsAccount to = getForUpdate(toUserId);
        accountMapper.updateAccount(fromUserId, from.getBalance(),
                Math.max(0, from.getFrozen() - amount), from.getTotalEarned(),
                from.getTotalSpent() + amount, LocalDateTime.now());
        writeLedger(fromUserId, taskId, PointsEntryType.TRANSFER_OUT, 0, from.getBalance(),
                Math.max(0, from.getFrozen() - amount),
                frozen ? "任务完成转出冻结积分" : "任务完成线下结算记录");

        accountMapper.updateAccount(toUserId, to.getBalance() + amount, to.getFrozen(),
                to.getTotalEarned() + amount, to.getTotalSpent(), LocalDateTime.now());
        writeLedger(toUserId, taskId, PointsEntryType.TRANSFER_IN, amount, to.getBalance() + amount,
                to.getFrozen(), "完成任务获得积分");
    }

    public PointsAccount find(Long userId) {
        PointsAccount account = accountMapper.selectByUserId(userId);
        if (account == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "积分账户不存在");
        }
        return account;
    }

    public int maxRewardPoints() {
        return Math.min(50, Math.max(0, systemConfigService.intValue("task.max_reward_points", 50)));
    }

    @Transactional
    public void adjust(Long userId, int amount, String note) {
        if (amount == 0) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "调整积分不能为 0");
        }
        PointsAccount account = getForUpdate(userId);
        int balance = account.getBalance() + amount;
        if (balance < 0) {
            throw new BusinessException(ErrorCode.INSUFFICIENT_POINTS);
        }
        int earned = amount > 0 ? account.getTotalEarned() + amount : account.getTotalEarned();
        int spent = amount < 0 ? account.getTotalSpent() + Math.abs(amount) : account.getTotalSpent();
        update(account, balance, account.getFrozen(), earned, spent);
        writeLedger(userId, null,
                amount > 0 ? PointsEntryType.TRANSFER_IN : PointsEntryType.TRANSFER_OUT,
                amount, balance, account.getFrozen(),
                note == null || note.isBlank() ? "管理员调整积分" : note);
    }

    private PointsAccount getForUpdate(Long userId) {
        PointsAccount account = accountMapper.selectForUpdate(userId);
        if (account == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "积分账户不存在");
        }
        if (account.getUserId() == null) {
            account.setUserId(userId);
        }
        return account;
    }

    private void update(PointsAccount account, int balance, int frozen, int earned, int spent) {
        account.setBalance(balance);
        account.setFrozen(frozen);
        account.setTotalEarned(earned);
        account.setTotalSpent(spent);
        account.setUpdatedAt(LocalDateTime.now());
        int updated = accountMapper.updateAccount(account.getUserId(), balance, frozen,
                earned, spent, account.getUpdatedAt());
        if (updated == 0) {
            throw new BusinessException(ErrorCode.CONFLICT, "积分账户更新失败，请重试");
        }
    }

    private void writeLedger(Long userId, Long taskId, PointsEntryType type, int amount,
                             int balanceAfter, int frozenAfter, String note) {
        PointsLedger ledger = new PointsLedger();
        ledger.setUserId(userId);
        ledger.setTaskId(taskId);
        ledger.setEntryType(type.name());
        ledger.setAmount(amount);
        ledger.setBalanceAfter(balanceAfter);
        ledger.setFrozenAfter(frozenAfter);
        ledger.setNote(note);
        ledger.setCreatedAt(LocalDateTime.now());
        ledgerMapper.insert(ledger);
    }
}
