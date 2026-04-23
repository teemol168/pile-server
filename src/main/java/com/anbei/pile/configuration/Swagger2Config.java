package com.anbei.pile.configuration;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import springfox.documentation.builders.ApiInfoBuilder;
import springfox.documentation.builders.RequestHandlerSelectors;
import springfox.documentation.spi.DocumentationType;
import springfox.documentation.spring.web.plugins.Docket;
import springfox.documentation.swagger2.annotations.EnableSwagger2;

/**
 * @author shuzhong
 * @Description
 * @createTime 2022/2/7 13:00
 *
 * http://localhost:8081/swagger-ui.html
 */
@Configuration
@EnableSwagger2
@ConditionalOnProperty(name = "swagger.enable",havingValue = "true")
public class Swagger2Config {
    @Bean
    public Docket docket(){

        return new Docket(DocumentationType.SWAGGER_2)
                .select()
                .apis(RequestHandlerSelectors.basePackage("com.anbei.pile.controller"))
                .build()
                .apiInfo(new ApiInfoBuilder().title("充电桩 接口文档").build());
    }
}
