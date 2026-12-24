package com.gdg.textalk.global.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI openAPI() {

        Server currentServer = new Server()
                .url("/")
                .description("현재 접속 서버");

        Server productionServer = new Server()
                .url("https://backend-part-production-aad244a2.up.railway.app")
                .description("배포 서버");

        Server localServer = new Server()
                .url("http://localhost:8080")
                .description("로컬 서버");

        Info info = new Info()
                .title("TEXTALK API")
                .version("v1")
                .description("문해력 학습 서비스 TEXTALK 백엔드 API 문서");

        return new OpenAPI()
                .info(info)
                .servers(List.of(
                        currentServer,
                        productionServer,
                        localServer
                ));
    }
}