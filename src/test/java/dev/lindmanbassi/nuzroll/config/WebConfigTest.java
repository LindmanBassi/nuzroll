package dev.lindmanbassi.nuzroll.config;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class WebConfigTest {

    @Autowired
    private MockMvc mockMvc;

    @Nested
    class addResourceHandlers {

        @Test
        @DisplayName("Deve servir css, js e sprites com cache de um ano")
        void deveServirEstaticosComCacheLongo() throws Exception {

            //Act & Assert
            for (var caminho : new String[]{"/css/app.css", "/js/app.js", "/img/sprites.png"}) {
                mockMvc.perform(get(caminho))
                        .andExpect(status().isOk())
                        .andExpect(header().string(HttpHeaders.CACHE_CONTROL, "max-age=31536000, public"));
            }
        }

        @Test
        @DisplayName("Deve exigir revalidação do index.html")
        void deveRevalidarIndex() throws Exception {

            //Act & Assert
            mockMvc.perform(get("/index.html"))
                    .andExpect(status().isOk())
                    .andExpect(header().string(HttpHeaders.CACHE_CONTROL, containsString("no-cache")))
                    .andExpect(header().doesNotExist(HttpHeaders.LAST_MODIFIED));
        }
    }

    @Nested
    class actuator {

        @Test
        @DisplayName("Deve expor o health check")
        void deveExporHealth() throws Exception {

            //Act & Assert
            mockMvc.perform(get("/actuator/health"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status").value("UP"));
        }

        @Test
        @DisplayName("Deve esconder os demais endpoints do actuator")
        void deveEsconderDemaisEndpoints() throws Exception {

            //Act & Assert
            mockMvc.perform(get("/actuator/env")).andExpect(status().isNotFound());
        }
    }
}
