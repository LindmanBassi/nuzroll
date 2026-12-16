package dev.lindmanbassi.nuzroll.service;

import dev.lindmanbassi.nuzroll.domain.enums.Jogo;
import dev.lindmanbassi.nuzroll.exception.RecursoNaoEncontradoException;
import dev.lindmanbassi.nuzroll.repository.DadosJogoRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

import static org.junit.jupiter.api.Assertions.*;

class JogoServiceTest {

    private final JogoService jogoService = new JogoService(new DadosJogoRepository(JsonMapper.builder().build()));

    @Nested
    class listar {

        @Test
        @DisplayName("Deve listar os dois jogos")
        void deveListarOsDoisJogos() {

            //Act & Assert
            assertEquals(2, jogoService.listar().size());
        }
    }

    @Nested
    class buscar {

        @Test
        @DisplayName("Deve encontrar o jogo pelo código")
        void deveEncontrarJogoPeloCodigo() {

            //Act
            var dados = jogoService.buscar("sv");

            //Assert
            assertEquals(Jogo.SCARLET_VIOLET, dados.jogo());
        }

        @Test
        @DisplayName("Deve lançar não encontrado quando o jogo não existir")
        void deveLancarNaoEncontradoQuandoJogoInexistente() {

            //Act & Assert
            var excecao = assertThrows(RecursoNaoEncontradoException.class, () -> jogoService.buscar("bdsp"));
            assertEquals("Jogo não encontrado", excecao.getMessage());
        }
    }
}
