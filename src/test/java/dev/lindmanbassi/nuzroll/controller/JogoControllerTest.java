package dev.lindmanbassi.nuzroll.controller;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class JogoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Nested
    class listar {

        @Test
        @DisplayName("Deve listar o Sword/Shield com versões, climas, padrões e folha de sprites")
        void deveListarSwordShield() throws Exception {

            //Act & Assert
            mockMvc.perform(get("/api/jogos"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(2))
                    .andExpect(jsonPath("$[0].id").value("swsh"))
                    .andExpect(jsonPath("$[0].versoes", contains("sword", "shield")))
                    .andExpect(jsonPath("$[0].climas.length()").value(9))
                    .andExpect(jsonPath("$[0].tipoCondicao").value("weather"))
                    .andExpect(jsonPath("$[0].metodosPadrao", contains("ow", "grass")))
                    .andExpect(jsonPath("$[0].filtroDeLugar").value(false))
                    .andExpect(jsonPath("$[0].folhaSprites.imagem").value("img/sprites.png"))
                    .andExpect(jsonPath("$[0].folhaSprites.colunas").value(20))
                    .andExpect(jsonPath("$[0].folhaSprites.largura").value(68))
                    .andExpect(jsonPath("$[0].folhaSprites.altura").value(56))
                    .andExpect(jsonPath("$[0].folhaSprites.linhas").value(27));
        }

        @Test
        @DisplayName("Deve listar o Scarlet/Violet com horários, filtro de lugar e folha de sprites")
        void deveListarScarletViolet() throws Exception {

            //Act & Assert
            mockMvc.perform(get("/api/jogos"))
                    .andExpect(jsonPath("$[1].id").value("sv"))
                    .andExpect(jsonPath("$[1].versoes", contains("scarlet", "violet")))
                    .andExpect(jsonPath("$[1].climas", contains("morning", "day", "evening", "night")))
                    .andExpect(jsonPath("$[1].tipoCondicao").value("time"))
                    .andExpect(jsonPath("$[1].metodosPadrao", contains("ow")))
                    .andExpect(jsonPath("$[1].filtroDeLugar").value(true))
                    .andExpect(jsonPath("$[1].folhaSprites.imagem").value("img/sprites-sv.png"))
                    .andExpect(jsonPath("$[1].folhaSprites.largura").value(80))
                    .andExpect(jsonPath("$[1].folhaSprites.altura").value(80))
                    .andExpect(jsonPath("$[1].folhaSprites.linhas").value(28));
        }
    }
}
