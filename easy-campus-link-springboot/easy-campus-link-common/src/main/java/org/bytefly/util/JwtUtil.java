package org.bytefly.util;

import io.jsonwebtoken.*;
import org.bytefly.constant.JwtClaimsConstant;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Date;
import java.util.Map;

/**
 * JWT工具类
 * @author Siborne
 */
public class JwtUtil {
    private static final String SECRET = "easy-campus-aid";
    //创建一个jwt密钥 加密和解密都需要用这个玩意
    private static final SecretKey KEY = Jwts.SIG.HS256.key()
            .random(new SecureRandom(SECRET.getBytes(StandardCharsets.UTF_8)))
            .build();

    //7天
    //private static final long DEFAULT_EXPIRE = 1000 * 60 * 60 * 24 * 7L;
    //2小时
    private static final long DEFAULT_EXPIRE = 1000L * 60 * 60 * 2;
    private static final String JWT_ID = "rQRk$yN:7%*Bw}A_A-]M~4#;yGa:a_F{";
    private static final String ISSUER = "Siborne";

    private static final Logger log = LoggerFactory.getLogger(JwtUtil.class);

    /**
     * 使用默认过期时间（7天），生成一个JWT
     *
     * @param username 用户名
     * @param claims   JWT中的数据
     * @return token值
     */
    public static String createToken(String username, Map<String, Object> claims) {
        return createToken(username, claims, DEFAULT_EXPIRE);
    }


    /**
     * 生成token
     *
     * @param username 用户名
     * @param claims   请求体数据
     * @param expire   过期时间 单位：毫秒
     * @return token
     */
    public static String createToken(String username, Map<String, Object> claims, Long expire) {
        JwtBuilder builder = Jwts.builder();
        Date now = new Date();

        //生成token
        //id 这个可以不填，但是建议填
        builder.id(JWT_ID)
                //签发者
                .issuer(ISSUER)
                //数据
                .claims(claims)
                //主题
                .subject(username)
                //签发时间
                .issuedAt(now)
                //过期时间
                .expiration(new Date(now.getTime() + expire))
                //签名方式
                .signWith(KEY);
        builder.header()
                .add("type", "JWT")
                .add("alg", "HS256");
        return builder.compact();
    }

    /**
     * 解析GlobalExceptionHandlertoken 例如：claims:{jti=rQRk$yN:7%*Bw}A_A-]M~4#;yGa:a_F{, iss=Siborne, nickname=wangba, sub=wangba, iat=1746108610, exp=1746713410}
     *
     * @param token jwt token
     * @return Claims
     */
    public static Claims claims(String token) {
        try {
            Jws<Claims> jws = Jwts.parser()
                    .verifyWith(KEY)
                    .build()
                    .parseSignedClaims(token);
            return jws.getPayload();
        } catch (Exception e) {
            if (e instanceof ExpiredJwtException) {
                //现在不需要使用 claims.getExpiration().before(new Date());
                // 判断JWT是否过期了 如果过期会抛出ExpiredJwtException异常
                log.error(JwtClaimsConstant.TOKEN_OVER_TIME);
            }
            if (e instanceof JwtException) {
                log.error(JwtClaimsConstant.TOKEN_LOSE_EFFICACY + "{}", e);
            }
            log.error(JwtClaimsConstant.TOKEN_PARSING_FAILED + "{}", e);
            throw new RuntimeException(e);
        }
    }

    /**
     * 获取jwt头部信息
     *
     * @param token 身份状态校验
     * @return token的头部信息 例如 header:{type=JWT, alg=HS256}
     */
    public static JwsHeader header(String token) {
        try {
            Jws<Claims> jws = Jwts.parser()
                    .verifyWith(KEY)
                    .build()
                    .parseSignedClaims(token);
            return jws.getHeader();
        } catch (Exception e) {
            if (e instanceof ExpiredJwtException) {
                //现在不需要使用 claims.getExpiration().before(new Date());
                // 判断JWT是否过期了 如果过期会抛出ExpiredJwtException异常
                log.error(JwtClaimsConstant.TOKEN_OVER_TIME);
            }
            if (e instanceof JwtException) {
                log.error(JwtClaimsConstant.TOKEN_LOSE_EFFICACY + "{}", e);
            }
            log.error(JwtClaimsConstant.TOKEN_PARSING_FAILED + "{}", e);
            throw new RuntimeException(e);
        }
    }

    private JwtUtil() {
    }

}
