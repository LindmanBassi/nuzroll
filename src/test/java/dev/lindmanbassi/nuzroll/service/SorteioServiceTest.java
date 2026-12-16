package dev.lindmanbassi.nuzroll.service;

import dev.lindmanbassi.nuzroll.domain.EncontroPossivel;
import dev.lindmanbassi.nuzroll.domain.Especie;
import dev.lindmanbassi.nuzroll.domain.FiltroEncontros;
import dev.lindmanbassi.nuzroll.domain.enums.Clima;
import dev.lindmanbassi.nuzroll.domain.enums.Metodo;
import dev.lindmanbassi.nuzroll.domain.enums.Modo;
import dev.lindmanbassi.nuzroll.domain.enums.Versao;
import dev.lindmanbassi.nuzroll.exception.RegraNegocioException;
import dev.lindmanbassi.nuzroll.repository.DadosJogoRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.random.RandomGenerator;

import static org.junit.jupiter.api.Assertions.*;

class SorteioServiceTest {

    private static final FiltroEncontros PADRAO =
            new FiltroEncontros(Versao.SWORD, null, EnumSet.of(Metodo.VISIVEL, Metodo.GRAMA), null, Modo.PONDERADO);

    private final EncontroService encontroService =
            new EncontroService(new JogoService(new DadosJogoRepository(JsonMapper.builder().build())));

    private RandomGenerator geradorFixo(double valor) {
        return new RandomGenerator() {

            @Override
            public long nextLong() {
                throw new UnsupportedOperationException();
            }

            @Override
            public double nextDouble() {
                return valor;
            }
        };
    }

    private List<EncontroPossivel> encontros(double... probabilidades) {
        var especie = new Especie("Teste", "Teste", 1, List.of("Normal"), 0);
        var lista = new ArrayList<EncontroPossivel>();
        for (var probabilidade : probabilidades) {
            lista.add(new EncontroPossivel(especie, probabilidade, Set.of(), Set.of(), Set.of(), null, Set.of()));
        }
        return lista;
    }

    @Nested
    class sortear {

        @Test
        @DisplayName("Deve sortear sempre o mesmo Pokémon com um gerador fixo")
        void deveSortearSempreOMesmoComGeradorFixo() {

            //Arrange
            var sorteioService = new SorteioService(encontroService, geradorFixo(0.46));

            //Act
            var primeiro = sorteioService.sortear("swsh", "route-1", PADRAO);
            var segundo = sorteioService.sortear("swsh", "route-1", PADRAO);

            //Assert
            assertEquals(1, primeiro.indice());
            assertEquals("Blipbug", primeiro.sorteado().especie().id());
            assertEquals(primeiro, segundo);
        }

        @Test
        @DisplayName("Deve devolver a mesma lista usada no cálculo das chances")
        void deveDevolverMesmaListaDasChances() {

            //Arrange
            var sorteioService = new SorteioService(encontroService, geradorFixo(0.5));

            //Act
            var sorteio = sorteioService.sortear("swsh", "route-1", PADRAO);

            //Assert
            assertEquals(encontroService.listar("swsh", "route-1", PADRAO), sorteio.listaEncontros());
        }

        @Test
        @DisplayName("Deve lançar regra de negócio quando nenhum Pokémon aparecer com os filtros")
        void deveLancarRegraNegocioQuandoListaVazia() {

            //Arrange
            var sorteioService = new SorteioService(encontroService, geradorFixo(0.5));
            var aguaAoFimDaTarde = new FiltroEncontros(Versao.SCARLET, Clima.FIM_DE_TARDE, EnumSet.of(Metodo.AGUA), "Área rochosa", Modo.PONDERADO);

            //Act & Assert
            assertThrows(RegraNegocioException.class, () -> sorteioService.sortear("sv", "mossfell-confluence", aguaAoFimDaTarde));
        }
    }

    @Nested
    class escolherIndice {

        @Test
        @DisplayName("Deve escolher a fatia que contém o número sorteado")
        void deveEscolherFatiaDoNumeroSorteado() {

            //Arrange
            var encontros = encontros(0.5, 0.3, 0.2);

            //Act & Assert
            assertEquals(0, SorteioService.escolherIndice(encontros, 0.0));
            assertEquals(0, SorteioService.escolherIndice(encontros, 0.49));
            assertEquals(1, SorteioService.escolherIndice(encontros, 0.5));
            assertEquals(1, SorteioService.escolherIndice(encontros, 0.79));
            assertEquals(2, SorteioService.escolherIndice(encontros, 0.8));
            assertEquals(2, SorteioService.escolherIndice(encontros, 0.999));
        }

        @Test
        @DisplayName("Deve cair na última fatia quando a soma ficar abaixo de 1 por arredondamento")
        void deveCairNaUltimaFatiaQuandoSomaAbaixoDeUm() {

            //Arrange
            var encontros = encontros(0.5, 0.4999999);

            //Act & Assert
            assertEquals(1, SorteioService.escolherIndice(encontros, 0.99999999));
        }

        @Test
        @DisplayName("Deve sortear cada espécie com frequência próxima da sua probabilidade")
        void deveSortearComFrequenciaProximaDaProbabilidade() {

            //Arrange
            var todosOsMetodos = new FiltroEncontros(Versao.SWORD, null, EnumSet.allOf(Metodo.class), null, Modo.PONDERADO);
            var encontros = encontroService.listar("swsh", "rolling-fields", todosOsMetodos).encontros();
            var gerador = new Random(42);
            var sorteios = 100_000;
            var contagem = new int[encontros.size()];

            //Act
            for (int i = 0; i < sorteios; i++) {
                contagem[SorteioService.escolherIndice(encontros, gerador.nextDouble())]++;
            }

            //Assert
            for (int i = 0; i < encontros.size(); i++) {
                var frequencia = (double) contagem[i] / sorteios;
                assertEquals(encontros.get(i).probabilidade(), frequencia, 0.01,
                        "Frequência fora da tolerância: " + encontros.get(i).especie().id());
            }
        }
    }
}
