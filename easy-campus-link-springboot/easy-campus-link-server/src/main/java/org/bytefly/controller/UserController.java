package org.bytefly.controller;

import cn.hutool.captcha.CaptchaUtil;
import cn.hutool.captcha.LineCaptcha;
import cn.hutool.core.util.StrUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.bytefly.result.Result;
import org.bytefly.vo.CheckCodeVO;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

import static org.bytefly.constant.RedisConstant.REDIS_EXPIRE_TIME_5MINUTES;
import static org.bytefly.constant.RedisConstant.REDIS_KEY_USER_KAPTCHA;

@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
@Validated
@Tag(name = "用户模块", description = "用户操作模块")
@Slf4j
public class UserController {

    private final StringRedisTemplate stringRedisTemplate;

    @PostMapping("/login")
    public Result login() {
        return Result.success("登录成功");
    }

    @PostMapping("/register")
    public Result register() {
        return Result.success("注册成功");
    }

    @PostMapping("/logout")
    public Result logout() {
        return Result.success("登出成功");
    }

    /**
     * 获取验证码
     *
     * @return 验证码对象
     */
    @Operation(summary = "获取验证码")
    @GetMapping("/getCheckCode")
    public Result<CheckCodeVO> getCheckCode() {
        //生成验证码key
        String codeCodeKey = REDIS_KEY_USER_KAPTCHA + UUID.randomUUID().toString();
        //生成验证码
        LineCaptcha lineCaptcha = CaptchaUtil.createLineCaptcha(200, 100);
        String text = lineCaptcha.getCode().toLowerCase();
        log.info("文字验证码为:" + text);
        //存入到redis
        stringRedisTemplate.opsForValue().set(codeCodeKey, text, REDIS_EXPIRE_TIME_5MINUTES);
        String checkCodeBase64 = "data:image/jpg;base64," + lineCaptcha.getImageBase64();
        CheckCodeVO checkCodeVO = CheckCodeVO.builder().checkCodeKey(codeCodeKey).checkCodeBase64(checkCodeBase64).build();
        return Result.success(checkCodeVO);
    }

    /**
     * 验证码验证
     *
     * @param checkCodeKey 验证码key
     * @param text         验证码
     * @return 验证结果
     */
    @Operation(summary = "判断验证码是否正确")
    private boolean checkCode(String checkCodeKey, String text) {
        String checkCode = stringRedisTemplate.opsForValue().get(checkCodeKey);
        String checkText = text.toLowerCase();
        boolean flag ;
        if (StrUtil.isEmpty(checkCode) || !checkText.equals(checkCode)) {
            flag = false;
        } else {
            flag = true;
        }
        stringRedisTemplate.delete(checkCodeKey);
        return flag;
    }

}
