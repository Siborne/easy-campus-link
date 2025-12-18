package org.bytefly.handle;

import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.formula.functions.T;
import org.bytefly.constant.MessageConstant;
import org.bytefly.result.Result;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;

/**
 * 全局异常处理类
 * @author Siborne
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(Exception.class)
    public Result<T> handleException(Exception e) {
        log.error("Exception message: {}", e.getMessage());
        return Result.error(StringUtils.hasLength(e.getMessage()) ? e.getMessage() : MessageConstant.OPERATION_ERROR);
    }

    //设置静态资源映射
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/doc.html").addResourceLocations("classpath:/META-INF/resources/");
        registry.addResourceHandler("/favicon.ico").addResourceLocations("classpath:/META-INF/resources/");
        registry.addResourceHandler("/webjars/**").addResourceLocations("classpath:/META-INF/resources/webjars/");
        registry.addResourceHandler("/v3/**").addResourceLocations("classpath:/META-INF/resources/v3/");
    }

}
