package dev.lindmanbassi.nuzroll.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI openApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Nuzroll API")
                        .description("Encontros de cada área de Pokémon Sword/Shield e Scarlet/Violet, com as chances de cada Pokémon, e sorteio para o Nuzlocke.")
                        .version("v1"));
    }
}
