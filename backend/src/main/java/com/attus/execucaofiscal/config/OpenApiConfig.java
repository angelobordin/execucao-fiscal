package com.attus.execucaofiscal.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI execucaoFiscalOpenApi() {
        return new OpenAPI().info(new Info()
                .title("API de Execucao Fiscal")
                .description("Gestao de inscricoes em divida ativa (CDA) e do fluxo de execucao fiscal")
                .version("v1"));
    }
}
