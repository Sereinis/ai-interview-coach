package com.realproject.aicoach.common.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.info.License;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
@OpenAPIDefinition(
        info = @Info(
                title = "AI Interview Coach API",
                version = "v1",
                description = "AI 知识库问答与模拟面试系统的前后端联调契约",
                contact = @Contact(name = "AI Interview Coach"),
                license = @License(name = "Portfolio Project")))
@SecurityScheme(
        name = OpenApiConfig.BEARER_AUTH,
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT",
        description = "登录后填写 Access Token，无需输入 Bearer 前缀")
public class OpenApiConfig {

    public static final String BEARER_AUTH = "bearerAuth";
}
