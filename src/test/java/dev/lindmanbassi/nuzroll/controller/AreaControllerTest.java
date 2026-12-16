package dev.lindmanbassi.nuzroll.controller;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class AreaControllerTest {

    private static final String AREAS = "/api/jogos/{jogo}/areas";
    private static final String ENCONTROS = "/api/jogos/{jogo}/areas/{areaId}/encontros";

    @Autowired
    private MockMvc mockMvc;

    @Nested
    class listar {

        @Test
        @DisplayName("Deve listar as 81 áreas do Sword/Shield: as 46 do jogo base em ordem e depois as das DLCs")
        void deveListarAreasEmOrdem() throws Exception {

            //Act & Assert
            mockMvc.perform(get(AREAS, "swsh"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(81))
                    .andExpect(jsonPath("$[0].id").value("route-1"))
                    .andExpect(jsonPath("$[0].nome").value("Rota 1"))
                    .andExpect(jsonPath("$[0].grupo").value("Rotas"))
                    .andExpect(jsonPath("$[45].id").value("route-2-lakeside"))
                    .andExpect(jsonPath("$[46].nome").value("Fields of Honor (DLC - The Isle of Armor)"))
                    .andExpect(jsonPath("$[46].dlc").value("The Isle of Armor"));
        }

        @Test
        @DisplayName("Deve trazer os climas, se o clima importa e os métodos disponíveis em cada versão")
        void deveTrazerClimasEMetodosPorVersao() throws Exception {

            //Act & Assert
            mockMvc.perform(get(AREAS, "swsh"))
                    .andExpect(jsonPath("$[0].climas", contains("normal")))
                    .andExpect(jsonPath("$[0].condicaoImporta").value(false))
                    .andExpect(jsonPath("$[0].lugares", empty()))
                    .andExpect(jsonPath("$[1].metodos.sword", contains("ow", "grass", "fish", "fixed")))
                    .andExpect(jsonPath("$[1].metodos.shield", contains("ow", "grass", "fish", "fixed")))
                    .andExpect(jsonPath("$[?(@.id == 'rolling-fields')].climas[*]", hasSize(9)))
                    .andExpect(jsonPath("$[?(@.id == 'rolling-fields')].condicaoImporta", contains(true)));
        }

        @Test
        @DisplayName("Deve listar as 59 áreas do Scarlet/Violet, com os lugares de cada uma e a DLC das áreas novas")
        void deveListarAreasDoScarletViolet() throws Exception {

            //Act & Assert
            mockMvc.perform(get(AREAS, "sv"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(59))
                    .andExpect(jsonPath("$[36].nome").value("Mossui Town (DLC - The Teal Mask)"))
                    .andExpect(jsonPath("$[36].dlc").value("The Teal Mask"))
                    .andExpect(jsonPath("$[0].id").value("cabo-poco"))
                    .andExpect(jsonPath("$[0].metodos.scarlet", contains("gift")))
                    .andExpect(jsonPath("$[0].condicaoImporta").value(false))
                    .andExpect(jsonPath("$[3].id").value("south-province-area-one"))
                    .andExpect(jsonPath("$[3].climas", contains("morning", "day", "evening", "night")))
                    .andExpect(jsonPath("$[3].condicaoImporta").value(true))
                    .andExpect(jsonPath("$[3].lugares[*].id", hasItems("Pradaria", "Perto da cidade")))
                    .andExpect(jsonPath("$[3].lugares[*].nome", hasItems("Pradaria", "Perto da cidade")));
        }

        @Test
        @DisplayName("Deve retornar 404 quando o jogo não existir")
        void deveRetornar404QuandoJogoInexistente() throws Exception {

            //Act & Assert
            mockMvc.perform(get(AREAS, "bdsp"))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.detail").value("Jogo não encontrado"));
        }

        @Test
        @DisplayName("Deve traduzir nomes e grupos das áreas quando o idioma for inglês")
        void deveTraduzirAreasEmIngles() throws Exception {

            //Act & Assert
            mockMvc.perform(get(AREAS, "swsh").param("idioma", "en"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$[0].id").value("route-1"))
                    .andExpect(jsonPath("$[0].nome").value("Route 1"))
                    .andExpect(jsonPath("$[0].grupo").value("Routes"))
                    .andExpect(jsonPath("$[45].nome").value("Route 2 · Lakeside (across the lake)"));
        }

        @Test
        @DisplayName("Deve traduzir o nome dos lugares e manter o id em português quando o idioma for inglês")
        void deveTraduzirLugaresEmIngles() throws Exception {

            //Act & Assert
            mockMvc.perform(get(AREAS, "sv").param("idioma", "en"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$[3].nome").value("South Province (Area One)"))
                    .andExpect(jsonPath("$[3].grupo").value("South Province"))
                    .andExpect(jsonPath("$[3].lugares[?(@.id == 'Pradaria')].nome", contains("Grassland")))
                    .andExpect(jsonPath("$[3].lugares[?(@.id == 'Perto da cidade')].nome", contains("Near town")));
        }

        @Test
        @DisplayName("Deve retornar 400 quando o idioma for inválido")
        void deveRetornar400QuandoIdiomaInvalido() throws Exception {

            //Act & Assert
            mockMvc.perform(get(AREAS, "swsh").param("idioma", "fr"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.detail").value("Valor inválido para o parâmetro 'idioma'"));
        }
    }

    @Nested
    class listarEncontros {

        @Test
        @DisplayName("Deve usar os filtros padrão e calcular as chances da Rota 1")
        void deveUsarFiltrosPadrao() throws Exception {

            //Act & Assert
            mockMvc.perform(get(ENCONTROS, "swsh", "route-1"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.climas", contains("normal")))
                    .andExpect(jsonPath("$.metodos", contains("ow", "grass")))
                    .andExpect(jsonPath("$.encontros.length()").value(8))
                    .andExpect(jsonPath("$.encontros[0].especie").value("Skwovet"))
                    .andExpect(jsonPath("$.encontros[0].probabilidade", closeTo(0.45, 1e-9)))
                    .andExpect(jsonPath("$.encontros[0].metodos", contains("ow", "grass")))
                    .andExpect(jsonPath("$.encontros[1].especie").value("Blipbug"))
                    .andExpect(jsonPath("$.encontros[1].probabilidade", closeTo(0.15, 1e-9)));
        }

        @Test
        @DisplayName("Deve trazer os dados da espécie em cada encontro")
        void deveTrazerDadosDaEspecie() throws Exception {

            //Act & Assert
            mockMvc.perform(get(ENCONTROS, "swsh", "rolling-fields").param("clima", "snow"))
                    .andExpect(jsonPath("$.encontros[0].especie").value("Vanillite"))
                    .andExpect(jsonPath("$.encontros[0].nome").value("Vanillite"))
                    .andExpect(jsonPath("$.encontros[0].dex").isNumber())
                    .andExpect(jsonPath("$.encontros[0].tipos", contains("Ice")))
                    .andExpect(jsonPath("$.encontros[0].indiceSprite").isNumber())
                    .andExpect(jsonPath("$.encontros[0].climas", contains("snow")))
                    .andExpect(jsonPath("$.encontros[0].lugares", contains("Main grass patches", "Western grass patches")));
        }

        @Test
        @DisplayName("Deve aplicar versão, clima, métodos e modo informados")
        void deveAplicarFiltrosInformados() throws Exception {

            //Act & Assert
            mockMvc.perform(get(ENCONTROS, "swsh", "route-2")
                            .param("versao", "shield")
                            .param("clima", "any")
                            .param("metodos", "ow,grass")
                            .param("modo", "simple"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.encontros.length()").value(10))
                    .andExpect(jsonPath("$.encontros[*].especie", hasItem("Lotad")))
                    .andExpect(jsonPath("$.encontros[*].especie", not(hasItem("Seedot"))))
                    .andExpect(jsonPath("$.encontros[*].probabilidade", everyItem(closeTo(0.1, 1e-9))));
        }

        @Test
        @DisplayName("Deve usar todos os métodos da área quando os métodos forem informados vazios")
        void deveUsarTodosOsMetodosComMetodosVazios() throws Exception {

            //Act & Assert
            mockMvc.perform(get(ENCONTROS, "swsh", "route-1").param("metodos", ""))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.metodos", contains("ow", "grass")))
                    .andExpect(jsonPath("$.encontros.length()").value(8));
        }

        @Test
        @DisplayName("Deve filtrar pelo lugar e juntar os níveis no Scarlet/Violet")
        void deveFiltrarPeloLugarNoScarletViolet() throws Exception {

            //Act & Assert
            mockMvc.perform(get(ENCONTROS, "sv", "south-province-area-one").param("lugar", "Pradaria"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.climas", contains("morning", "day", "evening", "night")))
                    .andExpect(jsonPath("$.metodos", contains("ow")))
                    .andExpect(jsonPath("$.encontros.length()").value(8))
                    .andExpect(jsonPath("$.encontros[0].especie").value("Lechonk"))
                    .andExpect(jsonPath("$.encontros[0].probabilidade", closeTo(0.245, 0.0005), Double.class))
                    .andExpect(jsonPath("$.encontros[0].nivel").value("2-8"))
                    .andExpect(jsonPath("$.encontros[0].lugares", contains("Pradaria")));
        }

        @Test
        @DisplayName("Deve informar os métodos usados de fato quando a área não tem os marcados")
        void deveInformarMetodosEfetivos() throws Exception {

            //Act & Assert
            mockMvc.perform(get(ENCONTROS, "sv", "cabo-poco"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.metodos", contains("gift")))
                    .andExpect(jsonPath("$.encontros.length()").value(3))
                    .andExpect(jsonPath("$.encontros[0].nivel").value("5"))
                    .andExpect(jsonPath("$.encontros[0].notas", hasSize(1)));
        }

        @Test
        @DisplayName("Deve traduzir os lugares dos encontros quando o idioma for inglês")
        void deveTraduzirLugaresDosEncontrosEmIngles() throws Exception {

            //Act & Assert
            mockMvc.perform(get(ENCONTROS, "sv", "south-province-area-one")
                            .param("lugar", "Pradaria")
                            .param("idioma", "en"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.encontros[0].especie").value("Lechonk"))
                    .andExpect(jsonPath("$.encontros[0].lugares", contains("Grassland")));
        }

        @Test
        @DisplayName("Deve traduzir as notas dos encontros quando o idioma for inglês")
        void deveTraduzirNotasDosEncontrosEmIngles() throws Exception {

            //Act & Assert
            mockMvc.perform(get(ENCONTROS, "sv", "cabo-poco").param("idioma", "en"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.encontros[0].notas", contains("Starter: Director Clavell lets you pick one of the three")));
        }

        @Test
        @DisplayName("Deve retornar 400 quando a versão for inválida")
        void deveRetornar400QuandoVersaoInvalida() throws Exception {

            //Act & Assert
            mockMvc.perform(get(ENCONTROS, "swsh", "route-1").param("versao", "pearl"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.title").value("Parâmetros inválidos"))
                    .andExpect(jsonPath("$['campos-invalidos'][0].campo").value("versao"))
                    .andExpect(jsonPath("$['campos-invalidos'][0].mensagem").value("Versão inválida. Use sword, shield, scarlet ou violet"));
        }

        @Test
        @DisplayName("Deve retornar 400 quando a versão for de outro jogo")
        void deveRetornar400QuandoVersaoDeOutroJogo() throws Exception {

            //Act & Assert
            mockMvc.perform(get(ENCONTROS, "sv", "south-province-area-one").param("versao", "sword"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.title").value("Parâmetros inválidos"))
                    .andExpect(jsonPath("$['campos-invalidos'][0].campo").value("versao"))
                    .andExpect(jsonPath("$['campos-invalidos'][0].mensagem").value("Versão inválida para este jogo. Use scarlet ou violet"));
        }

        @Test
        @DisplayName("Deve retornar 400 quando o clima for inválido")
        void deveRetornar400QuandoClimaInvalido() throws Exception {

            //Act & Assert
            mockMvc.perform(get(ENCONTROS, "swsh", "route-1").param("clima", "hail"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$['campos-invalidos'][0].campo").value("clima"));
        }

        @Test
        @DisplayName("Deve retornar 400 quando o horário não for do Scarlet/Violet")
        void deveRetornar400QuandoHorarioInvalido() throws Exception {

            //Act & Assert
            mockMvc.perform(get(ENCONTROS, "sv", "south-province-area-one").param("clima", "rain"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$['campos-invalidos'][0].campo").value("clima"))
                    .andExpect(jsonPath("$['campos-invalidos'][0].mensagem").value("Horário inválido para este jogo. Use any, morning, day, evening ou night"));
        }

        @Test
        @DisplayName("Deve retornar 400 quando algum método for inválido")
        void deveRetornar400QuandoMetodoInvalido() throws Exception {

            //Act & Assert
            mockMvc.perform(get(ENCONTROS, "swsh", "route-1").param("metodos", "ow,headbutt"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$['campos-invalidos'][0].campo").value(startsWith("metodos")))
                    .andExpect(jsonPath("$['campos-invalidos'][0].mensagem").value("Método inválido. Use ow, grass, water, fish, tree, gift, trade, fossil, static ou fixed"));
        }

        @Test
        @DisplayName("Deve retornar 400 quando o modo for inválido")
        void deveRetornar400QuandoModoInvalido() throws Exception {

            //Act & Assert
            mockMvc.perform(get(ENCONTROS, "swsh", "route-1").param("modo", "hardcore"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$['campos-invalidos'][0].campo").value("modo"));
        }

        @Test
        @DisplayName("Deve retornar 404 quando a área não existir")
        void deveRetornar404QuandoAreaInexistente() throws Exception {

            //Act & Assert
            mockMvc.perform(get(ENCONTROS, "swsh", "route-99"))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.detail").value("Área não encontrada"));
        }

        @Test
        @DisplayName("Deve retornar 404 quando o jogo não existir")
        void deveRetornar404QuandoJogoInexistente() throws Exception {

            //Act & Assert
            mockMvc.perform(get(ENCONTROS, "bdsp", "route-1"))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.detail").value("Jogo não encontrado"));
        }
    }
}
