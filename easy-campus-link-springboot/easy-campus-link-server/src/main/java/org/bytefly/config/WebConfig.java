package org.bytefly.config;

import lombok.extern.slf4j.Slf4j;
import org.bytefly.interceptor.LoginInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web配置类
 * @author Siborne
 */
@Slf4j
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Autowired
    private LoginInterceptor loginInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(loginInterceptor)
                .excludePathPatterns(
                        "/test/*",
                        "/user/checkCode",
                        "/user/login",
                        "/user/register",
                        // Knife4j/Swagger 排除路径
                        "/v2/api-docs/**",
                        "/v3/api-docs/**",
                        "/swagger-resources/**",
                        "/swagger-ui.html",
                        "/swagger-ui/**",
                        "/webjars/**",
                        "/doc.html",
                        "/doc.html#",
                        "/doc.html#/**",
                        "/knife4j/**",
                        "/swagger-resources/**",
                        "/**/v2/api-docs" ,
                        "/webjars/**"
                );
    }


}
