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

class AreaTest {

    private static final List<Clima> MANHA_E_NOITE = List.of(Clima.MANHA, Clima.NOITE);

    private TabelaEncontro tabela(Metodo metodo, int taxaSword, int taxaShield) {
        var encontro = new Encontro("Teste", Map.of(Versao.SWORD, taxaSword, Versao.SHIELD, taxaShield), null, null);
        return new TabelaEncontro(metodo, Set.of(Clima.NORMAL), "", List.of(encontro));
    }

    private TabelaEncontro tabela(Metodo metodo, Set<Clima> climas, String lugar) {
        var encontro = new Encontro("Teste", Map.of(Versao.SCARLET, 10, Versao.VIOLET, 10), null, null);
        return new TabelaEncontro(metodo, climas, lugar, List.of(encontro));
    }

    private Area area(List<Clima> climas, TabelaEncontro... tabelas) {
        return new Area("area-teste", "Área de teste", "Rotas", climas, List.of(tabelas), null);
    }

    @Nested
    class metodosDisponiveis {

        @Test
        @DisplayName("Deve listar na ordem do enum só os métodos com Pokémon na versão")
        void deveListarMetodosComPokemonNaVersao() {

            //Arrange
            var area = area(List.of(Clima.NORMAL),
                    tabela(Metodo.PESCA, 0, 30),
                    tabela(Metodo.TROCA, 1, 0),
                    tabela(Metodo.GRAMA, 50, 50),
                    tabela(Metodo.VISIVEL, 20, 20));

            //Act & Assert
            assertEquals(List.of(Metodo.VISIVEL, Metodo.GRAMA, Metodo.TROCA), area.metodosDisponiveis(Versao.SWORD));
            assertEquals(List.of(Metodo.VISIVEL, Metodo.GRAMA, Metodo.PESCA), area.metodosDisponiveis(Versao.SHIELD));
        }

        @Test
        @DisplayName("Deve ignorar as tabelas selvagens de outros lugares quando um lugar for escolhido")
        void deveIgnorarTabelasSelvagensDeOutrosLugares() {

            //Arrange
            var area = area(List.of(Clima.DIA),
                    tabela(Metodo.VISIVEL, Set.of(Clima.DIA), "Pradaria"),
                    tabela(Metodo.AGUA, Set.of(Clima.DIA), "Rio"),
                    tabela(Metodo.FIXO, Set.of(Clima.DIA), ""));

            //Act & Assert
            assertEquals(List.of(Metodo.AGUA, Metodo.FIXO), area.metodosDisponiveis(Versao.SCARLET, "Rio"));
            assertEquals(List.of(Metodo.VISIVEL, Metodo.AGUA, Metodo.FIXO), area.metodosDisponiveis(Versao.SCARLET, null));
        }
    }

    @Nested
    class lugares {

        @Test
        @DisplayName("Deve listar sem repetir os lugares das tabelas selvagens, na ordem do arquivo")
        void deveListarLugaresDasTabelasSelvagens() {

            //Arrange
            var todos = Set.copyOf(MANHA_E_NOITE);
            var area = area(MANHA_E_NOITE,
                    tabela(Metodo.VISIVEL, Set.of(Clima.MANHA), "Pradaria"),
                    tabela(Metodo.VISIVEL, Set.of(Clima.NOITE), "Pradaria"),
                    tabela(Metodo.AGUA, todos, "Lago"),
                    tabela(Metodo.FIXO, todos, "Ponto fixo"),
                    tabela(Metodo.PRESENTE, todos, ""));

            //Act & Assert
            assertEquals(List.of("Pradaria", "Lago"), area.lugares());
        }
    }

    @Nested
    class isCondicaoImporta {

        @Test
        @DisplayName("Deve importar quando alguma tabela não vale para todos os climas da área")
        void deveImportarQuandoTabelaDependeDoClima() {

            //Arrange
            var area = area(MANHA_E_NOITE,
                    tabela(Metodo.VISIVEL, Set.copyOf(MANHA_E_NOITE), "Pradaria"),
                    tabela(Metodo.VISIVEL, Set.of(Clima.NOITE), "Floresta"));

            //Act & Assert
            assertTrue(area.isCondicaoImporta());
        }

        @Test
        @DisplayName("Não deve importar quando todas as tabelas valem para todos os climas")
        void naoDeveImportarQuandoTabelasValemParaTodos() {

            //Arrange
            var area = area(MANHA_E_NOITE, tabela(Metodo.PRESENTE, Set.copyOf(MANHA_E_NOITE), ""));

            //Act & Assert
            assertFalse(area.isCondicaoImporta());
        }

        @Test
        @DisplayName("Não deve importar quando a área tem um clima só")
        void naoDeveImportarComUmClimaSo() {

            //Arrange
            var area = area(List.of(Clima.NORMAL), tabela(Metodo.GRAMA, 40, 40));

            //Act & Assert
            assertFalse(area.isCondicaoImporta());
        }
    }
}
