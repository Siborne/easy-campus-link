package org.bytefly.server;

import org.bytefly.core.domain.entity.AppUser;
import org.bytefly.core.mapper.AppUserMapper;
import org.bytefly.core.service.AuthService;
import org.bytefly.core.service.PointsService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
class PointsTransferIntegrationTest {

    @Autowired
    private AuthService authService;
    @Autowired
    private PointsService pointsService;
    @Autowired
    private AppUserMapper userMapper;

    @Test
    void freezeThenTransferMovesPoints() {
        AppUser from = authService.register("diagFrom", "诊断甲", "password123", 1L);
        AppUser to = authService.register("diagTo", "诊断乙", "password123", 1L);
        pointsService.freeze(from.getId(), 999L, 30);
        assertThat(pointsService.find(from.getId()).getFrozen()).isEqualTo(30);
        pointsService.transfer(from.getId(), to.getId(), 999L, 30, true);
        assertThat(pointsService.find(from.getId()).getBalance()).isEqualTo(70);
        assertThat(pointsService.find(from.getId()).getFrozen()).isZero();
        assertThat(pointsService.find(to.getId()).getBalance()).isEqualTo(130);
    }
}

