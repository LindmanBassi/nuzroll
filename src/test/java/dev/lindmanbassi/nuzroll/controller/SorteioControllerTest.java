package dev.lindmanbassi.nuzroll.controller;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.util.random.RandomGenerator;

import static org.hamcrest.Matchers.closeTo;
import static org.hamcrest.Matchers.contains;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class SorteioControllerTest {

    private static final String SORTEIOS = "/api/jogos/{jogo}/areas/{areaId}/sorteios";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RandomGenerator randomGenerator;

    @BeforeEach
    void setUp() {
        when(randomGenerator.nextDouble()).thenReturn(0.46);
    }

    private ResultActions sortear(String areaId, String corpo) throws Exception {
        return sortear("swsh", areaId, corpo);
    }

    private ResultActions sortear(String jogo, String areaId, String corpo) throws Exception {
        return mockMvc.perform(post(SORTEIOS, jogo, areaId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(corpo));
    }

    @Nested
    class sortear {

        @Test
        @DisplayName("Deve sortear o Pokémon da faixa do número gerado e devolver a lista da roleta")
        void deveSortearComGeradorFixo() throws Exception {

            //Act & Assert
            sortear("route-1", """
                    {"versao": "sword", "clima": "any", "metodos": ["ow", "grass"], "modo": "weighted"}
                    """)
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.indice").value(1))
                    .andExpect(jsonPath("$.encontros[1].especie").value("Blipbug"))
                    .andExpect(jsonPath("$.encontros[0].probabilidade", closeTo(0.45, 1e-9)))
                    .andExpect(jsonPath("$.climas", contains("normal")))
                    .andExpect(jsonPath("$.metodos", contains("ow", "grass")));
        }

        @Test
        @DisplayName("Deve sortear no Scarlet/Violet com horário, lugar e métodos")
        void deveSortearNoScarletViolet() throws Exception {

            //Act & Assert
            sortear("sv", "south-province-area-one", """
                    {"versao": "scarlet", "clima": "any", "lugar": "Pradaria", "metodos": ["ow"]}
                    """)
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.indice").value(2))
                    .andExpect(jsonPath("$.encontros[2].especie").value("Hoppip"))
                    .andExpect(jsonPath("$.encontros.length()").value(8))
                    .andExpect(jsonPath("$.metodos", contains("ow")));
        }

        @Test
        @DisplayName("Deve devolver a lista traduzida quando o idioma for inglês")
        void deveTraduzirListaEmIngles() throws Exception {

            //Act & Assert
            mockMvc.perform(post(SORTEIOS, "sv", "south-province-area-one")
                            .param("idioma", "en")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {"versao": "scarlet", "lugar": "Pradaria", "metodos": ["ow"]}
                                    """))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.indice").value(2))
                    .andExpect(jsonPath("$.encontros[2].especie").value("Hoppip"))
                    .andExpect(jsonPath("$.encontros[2].lugares", contains("Grassland")));
        }

        @Test
        @DisplayName("Deve usar os filtros padrão e devolver a mesma lista do GET de encontros")
        void deveDevolverMesmaListaDoGet() throws Exception {

            //Arrange
            var listaDoGet = mockMvc.perform(get("/api/jogos/swsh/areas/{areaId}/encontros", "route-1"))
                    .andReturn().getResponse().getContentAsString();

            //Act
            var sorteio = sortear("route-1", "{}")
                    .andExpect(status().isOk())
                    .andReturn().getResponse().getContentAsString();

            //Assert
            assertEquals((Object) JsonPath.read(listaDoGet, "$.encontros"), JsonPath.read(sorteio, "$.encontros"));
            assertEquals((Object) JsonPath.read(listaDoGet, "$.climas"), JsonPath.read(sorteio, "$.climas"));
            assertEquals((Object) JsonPath.read(listaDoGet, "$.metodos"), JsonPath.read(sorteio, "$.metodos"));
        }

        @Test
        @DisplayName("Deve retornar 422 quando nenhum Pokémon aparecer com os filtros")
        void deveRetornar422QuandoListaVazia() throws Exception {

            //Act & Assert
            sortear("sv", "mossfell-confluence", """
                    {"lugar": "Área rochosa", "clima": "evening", "metodos": ["water"]}
                    """)
                    .andExpect(status().isUnprocessableContent())
                    .andExpect(jsonPath("$.detail").value("Nenhum Pokémon aparece com esses filtros. Escolha outro lugar ou marque outro tipo de encontro"));
        }

        @Test
        @DisplayName("Deve retornar 400 quando algum filtro for inválido")
        void deveRetornar400QuandoFiltroInvalido() throws Exception {

            //Act & Assert
            sortear("route-1", """
                    {"versao": "pearl", "modo": "hardcore"}
                    """)
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$['campos-invalidos'].length()").value(2));
        }

        @Test
        @DisplayName("Deve retornar 400 quando o corpo estiver malformado")
        void deveRetornar400QuandoCorpoMalformado() throws Exception {

            //Act & Assert
            sortear("route-1", "{\"versao\": ")
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.title").value("Requisição inválida"));
        }

        @Test
        @DisplayName("Deve retornar 404 quando a área não existir")
        void deveRetornar404QuandoAreaInexistente() throws Exception {

            //Act & Assert
            sortear("route-99", "{}")
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.detail").value("Área não encontrada"));
        }

        @Test
        @DisplayName("Deve retornar 404 quando o jogo não existir")
        void deveRetornar404QuandoJogoInexistente() throws Exception {

            //Act & Assert
            sortear("bdsp", "route-1", "{}")
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.detail").value("Jogo não encontrado"));
        }
    }
}
