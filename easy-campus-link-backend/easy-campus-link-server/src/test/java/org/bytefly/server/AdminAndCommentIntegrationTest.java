package org.bytefly.server;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.bytefly.core.domain.entity.AppUser;
import org.bytefly.core.domain.entity.School;
import org.bytefly.core.domain.entity.UserRole;
import org.bytefly.core.mapper.AppUserMapper;
import org.bytefly.core.mapper.SchoolMapper;
import org.bytefly.core.mapper.UserRoleMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AdminAndCommentIntegrationTest {

    @Autowired
    private MockMvc mvc;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private AppUserMapper userMapper;
    @Autowired
    private UserRoleMapper userRoleMapper;
    @Autowired
    private SchoolMapper schoolMapper;

    @Test
    void commentCanBeCreatedListedAndDeleted() throws Exception {
        String token = register("commentUser", "评论用户", 1L);
        String otherToken = register("commentOther", "其他用户", 1L);
        long taskId = createTask(token, "NEED", "评论任务");

        JsonNode comment = json(mvc.perform(post("/api/v1/app/tasks/" + taskId + "/comments")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"content\":\"这是一条评论\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content").value("这是一条评论"))
                .andReturn().getResponse().getContentAsString());
        long commentId = comment.path("data").path("id").asLong();

        mvc.perform(get("/api/v1/app/tasks/" + taskId + "/comments"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].content").value("这是一条评论"));

        mvc.perform(delete("/api/v1/app/tasks/comments/" + commentId)
                        .header("Authorization", "Bearer " + otherToken))
                .andExpect(status().isForbidden());

        mvc.perform(delete("/api/v1/app/tasks/comments/" + commentId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());

        mvc.perform(get("/api/v1/app/tasks/" + taskId + "/comments"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(0));
    }

    @Test
    void platformAdminCanManageConfigAndWritesAudit() throws Exception {
        register("platformAdmin", "平台管理员", 1L);
        long userId = findUser("platformAdmin").getId();
        assignRole(userId, 3L);
        String token = adminLogin("platformAdmin");

        mvc.perform(get("/api/v1/admin/schools")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data[0].name").exists());

        mvc.perform(put("/api/v1/admin/configs/task.max_days")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"value\":\"45\",\"description\":\"联调修改\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.configValue").value("45"));

        mvc.perform(get("/api/v1/admin/audit-logs?page=1&size=20")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.total").value(
                        org.hamcrest.Matchers.greaterThanOrEqualTo(1)));

        mvc.perform(get("/api/v1/admin/rankings/points?period=ALL&limit=10")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").isArray());
    }

    @Test
    void dashboardMetricsContainTrendAndTaskDistribution() throws Exception {
        register("metricsUser", "图表用户", 1L);
        register("metricsAdmin", "图表管理员", 1L);
        String token = login("metricsAdmin");
        createTask(token, "NEED", "图表任务一");
        createTask(token, "OFFER", "图表任务二");

        long adminId = findUser("metricsAdmin").getId();
        assignRole(adminId, 3L);
        String adminToken = adminLogin("metricsAdmin");

        mvc.perform(get("/api/v1/admin/dashboard/metrics")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.trend.length()").value(7))
                .andExpect(jsonPath("$.data.trend[6].day").exists())
                .andExpect(jsonPath("$.data.trend[6].total").value(
                        org.hamcrest.Matchers.greaterThanOrEqualTo(2)))
                .andExpect(jsonPath("$.data.statusDistribution").isArray())
                .andExpect(jsonPath("$.data.typeDistribution").isArray())
                .andExpect(jsonPath("$.data.completionRate").exists());
    }

    @Test
    void schoolAdminCannotOperateAnotherSchool() throws Exception {
        School other = new School();
        other.setName("第二大学");
        other.setStatus("ENABLED");
        other.setMaxTaskDays(30);
        other.setAutoCertification(false);
        other.setDeleted(false);
        other.setCreatedAt(LocalDateTime.now());
        other.setUpdatedAt(LocalDateTime.now());
        schoolMapper.insert(other);

        register("schoolAdmin1", "学校管理员", 1L);
        register("otherSchoolUser", "外校用户", other.getId());
        long adminId = findUser("schoolAdmin1").getId();
        long targetId = findUser("otherSchoolUser").getId();
        assignRole(adminId, 2L);
        String token = adminLogin("schoolAdmin1");

        mvc.perform(post("/api/v1/admin/users/" + targetId + "/disable")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());

        mvc.perform(get("/api/v1/admin/users")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.records[*].schoolId",
                        org.hamcrest.Matchers.everyItem(org.hamcrest.Matchers.is(1))));
    }

    @Test
    void systemConfigControlsAutoConfirmAndUserCanShortenTaskLimit() throws Exception {
        register("configAdmin", "配置管理员", 1L);
        long adminId = findUser("configAdmin").getId();
        assignRole(adminId, 3L);
        String adminToken = adminLogin("configAdmin");

        mvc.perform(put("/api/v1/admin/configs/task.auto_confirm_hours")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"value\":\"72\",\"description\":\"联调自动确认\"}"))
                .andExpect(status().isOk());

        String userToken = register("configUser", "配置用户", 1L);
        long userId = findUser("configUser").getId();
        String expires = LocalDateTime.now().plusDays(5)
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        mvc.perform(post("/api/v1/app/tasks")
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "schoolId", 1,
                                "categoryId", 1,
                                "taskType", "NEED",
                                "title", "配置生效任务",
                                "content", "验证自动确认时长",
                                "rewardPoints", 0,
                                "durationType", "SHORT",
                                "expiresAt", expires))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.autoConfirmHours").value(72));

        mvc.perform(patch("/api/v1/app/users/me")
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nickname\":\"配置用户\",\"maxTaskDays\":2}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.maxTaskDays").value(2));

        String tooLong = LocalDateTime.now().plusDays(3)
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        mvc.perform(post("/api/v1/app/tasks")
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "schoolId", 1,
                                "categoryId", 1,
                                "taskType", "NEED",
                                "title", "超过个人上限",
                                "content", "应该被拒绝",
                                "rewardPoints", 0,
                                "durationType", "SHORT",
                                "expiresAt", tooLong))))
                .andExpect(status().isBadRequest());
    }

    private String register(String account, String nickname, Long schoolId) throws Exception {
        JsonNode result = json(mvc.perform(post("/api/v1/app/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "account", account,
                                "nickname", nickname,
                                "password", "password123",
                                "schoolId", schoolId))))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString());
        return result.path("data").path("token").asText();
    }

    private String login(String account) throws Exception {
        JsonNode result = json(mvc.perform(post("/api/v1/app/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "account", account,
                                "password", "password123"))))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString());
        return result.path("data").path("token").asText();
    }

    private String adminLogin(String account) throws Exception {
        JsonNode result = json(mvc.perform(post("/api/v1/admin/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "account", account,
                                "password", "password123",
                                "captchaKey", "test",
                                "captchaCode", "1234"))))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString());
        return result.path("data").path("token").asText();
    }

    private long createTask(String token, String type, String title) throws Exception {
        JsonNode result = json(mvc.perform(post("/api/v1/app/tasks")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "schoolId", 1,
                                "categoryId", 1,
                                "taskType", type,
                                "title", title,
                                "content", "评论联调",
                                "rewardPoints", 0,
                                "durationType", "SHORT",
                                "expiresAt", LocalDateTime.now().plusDays(1)
                                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")),
                                "imageUrls", java.util.List.of()))))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString());
        return result.path("data").path("id").asLong();
    }

    private AppUser findUser(String account) {
        return userMapper.selectOne(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<AppUser>()
                .eq(AppUser::getAccount, account));
    }

    private void assignRole(long userId, long roleId) {
        UserRole userRole = new UserRole();
        userRole.setUserId(userId);
        userRole.setRoleId(roleId);
        userRoleMapper.insert(userRole);
    }

    private JsonNode json(String value) throws Exception {
        return objectMapper.readTree(value);
    }
}
