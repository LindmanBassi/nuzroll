package dev.lindmanbassi.nuzroll.domain;

import dev.lindmanbassi.nuzroll.domain.enums.Clima;
import dev.lindmanbassi.nuzroll.domain.enums.Metodo;
import dev.lindmanbassi.nuzroll.domain.enums.Versao;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class TabelaEncontroTest {

    private Encontro encontro(String especie, int taxaSword, int taxaShield) {
        return new Encontro(especie, Map.of(Versao.SWORD, taxaSword, Versao.SHIELD, taxaShield), null, null);
    }

    private TabelaEncontro tabela(Metodo metodo, String lugar) {
        return new TabelaEncontro(metodo, Set.of(Clima.NORMAL, Clima.CHUVA), lugar, List.of(
                encontro("Seedot", 20, 0),
                encontro("Lotad", 0, 20),
                encontro("Skwovet", 60, 55)));
    }

    private TabelaEncontro grama(String lugar) {
        return tabela(Metodo.GRAMA, lugar);
    }

    @Nested
    class total {

        @Test
        @DisplayName("Deve somar as taxas da versão escolhida")
        void deveSomarTaxasDaVersao() {

            //Act & Assert
            assertEquals(80, grama("").total(Versao.SWORD));
            assertEquals(75, grama("").total(Versao.SHIELD));
        }

        @Test
        @DisplayName("Deve somar zero numa versão de outro jogo")
        void deveSomarZeroEmVersaoDeOutroJogo() {

            //Act & Assert
            assertEquals(0, grama("").total(Versao.SCARLET));
        }
    }

    @Nested
    class valePara {

        @Test
        @DisplayName("Deve valer apenas para os climas da tabela")
        void deveValerApenasParaOsClimasDaTabela() {

            //Act & Assert
            assertTrue(grama("").valePara(Clima.CHUVA));
            assertFalse(grama("").valePara(Clima.NEVE));
        }
    }

    @Nested
    class temLugar {

        @Test
        @DisplayName("Deve indicar se a tabela tem lugar")
        void deveIndicarSeTemLugar() {

            //Act & Assert
            assertTrue(grama("Main grass patches").temLugar());
            assertFalse(grama("").temLugar());
        }
    }

    @Nested
    class isSelvagem {

        @Test
        @DisplayName("Deve ser selvagem só nos encontros com taxa do jogo")
        void deveSerSelvagemSoComTaxaDoJogo() {

            //Act & Assert
            assertTrue(grama("").isSelvagem());
            assertTrue(tabela(Metodo.PESCA, "").isSelvagem());
            assertFalse(tabela(Metodo.TROCA, "").isSelvagem());
            assertFalse(tabela(Metodo.FIXO, "").isSelvagem());
        }
    }
}
