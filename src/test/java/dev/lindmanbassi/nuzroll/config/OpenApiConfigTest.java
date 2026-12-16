package dev.lindmanbassi.nuzroll.config;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasItems;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class OpenApiConfigTest {

    @Autowired
    private MockMvc mockMvc;

    @Nested
    class openApi {

        @Test
        @DisplayName("Deve documentar a API com título e endpoints")
        void deveDocumentarApi() throws Exception {

            //Act & Assert
            mockMvc.perform(get("/v3/api-docs"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.info.title").value("Nuzroll API"))
                    .andExpect(jsonPath("$.paths['/api/jogos/{jogo}/areas/{areaId}/sorteios'].post").exists());
        }

        @Test
        @DisplayName("Deve mostrar os filtros de encontros como parâmetros separados")
        void deveMostrarFiltrosComoParametrosSeparados() throws Exception {

            //Act & Assert
            mockMvc.perform(get("/v3/api-docs"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.paths['/api/jogos/{jogo}/areas/{areaId}/encontros'].get.parameters[*].name")
                            .value(hasItems("versao", "clima", "lugar", "metodos", "modo")));
        }

        @Test
        @DisplayName("Deve servir a página do Swagger")
        void deveServirSwaggerUi() throws Exception {

            //Act & Assert
            mockMvc.perform(get("/swagger-ui/index.html"))
                    .andExpect(status().isOk());
        }
    }
}
