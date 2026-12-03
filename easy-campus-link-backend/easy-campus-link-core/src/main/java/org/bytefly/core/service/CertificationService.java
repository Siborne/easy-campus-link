package org.bytefly.core.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.bytefly.common.error.BusinessException;
import org.bytefly.common.error.ErrorCode;
import org.bytefly.core.domain.entity.AppUser;
import org.bytefly.core.domain.entity.School;
import org.bytefly.core.domain.entity.StudentCertification;
import org.bytefly.core.domain.enums.CertificationStatus;
import org.bytefly.core.mapper.AppUserMapper;
import org.bytefly.core.mapper.StudentCertificationMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class CertificationService {

    private final StudentCertificationMapper certificationMapper;
    private final AppUserMapper userMapper;
    private final SchoolService schoolService;
    private final NotificationService notificationService;

    @Transactional
    public StudentCertification submit(Long userId, Long schoolId, String studentNo,
                                       String realName, String className, String evidenceUrl) {
        School school = schoolService.requireSchool(schoolId);
        AppUser user = userMapper.selectById(userId);
        long active = certificationMapper.selectCount(new LambdaQueryWrapper<StudentCertification>()
                .eq(StudentCertification::getUserId, userId)
                .in(StudentCertification::getStatus,
                        CertificationStatus.PENDING.name(), CertificationStatus.APPROVED.name()));
        if (active > 0) {
            throw new BusinessException(ErrorCode.CONFLICT, "已有待审核或已通过的认证");
        }
        StudentCertification certification = new StudentCertification();
        certification.setUserId(userId);
        certification.setSchoolId(schoolId);
        certification.setStudentNo(studentNo.trim());
        certification.setRealName(realName.trim());
        certification.setClassName(className);
        certification.setEvidenceUrl(evidenceUrl);
        certification.setStatus(Boolean.TRUE.equals(school.getAutoCertification())
                ? CertificationStatus.APPROVED.name()
                : CertificationStatus.PENDING.name());
        certification.setCreatedAt(LocalDateTime.now());
        certification.setUpdatedAt(LocalDateTime.now());
        certificationMapper.insert(certification);
        user.setSchoolId(schoolId);
        user.setCertificationStatus(certification.getStatus());
        userMapper.updateById(user);
        return certification;
    }

    @Transactional
    public void review(Long certificationId, Long reviewerId, boolean approved, String note) {
        StudentCertification certification = certificationMapper.selectById(certificationId);
        if (certification == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "认证申请不存在");
        }
        certification.setStatus(approved ? CertificationStatus.APPROVED.name() : CertificationStatus.REJECTED.name());
        certification.setReviewNote(note);
        certification.setReviewedBy(reviewerId);
        certification.setReviewedAt(LocalDateTime.now());
        certification.setUpdatedAt(LocalDateTime.now());
        certificationMapper.updateById(certification);

        AppUser user = userMapper.selectById(certification.getUserId());
        user.setCertificationStatus(certification.getStatus());
        userMapper.updateById(user);
        notificationService.send(user.getId(), "CERTIFICATION",
                approved ? "学生认证已通过" : "学生认证未通过",
                note == null ? "认证状态已更新" : note,
                "CERTIFICATION", certificationId);
    }

    public StudentCertification latest(Long userId) {
        return certificationMapper.selectOne(new LambdaQueryWrapper<StudentCertification>()
                .eq(StudentCertification::getUserId, userId)
                .orderByDesc(StudentCertification::getId)
                .last("LIMIT 1"));
    }
}
