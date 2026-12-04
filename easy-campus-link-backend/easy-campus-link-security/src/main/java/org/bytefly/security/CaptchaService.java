package org.bytefly.security;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.security.SecureRandom;
import java.time.Duration;
import java.util.Base64;

@Service
public class CaptchaService {

    private static final String ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final SecureRandom RANDOM = new SecureRandom();
    private final StringRedisTemplate redis;
    private final String devCode;

    public CaptchaService(StringRedisTemplate redis,
                          @Value("${app.captcha.dev-code:}") String devCode) {
        this.redis = redis;
        this.devCode = devCode;
    }

    public CaptchaResult create(String key) {
        StringBuilder code = new StringBuilder();
        for (int i = 0; i < 4; i++) {
            code.append(ALPHABET.charAt(RANDOM.nextInt(ALPHABET.length())));
        }
        redis.opsForValue().set("captcha:" + key, code.toString(), Duration.ofMinutes(5));
        return new CaptchaResult(key, "data:image/png;base64," + render(code.toString()));
    }

    public boolean verify(String key, String input) {
        if (key == null || input == null) {
            return false;
        }
        String normalizedInput = input.trim();
        boolean devCodeMatched = devCode != null
                && !devCode.isBlank()
                && devCode.equalsIgnoreCase(normalizedInput);
        String expected = redis.opsForValue().get("captcha:" + key);
        redis.delete("captcha:" + key);
        return devCodeMatched || (expected != null && expected.equalsIgnoreCase(normalizedInput));
    }

    private String render(String code) {
        BufferedImage image = new BufferedImage(140, 48, BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics = image.createGraphics();
        graphics.setColor(new Color(246, 248, 250));
        graphics.fillRect(0, 0, 140, 48);
        graphics.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 28));
        for (int i = 0; i < code.length(); i++) {
            graphics.setColor(new Color(30 + RANDOM.nextInt(120),
                    60 + RANDOM.nextInt(120), 80 + RANDOM.nextInt(100)));
            graphics.drawString(String.valueOf(code.charAt(i)), 14 + i * 28, 34);
        }
        graphics.setColor(new Color(180, 190, 200));
        for (int i = 0; i < 4; i++) {
            graphics.setStroke(new BasicStroke(1.2f));
            graphics.drawLine(RANDOM.nextInt(140), RANDOM.nextInt(48),
                    RANDOM.nextInt(140), RANDOM.nextInt(48));
        }
        graphics.dispose();
        try (ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            ImageIO.write(image, "png", output);
            return Base64.getEncoder().encodeToString(output.toByteArray());
        } catch (IOException exception) {
            throw new IllegalStateException("验证码生成失败", exception);
        }
    }

    public record CaptchaResult(String key, String image) {
    }
}
