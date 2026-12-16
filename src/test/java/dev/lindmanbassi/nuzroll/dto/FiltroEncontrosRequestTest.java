package dev.lindmanbassi.nuzroll.dto;

import dev.lindmanbassi.nuzroll.domain.enums.Clima;
import dev.lindmanbassi.nuzroll.domain.enums.Metodo;
import dev.lindmanbassi.nuzroll.domain.enums.Modo;
import dev.lindmanbassi.nuzroll.domain.enums.Versao;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class FiltroEncontrosRequestTest {

    @Nested
    class toFiltro {

        @Test
        @DisplayName("Deve deixar versão e métodos para o padrão do jogo quando nada for informado")
        void deveAssumirFiltrosPadrao() {

            //Act
            var filtro = new FiltroEncontrosRequest(null, null, null, null, null).toFiltro();

            //Assert
            assertNull(filtro.versao());
            assertNull(filtro.metodos());
            assertTrue(filtro.isQualquerClima());
            assertTrue(filtro.isQualquerLugar());
            assertEquals(Modo.PONDERADO, filtro.modo());
        }

        @Test
        @DisplayName("Deve converter os códigos informados")
        void deveConverterCodigosInformados() {

            //Act
            var filtro = new FiltroEncontrosRequest("shield", "fog", "any", List.of("water", "fish"), "simple").toFiltro();

            //Assert
            assertEquals(Versao.SHIELD, filtro.versao());
            assertEquals(Clima.NEBLINA, filtro.clima());
            assertTrue(filtro.isQualquerLugar());
            assertEquals(Set.of(Metodo.AGUA, Metodo.PESCA), filtro.metodos());
            assertEquals(Modo.SIMPLES, filtro.modo());
        }

        @Test
        @DisplayName("Deve converter horário, lugar e métodos do Scarlet/Violet")
        void deveConverterFiltroDoScarletViolet() {

            //Act
            var filtro = new FiltroEncontrosRequest("violet", "night", "Pradaria", List.of("ow", "fixed"), null).toFiltro();

            //Assert
            assertEquals(Versao.VIOLET, filtro.versao());
            assertEquals(Clima.NOITE, filtro.clima());
            assertEquals("Pradaria", filtro.lugar());
            assertEquals(Set.of(Metodo.VISIVEL, Metodo.FIXO), filtro.metodos());
        }

        @Test
        @DisplayName("Deve manter vazia a lista de métodos informada vazia")
        void deveManterMetodosVazios() {

            //Act
            var filtro = new FiltroEncontrosRequest(null, null, null, List.of(), null).toFiltro();

            //Assert
            assertTrue(filtro.metodos().isEmpty());
        }
    }
}
