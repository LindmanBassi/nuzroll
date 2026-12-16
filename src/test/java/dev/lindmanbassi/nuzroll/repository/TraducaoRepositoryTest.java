package dev.lindmanbassi.nuzroll.repository;

import dev.lindmanbassi.nuzroll.domain.Area;
import dev.lindmanbassi.nuzroll.domain.Encontro;
import dev.lindmanbassi.nuzroll.domain.TabelaEncontro;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class TraducaoRepositoryTest {

    private final JsonMapper jsonMapper = JsonMapper.builder().build();
    private final TraducaoRepository repository = new TraducaoRepository(jsonMapper);
    private final DadosJogoRepository dadosJogoRepository = new DadosJogoRepository(jsonMapper);

    private Stream<Area> todasAsAreas() {
        return dadosJogoRepository.listar().stream().flatMap(dados -> dados.areas().stream());
    }

    private boolean temTraducao(String texto) {
        return repository.buscar(texto).isPresent() || Arrays.stream(texto.split(" · "))
                .allMatch(parte -> repository.buscar(parte).isPresent() || repository.semTraducao().contains(parte));
    }

    @Nested
    class buscar {

        @Test
        @DisplayName("Deve ter tradução para todo grupo, lugar e nota dos dois jogos")
        void deveTraduzirTodoTextoDosDados() {

            //Arrange
            var grupos = todasAsAreas().map(Area::grupo);
            var lugares = todasAsAreas().flatMap(area -> area.tabelas().stream()).map(TabelaEncontro::lugar);
            var notas = todasAsAreas()
                    .flatMap(area -> area.tabelas().stream())
                    .flatMap(tabela -> tabela.encontros().stream())
                    .map(Encontro::nota);

            //Act
            var semTraducao = Stream.of(grupos, lugares, notas)
                    .flatMap(textos -> textos)
                    .filter(Objects::nonNull)
                    .filter(texto -> !texto.isEmpty())
                    .distinct()
                    .filter(texto -> !temTraducao(texto))
                    .toList();

            //Assert
            assertEquals(List.of(), semTraducao);
        }

        @Test
        @DisplayName("Deve traduzir os nomes de área em português")
        void deveTraduzirNomesDeAreaEmPortugues() {

            //Act & Assert
            assertEquals("Route 10", repository.buscar("Rota 10").orElseThrow());
            assertEquals("Slumbering Weald (2nd visit)", repository.buscar("Slumbering Weald (2ª visita)").orElseThrow());
            assertEquals("Glaseado Mountain (south slope)", repository.buscar("Glaseado Mountain (encosta sul)").orElseThrow());
        }

        @Test
        @DisplayName("Deve retornar vazio quando o texto não tiver tradução")
        void deveRetornarVazioSemTraducao() {

            //Act & Assert
            assertTrue(repository.buscar("Motostoke").isEmpty());
        }
    }
}
