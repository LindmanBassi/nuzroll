package dev.lindmanbassi.nuzroll.service;

import dev.lindmanbassi.nuzroll.domain.enums.Idioma;
import dev.lindmanbassi.nuzroll.repository.TraducaoRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

import static org.junit.jupiter.api.Assertions.*;

class TraducaoServiceTest {

    private final TraducaoService traducaoService = new TraducaoService(new TraducaoRepository(JsonMapper.builder().build()));

    @Nested
    class tradutor {

        @Test
        @DisplayName("Deve manter o texto original quando o idioma for português")
        void deveManterTextoEmPortugues() {

            //Arrange
            var traduzir = traducaoService.tradutor(Idioma.PT);

            //Act & Assert
            assertEquals("Rota 1", traduzir.apply("Rota 1"));
        }

        @Test
        @DisplayName("Deve traduzir o texto inteiro quando ele estiver no arquivo de traduções")
        void deveTraduzirTextoInteiro() {

            //Arrange
            var traduzir = traducaoService.tradutor(Idioma.EN);

            //Act & Assert
            assertEquals("Route 1", traduzir.apply("Rota 1"));
            assertEquals("Grassland", traduzir.apply("Pradaria"));
            assertEquals("Rotom (Heat)", traduzir.apply("Rotom (Forno)"));
        }

        @Test
        @DisplayName("Deve preferir a tradução do texto inteiro à das partes separadas por ·")
        void devePreferirTraducaoDoTextoInteiro() {

            //Arrange
            var traduzir = traducaoService.tradutor(Idioma.EN);

            //Act & Assert
            assertEquals("Tauros (Paldea · Combat)", traduzir.apply("Tauros (Paldea · Combate)"));
        }

        @Test
        @DisplayName("Deve traduzir parte por parte os textos separados por ·")
        void deveTraduzirPartePorParte() {

            //Arrange
            var traduzir = traducaoService.tradutor(Idioma.EN);

            //Act & Assert
            assertEquals("Patchy Field · Grassland", traduzir.apply("Patchy Field · Pradaria"));
            assertEquals("Route 9 · Circhester Bay", traduzir.apply("Rota 9 · Circhester Bay"));
            assertEquals("Fixed on the map (north stretch) · Fixed on the map (central stretch)",
                    traduzir.apply("Fixo no mapa (trecho norte) · Fixo no mapa (trecho central)"));
        }

        @Test
        @DisplayName("Deve manter o texto que não tem tradução, como os nomes do jogo")
        void deveManterTextoSemTraducao() {

            //Arrange
            var traduzir = traducaoService.tradutor(Idioma.EN);

            //Act & Assert
            assertEquals("Motostoke", traduzir.apply("Motostoke"));
            assertEquals("Zigzagoon (Galar)", traduzir.apply("Zigzagoon (Galar)"));
            assertNull(traduzir.apply(null));
        }
    }
}
