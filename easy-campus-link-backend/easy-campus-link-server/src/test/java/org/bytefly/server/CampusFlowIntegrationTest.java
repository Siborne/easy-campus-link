package org.bytefly.server;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.bytefly.core.domain.entity.AppUser;
import org.bytefly.core.mapper.AppUserMapper;
import org.bytefly.core.service.PointsService;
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

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class CampusFlowIntegrationTest {

    @Autowired
    private MockMvc mvc;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private AppUserMapper userMapper;
    @Autowired
    private PointsService pointsService;

    @Test
    void completeNeedTaskFlowAndReview() throws Exception {
        String publisherToken = register("publisher01", "发布者");
        String helperToken = register("helper01", "帮助者");

        long publisherId = userMapper.selectOne(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<AppUser>()
                .eq(AppUser::getAccount, "publisher01")).getId();
        long helperId = userMapper.selectOne(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<AppUser>()
                .eq(AppUser::getAccount, "helper01")).getId();

        String expires = LocalDateTime.now().plusDays(2)
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        JsonNode created = json(mvc.perform(post("/api/v1/app/tasks")
                        .header("Authorization", "Bearer " + publisherToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "schoolId", 1,
                                "categoryId", 1,
                                "taskType", "NEED",
                                "title", "帮忙取快递",
                                "content", "取件码 1234",
                                "rewardPoints", 10,
                                "durationType", "SHORT",
                                "expiresAt", expires,
                                "imageUrls", java.util.List.of()
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andReturn().getResponse().getContentAsString());
        long taskId = created.path("data").path("id").asLong();
        assertThat(taskId).isPositive();

        JsonNode application = json(mvc.perform(post("/api/v1/app/tasks/" + taskId + "/applications")
                        .header("Authorization", "Bearer " + helperToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"message\":\"我可以帮你\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString());
        long applicationId = application.path("data").path("id").asLong();

        mvc.perform(post("/api/v1/app/tasks/" + taskId + "/applications/" + applicationId + "/accept")
                        .header("Authorization", "Bearer " + publisherToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("MATCHED"));

        mvc.perform(post("/api/v1/app/tasks/" + taskId + "/start")
                        .header("Authorization", "Bearer " + helperToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("IN_PROGRESS"));

        mvc.perform(post("/api/v1/app/tasks/" + taskId + "/submit")
                        .header("Authorization", "Bearer " + helperToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("SUBMITTED"));

        mvc.perform(post("/api/v1/app/tasks/" + taskId + "/confirm")
                        .header("Authorization", "Bearer " + publisherToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("COMPLETED"));

        mvc.perform(post("/api/v1/app/tasks/" + taskId + "/reviews")
                        .header("Authorization", "Bearer " + publisherToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"score\":5,\"content\":\"很好\"}"))
                .andExpect(status().isOk());

        mvc.perform(post("/api/v1/app/tasks/" + taskId + "/reviews")
                        .header("Authorization", "Bearer " + helperToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"score\":4,\"content\":\"不错\"}"))
                .andExpect(status().isOk());

        assertThat(pointsService.find(publisherId).getBalance()).isEqualTo(90);
        assertThat(pointsService.find(helperId).getBalance()).isEqualTo(110);
    }

    @Test
    void cannotApplyOwnTaskAndCannotConfirmBeforeSubmit() throws Exception {
        String token = register("solo01", "独行");
        String expires = LocalDateTime.now().plusDays(1)
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        JsonNode created = json(mvc.perform(post("/api/v1/app/tasks")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "schoolId", 1, "categoryId", 1, "taskType", "NEED",
                                "title", "自己的任务", "content", "内容", "rewardPoints", 0,
                                "durationType", "SHORT", "expiresAt", expires
                        ))))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString());
        long taskId = created.path("data").path("id").asLong();
        mvc.perform(post("/api/v1/app/tasks/" + taskId + "/applications")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"message\":\"自己申请\"}"))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/api/v1/app/tasks/" + taskId + "/confirm")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isConflict());
    }

    @Test
    void completeOfferTaskFlowTransfersFrozenPointsToReceiver() throws Exception {
        String helperToken = register("offerHelper", "帮忙者");
        String receiverToken = register("offerReceiver", "需求者");

        long helperId = userMapper.selectOne(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<AppUser>()
                .eq(AppUser::getAccount, "offerHelper")).getId();
        long receiverId = userMapper.selectOne(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<AppUser>()
                .eq(AppUser::getAccount, "offerReceiver")).getId();

        String expires = LocalDateTime.now().plusDays(2)
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        JsonNode created = json(mvc.perform(post("/api/v1/app/tasks")
                        .header("Authorization", "Bearer " + helperToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "schoolId", 1,
                                "categoryId", 1,
                                "taskType", "OFFER",
                                "title", "可以帮拿外卖",
                                "content", "今晚有空，可以顺路带",
                                "rewardPoints", 20,
                                "durationType", "SHORT",
                                "expiresAt", expires,
                                "imageUrls", java.util.List.of()
                        ))))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString());
        long taskId = created.path("data").path("id").asLong();

        JsonNode application = json(mvc.perform(post("/api/v1/app/tasks/" + taskId + "/applications")
                        .header("Authorization", "Bearer " + receiverToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"message\":\"我需要这个帮助\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString());
        long applicationId = application.path("data").path("id").asLong();

        mvc.perform(post("/api/v1/app/tasks/" + taskId + "/applications/" + applicationId + "/accept")
                        .header("Authorization", "Bearer " + helperToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("MATCHED"));

        assertThat(pointsService.find(receiverId).getFrozen()).isEqualTo(20);

        mvc.perform(post("/api/v1/app/tasks/" + taskId + "/start")
                        .header("Authorization", "Bearer " + helperToken))
                .andExpect(status().isOk());

        mvc.perform(post("/api/v1/app/tasks/" + taskId + "/submit")
                        .header("Authorization", "Bearer " + helperToken))
                .andExpect(status().isOk());

        mvc.perform(post("/api/v1/app/tasks/" + taskId + "/confirm")
                        .header("Authorization", "Bearer " + receiverToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("COMPLETED"));

        assertThat(pointsService.find(receiverId).getBalance()).isEqualTo(80);
        assertThat(pointsService.find(receiverId).getFrozen()).isZero();
        assertThat(pointsService.find(helperId).getBalance()).isEqualTo(120);
    }

    @Test
    void cancellingOpenOfferDoesNotMintPoints() throws Exception {
        String token = register("offerCancel", "取消者");
        long userId = userMapper.selectOne(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<AppUser>()
                .eq(AppUser::getAccount, "offerCancel")).getId();
        String expires = LocalDateTime.now().plusDays(1)
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        JsonNode created = json(mvc.perform(post("/api/v1/app/tasks")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "schoolId", 1, "categoryId", 1, "taskType", "OFFER",
                                "title", "无人认领的帮助", "content", "取消测试", "rewardPoints", 15,
                                "durationType", "SHORT", "expiresAt", expires
                        ))))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString());
        long taskId = created.path("data").path("id").asLong();

        mvc.perform(post("/api/v1/app/tasks/" + taskId + "/cancel")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"reason\":\"不需要了\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("CANCELLED"));

        assertThat(pointsService.find(userId).getBalance()).isEqualTo(100);
        assertThat(pointsService.find(userId).getFrozen()).isZero();
    }

    @Test
    void messageWithImagesReturnsAttachmentUrls() throws Exception {
        String senderToken = register("msgSender", "发送者");
        String receiverToken = register("msgReceiver", "接收者");
        long receiverId = userMapper.selectOne(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<AppUser>()
                .eq(AppUser::getAccount, "msgReceiver")).getId();

        JsonNode sent = json(mvc.perform(post("/api/v1/app/messages")
                        .header("Authorization", "Bearer " + senderToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "receiverId", receiverId,
                                "content", "带图消息",
                                "imageUrls", java.util.List.of("https://example.com/a.png")))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.imageUrls[0]").value("https://example.com/a.png"))
                .andReturn().getResponse().getContentAsString());
        long conversationId = sent.path("data").path("conversationId").asLong();

        mvc.perform(get("/api/v1/app/messages/conversations/" + conversationId)
                        .header("Authorization", "Bearer " + receiverToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].content").value("带图消息"))
                .andExpect(jsonPath("$.data[0].imageUrls[0]").value("https://example.com/a.png"));
    }

    private String register(String account, String nickname) throws Exception {
        JsonNode result = json(mvc.perform(post("/api/v1/app/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "account", account,
                                "nickname", nickname,
                                "password", "password123",
                                "schoolId", 1
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andReturn().getResponse().getContentAsString());
        return result.path("data").path("token").asText();
    }

    private JsonNode json(String value) throws Exception {
        return objectMapper.readTree(value);
    }
}
