package org.bytefly.core.service;

import org.bytefly.core.domain.entity.PointsAccount;
import org.bytefly.core.domain.entity.PointsLedger;
import org.bytefly.core.mapper.PointsAccountMapper;
import org.bytefly.core.mapper.PointsLedgerMapper;
import org.bytefly.common.error.BusinessException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PointsServiceTest {

    @Mock
    private PointsAccountMapper accountMapper;
    @Mock
    private PointsLedgerMapper ledgerMapper;
    @Mock
    private SystemConfigService systemConfigService;

    private PointsService service;

    @BeforeEach
    void setUp() {
        service = new PointsService(accountMapper, ledgerMapper, systemConfigService);
        lenient().when(systemConfigService.intValue(any(), anyInt()))
                .thenAnswer(invocation -> invocation.getArgument(1));
    }

    @Test
    void freezeMovesBalanceToFrozenAndWritesLedger() {
        PointsAccount account = account(100, 0);
        when(accountMapper.selectForUpdate(1L)).thenReturn(account);
        when(accountMapper.updateAccount(any(), anyInt(), anyInt(), anyInt(), anyInt(), any()))
                .thenReturn(1);

        service.freeze(1L, 10L, 30);

        assertThat(account.getBalance()).isEqualTo(70);
        assertThat(account.getFrozen()).isEqualTo(30);
        ArgumentCaptor<PointsLedger> captor = ArgumentCaptor.forClass(PointsLedger.class);
        verify(ledgerMapper).insert(captor.capture());
        verify(accountMapper).updateAccount(eq(1L), eq(70), eq(30), eq(100), eq(0), any());
        assertThat(captor.getValue().getEntryType()).isEqualTo("FREEZE");
        assertThat(captor.getValue().getAmount()).isEqualTo(-30);
    }

    @Test
    void freezeFailsWhenInsufficientBalance() {
        when(accountMapper.selectForUpdate(1L)).thenReturn(account(10, 0));
        assertThatThrownBy(() -> service.freeze(1L, 10L, 50))
                .isInstanceOf(BusinessException.class);
        verify(ledgerMapper, never()).insert(any(PointsLedger.class));
    }

    @Test
    void transferUnfreezesAndCreditsReceiver() {
        PointsAccount publisher = account(70, 30);
        PointsAccount helper = account(2L, 100, 0);
        when(accountMapper.selectForUpdate(1L)).thenReturn(publisher);
        when(accountMapper.selectForUpdate(2L)).thenReturn(helper);
        when(accountMapper.updateAccount(any(), anyInt(), anyInt(), anyInt(), anyInt(), any()))
                .thenReturn(1);

        service.transfer(1L, 2L, 10L, 30);

        verify(ledgerMapper, times(2)).insert(any(PointsLedger.class));
        verify(accountMapper).updateAccount(eq(1L), eq(70), eq(0), eq(100), eq(30), any());
        verify(accountMapper).updateAccount(eq(2L), eq(130), eq(0), eq(130), eq(0), any());
    }

    private PointsAccount account(int balance, int frozen) {
        return account(1L, balance, frozen);
    }

    private PointsAccount account(Long userId, int balance, int frozen) {
        PointsAccount account = new PointsAccount();
        account.setUserId(userId);
        account.setBalance(balance);
        account.setFrozen(frozen);
        account.setTotalEarned(100);
        account.setTotalSpent(0);
        return account;
    }
}
