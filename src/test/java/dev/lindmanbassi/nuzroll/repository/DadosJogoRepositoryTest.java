package dev.lindmanbassi.nuzroll.repository;

import dev.lindmanbassi.nuzroll.domain.DadosJogo;
import dev.lindmanbassi.nuzroll.domain.enums.Clima;
import dev.lindmanbassi.nuzroll.domain.enums.Jogo;
import dev.lindmanbassi.nuzroll.domain.enums.Metodo;
import dev.lindmanbassi.nuzroll.domain.enums.TipoCondicao;
import dev.lindmanbassi.nuzroll.domain.enums.Versao;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class DadosJogoRepositoryTest {

    private final DadosJogoRepository repository = new DadosJogoRepository(JsonMapper.builder().build());

    private DadosJogo swsh() {
        return repository.buscar("swsh").orElseThrow();
    }

    private DadosJogo sv() {
        return repository.buscar("sv").orElseThrow();
    }

    private void assertTodaEspecieCitadaExiste(DadosJogo dados) {
        for (var area : dados.areas()) {
            for (var tabela : area.tabelas()) {
                for (var encontro : tabela.encontros()) {
                    assertTrue(dados.buscarEspecie(encontro.especie()).isPresent(),
                            () -> "Espécie inexistente em " + area.id() + ": " + encontro.especie());
                }
            }
        }
    }

    private void assertSpritesDentroDaFolha(DadosJogo dados) {
        var capacidade = dados.folhaSprites().capacidade();
        for (var especie : dados.especies().values()) {
            assertTrue(especie.indiceSprite() >= 0 && especie.indiceSprite() < capacidade,
                    () -> "Índice fora da folha: " + especie.id());
        }
    }

    @Nested
    class listar {

        @Test
        @DisplayName("Deve carregar os dois jogos, com Sword/Shield primeiro")
        void deveCarregarOsDoisJogos() {

            //Act
            var jogos = repository.listar();

            //Assert
            assertEquals(List.of(Jogo.SWORD_SHIELD, Jogo.SCARLET_VIOLET), jogos.stream().map(DadosJogo::jogo).toList());
        }
    }

    @Nested
    class buscar {

        @Test
        @DisplayName("Deve carregar as 81 áreas e as 534 espécies do Sword/Shield, com as DLCs depois do jogo base")
        void deveCarregarSwordShield() {

            //Act
            var dados = swsh();

            //Assert
            assertEquals(81, dados.areas().size());
            assertEquals(534, dados.especies().size());
            assertEquals("route-1", dados.areas().getFirst().id());
            assertEquals("split-decision-ruins", dados.areas().getLast().id());
            assertEquals(List.of(Versao.SWORD, Versao.SHIELD), dados.versoes());
            assertEquals(TipoCondicao.CLIMA, dados.tipoCondicao());
            assertEquals(9, dados.climas().size());
        }

        @Test
        @DisplayName("Deve carregar as 59 áreas e as 545 espécies do Scarlet/Violet, com as DLCs depois do jogo base")
        void deveCarregarScarletViolet() {

            //Act
            var dados = sv();

            //Assert
            assertEquals(59, dados.areas().size());
            assertEquals(545, dados.especies().size());
            assertEquals("cabo-poco", dados.areas().getFirst().id());
            assertEquals("area-zero-underdepths", dados.areas().getLast().id());
            assertEquals(List.of(Versao.SCARLET, Versao.VIOLET), dados.versoes());
            assertEquals(TipoCondicao.HORARIO, dados.tipoCondicao());
            assertEquals(List.of(Clima.MANHA, Clima.DIA, Clima.FIM_DE_TARDE, Clima.NOITE), dados.climas());
        }

        @Test
        @DisplayName("Deve separar a Glaseado Mountain em encosta sul e encosta norte, como a comunidade conta")
        void deveSepararGlaseadoMountainEmDuasEncostas() {

            //Act
            var dados = sv();
            var sul = dados.buscarArea("glaseado-mountain-south").orElseThrow();
            var norte = dados.buscarArea("glaseado-mountain-north").orElseThrow();

            //Assert
            assertTrue(dados.buscarArea("glaseado-mountain").isEmpty());
            assertEquals(List.of("Montanha", "Neve", "Área rochosa", "Ruínas"), sul.lugares());
            assertEquals(10, norte.lugares().size());
            assertTrue(norte.lugares().contains("Perto da cidade"));
        }

        @Test
        @DisplayName("Deve marcar as áreas das DLCs do Scarlet/Violet e deixar o jogo base sem DLC")
        void deveMarcarAreasDasDlcs() {

            //Act
            var areas = sv().areas();

            //Assert
            assertTrue(areas.subList(0, 36).stream().allMatch(area -> area.dlc() == null));
            assertEquals("mossui-town", areas.get(36).id());
            assertEquals("Mossui Town (DLC - The Teal Mask)", areas.get(36).nome());
            assertEquals(16, areas.stream().filter(area -> "The Teal Mask".equals(area.dlc())).count());
            assertEquals(7, areas.stream().filter(area -> "The Indigo Disk".equals(area.dlc())).count());
        }

        @Test
        @DisplayName("Deve marcar as áreas das DLCs do Sword/Shield e deixar o jogo base sem DLC")
        void deveMarcarAreasDasDlcsDoSwordShield() {

            //Act
            var areas = swsh().areas();

            //Assert
            assertTrue(areas.subList(0, 46).stream().allMatch(area -> area.dlc() == null));
            assertEquals("fields-of-honor", areas.get(46).id());
            assertEquals("Slippery Slope (DLC - The Crown Tundra)", areas.get(62).nome());
            assertEquals(16, areas.stream().filter(area -> "The Isle of Armor".equals(area.dlc())).count());
            assertEquals(19, areas.stream().filter(area -> "The Crown Tundra".equals(area.dlc())).count());
        }

        @Test
        @DisplayName("Deve encontrar em species toda espécie citada nas tabelas dos dois jogos")
        void deveEncontrarTodaEspecieCitada() {

            //Act & Assert
            assertTodaEspecieCitadaExiste(swsh());
            assertTodaEspecieCitadaExiste(sv());
        }

        @Test
        @DisplayName("Deve manter o índice de sprite de toda espécie dentro da folha do jogo")
        void deveManterIndiceDeSpriteDentroDaFolha() {

            //Act & Assert
            assertEquals(20 * 27, swsh().folhaSprites().capacidade());
            assertEquals(68, swsh().folhaSprites().largura());
            assertEquals(20 * 28, sv().folhaSprites().capacidade());
            assertEquals(80, sv().folhaSprites().largura());
            assertSpritesDentroDaFolha(swsh());
            assertSpritesDentroDaFolha(sv());
        }

        @Test
        @DisplayName("Deve aplicar a tabela com clima '*' a todos os climas da área")
        void deveAplicarTabelaCuringaATodosOsClimas() {

            //Arrange
            var area = swsh().buscarArea("rolling-fields").orElseThrow();

            //Act
            var arvores = area.tabelas()
                    .stream()
                    .filter(tabela -> tabela.metodo() == Metodo.ARVORE)
                    .findFirst()
                    .orElseThrow();

            //Assert
            assertEquals(9, area.climas().size());
            assertEquals(Set.copyOf(area.climas()), arvores.climas());
        }

        @Test
        @DisplayName("Deve separar as formas regionais em espécies diferentes")
        void deveSepararFormasRegionais() {

            //Act
            var meowth = swsh().buscarEspecie("Meowth").orElseThrow();
            var meowthDeGalar = swsh().buscarEspecie("Meowth-Galar").orElseThrow();

            //Assert
            assertEquals(List.of("Normal"), meowth.tipos());
            assertEquals("Meowth (Galar)", meowthDeGalar.nome());
            assertEquals(List.of("Steel"), meowthDeGalar.tipos());
        }

        @Test
        @DisplayName("Deve trazer nome, dex, tipos e índice de sprite da espécie")
        void deveTrazerDadosDaEspecie() {

            //Act
            var especie = swsh().buscarEspecie("Zigzagoon-Galar").orElseThrow();

            //Assert
            assertEquals("Zigzagoon (Galar)", especie.nome());
            assertEquals(263, especie.dex());
            assertEquals(List.of("Dark", "Normal"), especie.tipos());
            assertEquals(343, especie.indiceSprite());
        }

        @Test
        @DisplayName("Deve retornar vazio quando o jogo não existir")
        void deveRetornarVazioQuandoJogoInexistente() {

            //Act & Assert
            assertTrue(repository.buscar("bdsp").isEmpty());
        }
    }
}
