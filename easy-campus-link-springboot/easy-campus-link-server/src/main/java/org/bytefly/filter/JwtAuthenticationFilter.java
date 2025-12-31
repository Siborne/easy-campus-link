package org.bytefly.filter;


import cn.hutool.core.util.StrUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;
import org.bytefly.util.JwtUtil;
import org.bytefly.util.ThreadLocalUtil;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * 登录拦截器
 *
 * @author Siborne
 */
@Component
@AllArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final StringRedisTemplate stringRedisTemplate;

    // 定义不需要认证的路径（与 SecurityConfig 中 permitAll 保持一致）
    private static final List<String> EXCLUDED_PATHS = List.of(
            "/user/checkCode",
            "/user/getCheckCode",
            "/user/login",
            "/user/logout",
            "/user/register",
            "/test/",
            "/v2/api-docs/",
            "/v3/api-docs/",
            "/swagger-resources/",
            "/swagger-ui.html",
            "/swagger-ui/",
            "/webjars/",
            "/doc.html",
            "/knife4j/"
    );

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        String requestURI = request.getRequestURI();

        // 判断公开公开路径，直接放行，不校验 Token
        if (isExcludedPath(requestURI)) {
            filterChain.doFilter(request, response);
            return;
        }

        authenticateAndSetSecurityContext(request, response, filterChain);
    }

    /**
     * 认证并设置 SecurityContext
     * @param request
     * @param response
     * @param filterChain
     * @throws IOException
     */
    private void authenticateAndSetSecurityContext(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws IOException {
        String token = request.getHeader("Authorization");

        try {
            // 先判断 Authorization 中是否有 token
            if (token == null || StrUtil.isBlank(token)) {
                // Authorization中没有token
                throw new RuntimeException("Missing token");
            }
            //从redis中获取相同的token
            ValueOperations<String, String> operations = stringRedisTemplate.opsForValue();
            String redisToken = operations.get(token);
            if (redisToken == null) {

                //redisToken已经失效了
                throw new RuntimeException("Token expired or invalid");
            }
            Map<String, Object> claims = JwtUtil.claims(token);
            //把业务数据存到ThreadLocal当中
            ThreadLocalUtil.set(claims);
            // 放行
            filterChain.doFilter(request, response);
        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            // 不放行
            response.getWriter().write("Unauthorized");
            return;
        }finally {
            // 请求结束，清理ThreadLocal
            ThreadLocalUtil.remove();
        }
    }

    /**
     * 判断当前请求路径是否是公开路径
     * @param requestURI
     * @return true:公开路径  false:非公开路径
     */
    private boolean isExcludedPath(String requestURI) {
        for (String excluded : EXCLUDED_PATHS) {
            if (requestURI.equals(excluded) || requestURI.startsWith(excluded)) {
                return true;
            }
        }
        return false;
    }

}

