package dev.lindmanbassi.nuzroll.service;

import dev.lindmanbassi.nuzroll.domain.EncontroPossivel;
import dev.lindmanbassi.nuzroll.domain.FiltroEncontros;
import dev.lindmanbassi.nuzroll.domain.ListaEncontros;
import dev.lindmanbassi.nuzroll.domain.enums.Clima;
import dev.lindmanbassi.nuzroll.domain.enums.Metodo;
import dev.lindmanbassi.nuzroll.domain.enums.Modo;
import dev.lindmanbassi.nuzroll.domain.enums.Versao;
import dev.lindmanbassi.nuzroll.exception.ParametroInvalidoException;
import dev.lindmanbassi.nuzroll.exception.RecursoNaoEncontradoException;
import dev.lindmanbassi.nuzroll.repository.DadosJogoRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class EncontroServiceTest {

    private static final Set<Metodo> VISIVEIS_E_GRAMA = EnumSet.of(Metodo.VISIVEL, Metodo.GRAMA);
    private static final Set<Metodo> VISIVEIS = EnumSet.of(Metodo.VISIVEL);
    private static final double TOLERANCIA = 1e-9;
    private static final double TOLERANCIA_PORCENTAGEM = 0.0005;

    private final DadosJogoRepository dadosJogoRepository = new DadosJogoRepository(JsonMapper.builder().build());
    private final EncontroService encontroService = new EncontroService(new JogoService(dadosJogoRepository));

    private FiltroEncontros padrao(Versao versao, Clima clima) {
        return new FiltroEncontros(versao, clima, VISIVEIS_E_GRAMA, null, Modo.PONDERADO);
    }

    private FiltroEncontros visiveis(Versao versao, Clima clima, String lugar) {
        return new FiltroEncontros(versao, clima, VISIVEIS, lugar, Modo.PONDERADO);
    }

    private ListaEncontros swsh(String areaId, FiltroEncontros filtro) {
        return encontroService.listar("swsh", areaId, filtro);
    }

    private ListaEncontros sv(String areaId, FiltroEncontros filtro) {
        return encontroService.listar("sv", areaId, filtro);
    }

    private Optional<EncontroPossivel> buscar(ListaEncontros lista, String especie) {
        return lista.encontros()
                .stream()
                .filter(encontro -> encontro.especie().id().equals(especie))
                .findFirst();
    }

    private double chance(ListaEncontros lista, String especie) {
        return buscar(lista, especie).orElseThrow().probabilidade();
    }

    private double somarProbabilidades(ListaEncontros lista) {
        return lista.encontros()
                .stream()
                .mapToDouble(EncontroPossivel::probabilidade)
                .sum();
    }

    @Nested
    class listar {

        @Test
        @DisplayName("Deve calcular as chances da Rota 1 com visíveis e grama no Sword")
        void deveCalcularChancesDaRota1() {

            //Act
            var lista = swsh("route-1", padrao(Versao.SWORD, null));

            //Assert
            assertEquals(List.of(Clima.NORMAL), lista.climas());
            assertEquals(List.of(Metodo.VISIVEL, Metodo.GRAMA), lista.metodos());
            assertEquals(0.45, chance(lista, "Skwovet"), TOLERANCIA);
            assertEquals(0.15, chance(lista, "Rookidee"), TOLERANCIA);
            assertEquals(0.15, chance(lista, "Blipbug"), TOLERANCIA);
        }

        @Test
        @DisplayName("Deve usar a primeira versão e os métodos padrão do jogo quando não forem informados")
        void deveUsarPadraoDoJogo() {

            //Arrange
            var semVersaoNemMetodos = new FiltroEncontros(null, null, null, null, Modo.PONDERADO);

            //Act
            var rota1 = swsh("route-1", semVersaoNemMetodos);
            var areaUm = sv("south-province-area-one", semVersaoNemMetodos);

            //Assert
            assertEquals(swsh("route-1", padrao(Versao.SWORD, null)), rota1);
            assertEquals(sv("south-province-area-one", visiveis(Versao.SCARLET, null, null)), areaUm);
            assertEquals(List.of(Metodo.VISIVEL), areaUm.metodos());
        }

        @Test
        @DisplayName("Deve ordenar por chance decrescente e, no empate, pelo nome da espécie")
        void deveOrdenarPorChanceEDepoisPorNome() {

            //Act
            var lista = swsh("route-1", padrao(Versao.SWORD, null));

            //Assert
            var ordem = lista.encontros().stream().map(encontro -> encontro.especie().id()).toList();
            assertEquals(List.of("Skwovet", "Blipbug", "Rookidee", "Caterpie", "Wooloo", "Grubbin", "Hoothoot", "Nickit"), ordem);
        }

        @Test
        @DisplayName("Deve somar 1 em todas as áreas, versões, climas, lugares, métodos e modos dos dois jogos")
        void deveSomarUmEmTodasAsCombinacoes() {

            //Arrange
            var combinacoesDeMetodos = Arrays.asList(null, VISIVEIS_E_GRAMA, EnumSet.of(Metodo.AGUA), EnumSet.allOf(Metodo.class));
            var listasVerificadas = 0;

            //Act & Assert
            for (var dados : dadosJogoRepository.listar()) {
                for (var area : dados.areas()) {
                    var climas = new ArrayList<Clima>(area.climas());
                    climas.add(null);
                    var lugares = new ArrayList<String>(area.lugares());
                    lugares.add(null);

                    for (var versao : dados.versoes()) {
                        for (var clima : climas) {
                            for (var lugar : lugares) {
                                for (var metodos : combinacoesDeMetodos) {
                                    for (var modo : Modo.values()) {
                                        var filtro = new FiltroEncontros(versao, clima, metodos, lugar, modo);
                                        var lista = encontroService.listar(dados.jogo().getCodigo(), area.id(), filtro);
                                        if (lista.encontros().isEmpty()) {
                                            continue;
                                        }
                                        assertEquals(1.0, somarProbabilidades(lista), TOLERANCIA, () -> area.id() + " " + filtro);
                                        listasVerificadas++;
                                    }
                                }
                            }
                        }
                    }
                }
            }
            assertTrue(listasVerificadas > 10_000);
        }

        @Test
        @DisplayName("Deve mostrar apenas os exclusivos da versão escolhida")
        void deveFiltrarExclusivosDaVersao() {

            //Act
            var sword = swsh("route-2", padrao(Versao.SWORD, null));
            var shield = swsh("route-2", padrao(Versao.SHIELD, null));

            //Assert
            assertTrue(buscar(sword, "Seedot").isPresent());
            assertTrue(buscar(sword, "Lotad").isEmpty());
            assertTrue(buscar(shield, "Lotad").isPresent());
            assertTrue(buscar(shield, "Seedot").isEmpty());
        }

        @Test
        @DisplayName("Deve restringir a lista ao clima escolhido")
        void deveRestringirAoClimaEscolhido() {

            //Act
            var qualquer = swsh("rolling-fields", padrao(Versao.SWORD, null));
            var neve = swsh("rolling-fields", padrao(Versao.SWORD, Clima.NEVE));

            //Assert
            assertEquals(9, qualquer.climas().size());
            assertEquals(List.of(Clima.NEVE), neve.climas());
            assertEquals(29, qualquer.encontros().size());
            assertEquals(11, neve.encontros().size());
            assertTrue(buscar(qualquer, "Wingull").isPresent());
            assertTrue(buscar(neve, "Wingull").isEmpty());
            assertEquals("Vanillite", neve.encontros().getFirst().especie().id());
        }

        @Test
        @DisplayName("Deve considerar todos os climas da área quando o clima escolhido não existir nela")
        void deveConsiderarTodosOsClimasQuandoClimaForaDaArea() {

            //Act
            var lista = swsh("route-1", padrao(Versao.SWORD, Clima.NEVASCA));

            //Assert
            assertEquals(List.of(Clima.NORMAL), lista.climas());
            assertEquals(swsh("route-1", padrao(Versao.SWORD, null)), lista);
        }

        @Test
        @DisplayName("Deve dar a mesma chance a todos no modo simples")
        void deveDarMesmaChanceNoModoSimples() {

            //Act
            var lista = swsh("route-1", new FiltroEncontros(Versao.SWORD, null, VISIVEIS_E_GRAMA, null, Modo.SIMPLES));

            //Assert
            assertEquals(8, lista.encontros().size());
            for (var encontro : lista.encontros()) {
                assertEquals(1.0 / 8, encontro.probabilidade(), TOLERANCIA);
            }
        }

        @Test
        @DisplayName("Deve usar todos os métodos da área quando nenhum método for marcado")
        void deveUsarTodosOsMetodosSemNenhumMarcado() {

            //Act
            var lista = swsh("route-1", new FiltroEncontros(Versao.SWORD, null, Set.of(), null, Modo.PONDERADO));

            //Assert
            assertEquals(List.of(Metodo.VISIVEL, Metodo.GRAMA), lista.metodos());
            assertEquals(swsh("route-1", padrao(Versao.SWORD, null)).encontros(), lista.encontros());
        }

        @Test
        @DisplayName("Deve usar a troca de uma cidade que só tem troca, com nível e nota")
        void deveUsarTrocaQuandoCidadeSoTemTroca() {

            //Act
            var lista = swsh("hammerlocke", padrao(Versao.SWORD, null));

            //Assert
            var togepi = lista.encontros().getFirst();
            assertEquals(List.of(Metodo.TROCA), lista.metodos());
            assertEquals(1, lista.encontros().size());
            assertEquals("Togepi", togepi.especie().id());
            assertEquals(1.0, togepi.probabilidade(), TOLERANCIA);
            assertEquals("25", togepi.nivel());
            assertEquals(Set.of("Troca: dê um Toxel"), togepi.notas());
        }

        @Test
        @DisplayName("Deve usar os presentes de Cabo Poco mesmo com só os visíveis marcados")
        void deveUsarPresentesEmCaboPoco() {

            //Act
            var lista = sv("cabo-poco", visiveis(Versao.SCARLET, null, null));

            //Assert
            assertEquals(List.of(Metodo.PRESENTE), lista.metodos());
            assertEquals(List.of("Fuecoco", "Quaxly", "Sprigatito"), lista.encontros().stream().map(e -> e.especie().id()).toList());
            for (var encontro : lista.encontros()) {
                assertEquals(1.0 / 3, encontro.probabilidade(), TOLERANCIA);
            }
        }

        @Test
        @DisplayName("Deve calcular as chances da pradaria da South Province (Area One) no Scarlet")
        void deveCalcularChancesDaPradariaDaAreaUm() {

            //Act
            var lista = sv("south-province-area-one", visiveis(Versao.SCARLET, null, "Pradaria"));

            //Assert
            assertEquals(8, lista.encontros().size());
            assertEquals(0.245, chance(lista, "Lechonk"), TOLERANCIA_PORCENTAGEM);
            assertEquals(0.184, chance(lista, "Fletchling"), TOLERANCIA_PORCENTAGEM);
            assertEquals(0.184, chance(lista, "Hoppip"), TOLERANCIA_PORCENTAGEM);
            assertEquals(0.184, chance(lista, "Scatterbug"), TOLERANCIA_PORCENTAGEM);
            assertEquals(0.153, chance(lista, "Tarountula"), TOLERANCIA_PORCENTAGEM);
            assertEquals(0.031, chance(lista, "Pachirisu"), TOLERANCIA_PORCENTAGEM);
            assertEquals(0.015, chance(lista, "Pawmi"), TOLERANCIA_PORCENTAGEM);
            assertEquals(0.003, chance(lista, "Happiny"), TOLERANCIA_PORCENTAGEM);
        }

        @Test
        @DisplayName("Deve mostrar o Larvitar só no Scarlet e o Bagon só no Violet na montanha da Area Five")
        void deveFiltrarExclusivosDoScarletViolet() {

            //Act
            var scarlet = sv("south-province-area-five", visiveis(Versao.SCARLET, null, "Montanha"));
            var violet = sv("south-province-area-five", visiveis(Versao.VIOLET, null, "Montanha"));

            //Assert
            assertTrue(buscar(scarlet, "Larvitar").isPresent());
            assertTrue(buscar(scarlet, "Bagon").isEmpty());
            assertTrue(buscar(violet, "Bagon").isPresent());
            assertTrue(buscar(violet, "Larvitar").isEmpty());
        }

        @Test
        @DisplayName("Deve mostrar o Ralts perto da cidade de manhã, de dia e no fim de tarde, mas não à noite")
        void deveRestringirAoHorarioEscolhido() {

            //Act & Assert
            for (var horario : List.of(Clima.MANHA, Clima.DIA, Clima.FIM_DE_TARDE)) {
                var lista = sv("south-province-area-one", visiveis(Versao.SCARLET, horario, "Perto da cidade"));
                assertTrue(buscar(lista, "Ralts").isPresent(), () -> "Ralts ausente: " + horario);
            }
            var noite = sv("south-province-area-one", visiveis(Versao.SCARLET, Clima.NOITE, "Perto da cidade"));
            assertEquals(List.of(Clima.NOITE), noite.climas());
            assertTrue(buscar(noite, "Ralts").isEmpty());
        }

        @Test
        @DisplayName("Deve calcular as chances da Pokémon League, sem o Sunkern à noite")
        void deveCalcularChancesDaPokemonLeague() {

            //Act
            var cidade = sv("pokemon-league", visiveis(Versao.SCARLET, null, "Perto da cidade"));
            var floresANoite = sv("pokemon-league", visiveis(Versao.SCARLET, Clima.NOITE, "Campo de flores"));

            //Assert
            assertEquals(0.389, chance(cidade, "Tandemaus"), TOLERANCIA_PORCENTAGEM);
            assertEquals(0.333, chance(cidade, "Igglybuff"), TOLERANCIA_PORCENTAGEM);
            assertEquals(0.278, chance(cidade, "Fidough"), TOLERANCIA_PORCENTAGEM);
            assertEquals(0.976, chance(floresANoite, "Combee"), TOLERANCIA_PORCENTAGEM);
            assertEquals(0.024, chance(floresANoite, "Happiny"), TOLERANCIA_PORCENTAGEM);
            assertTrue(buscar(floresANoite, "Sunkern").isEmpty());
        }

        @Test
        @DisplayName("Deve calcular as chances da área rochosa de Apple Hills, na DLC The Teal Mask, de dia")
        void deveCalcularChancesDeAppleHills() {

            //Act
            var lista = sv("apple-hills", visiveis(Versao.SCARLET, Clima.DIA, "Área rochosa"));

            //Assert
            assertEquals(3, lista.encontros().size());
            assertEquals(30.0 / 55, chance(lista, "Ekans"), TOLERANCIA);
            assertEquals(15.0 / 55, chance(lista, "Pichu"), TOLERANCIA);
            assertEquals(10.0 / 55, chance(lista, "Starly"), TOLERANCIA);
        }

        @Test
        @DisplayName("Deve sortear o ovo do Jacq entre os três iniciais de Sinnoh com a mesma chance")
        void deveUsarOvoDoJacqEmMossuiTown() {

            //Act
            var lista = sv("mossui-town", visiveis(Versao.VIOLET, null, null));

            //Assert
            assertEquals(List.of(Metodo.PRESENTE), lista.metodos());
            assertEquals(3, lista.encontros().size());
            assertEquals(1.0 / 3, chance(lista, "Turtwig"), TOLERANCIA);
            assertEquals("1", buscar(lista, "Piplup").orElseThrow().nivel());
        }

        @Test
        @DisplayName("Deve calcular as chances do Warm-Up Tunnel, que só tem Pokémon visíveis")
        void deveCalcularChancesDoWarmUpTunnel() {

            //Act
            var lista = swsh("warm-up-tunnel", padrao(Versao.SWORD, null));

            //Assert
            assertEquals(List.of(Metodo.VISIVEL), lista.metodos());
            assertEquals(0.56, chance(lista, "Sandshrew"), TOLERANCIA);
            assertEquals(0.32, chance(lista, "Cubone"), TOLERANCIA);
            assertEquals(0.05, chance(lista, "Kangaskhan"), TOLERANCIA);
            assertEquals(0.02, chance(lista, "Chansey"), TOLERANCIA);
        }

        @Test
        @DisplayName("Deve usar só os climas que acontecem na área da Crown Tundra")
        void deveUsarSoClimasDaAreaNaCrownTundra() {

            //Act
            var qualquer = swsh("path-to-the-peak", padrao(Versao.SHIELD, null));
            var neve = swsh("path-to-the-peak", padrao(Versao.SHIELD, Clima.NEVE));

            //Assert
            assertFalse(qualquer.climas().contains(Clima.CHUVA));
            assertEquals(6, qualquer.climas().size());
            assertEquals(0.80, chance(neve, "Frosmoth"), TOLERANCIA);
            assertEquals(0.19, chance(neve, "Snom"), TOLERANCIA);
            assertEquals(0.01, chance(neve, "Audino"), TOLERANCIA);
        }

        @Test
        @DisplayName("Deve sortear entre o Calyrex e os dois cavalos na Crown Shrine")
        void deveUsarLendariosNaCrownShrine() {

            //Act
            var lista = swsh("crown-shrine", padrao(Versao.SWORD, null));

            //Assert
            assertEquals(List.of(Metodo.ESTATICO), lista.metodos());
            assertEquals(3, lista.encontros().size());
            assertEquals(1.0 / 3, chance(lista, "Glastrier"), TOLERANCIA);
            assertEquals("80", buscar(lista, "Calyrex").orElseThrow().nivel());
        }

        @Test
        @DisplayName("Deve dar ao fixo o peso de um Pokémon a mais, e não metade da roleta, no Galar Mine")
        void deveDarAoFixoPesoDeUmPokemonNoGalarMine() {

            //Arrange
            var filtro = new FiltroEncontros(Versao.SWORD, null, EnumSet.of(Metodo.VISIVEL, Metodo.FIXO), null, Modo.PONDERADO);

            //Act
            var lista = swsh("galar-mine", filtro);

            //Assert
            assertEquals(List.of(Metodo.VISIVEL, Metodo.FIXO), lista.metodos());
            assertEquals(1.0 / 7, chance(lista, "Carkol"), TOLERANCIA);
            assertEquals(6.0 / 7 * 0.35, chance(lista, "Rolycoly"), TOLERANCIA);
            assertEquals(1.0, somarProbabilidades(lista), TOLERANCIA);
        }

        @Test
        @DisplayName("Deve aplicar o lugar só às tabelas selvagens")
        void deveAplicarLugarSoAsTabelasSelvagens() {

            //Act
            var lista = sv("south-province-area-one",
                    new FiltroEncontros(Versao.SCARLET, null, EnumSet.of(Metodo.VISIVEL, Metodo.FIXO), "Pradaria", Modo.PONDERADO));

            //Assert
            assertEquals(Set.of("Pradaria"), buscar(lista, "Lechonk").orElseThrow().lugares());
            assertEquals(Set.of(Metodo.FIXO), buscar(lista, "Igglybuff").orElseThrow().metodos());
            assertTrue(buscar(lista, "Wingull").isPresent());
        }

        @Test
        @DisplayName("Deve usar os encontros na água num lugar que só tem água, mesmo com só visíveis marcados")
        void deveUsarMetodosDoLugarQuandoNenhumMarcadoExisteNele() {

            //Act
            var lista = sv("onis-maw", visiveis(Versao.SCARLET, null, "Rio"));

            //Assert
            assertEquals(List.of(Metodo.AGUA), lista.metodos());
            assertEquals(0.5, chance(lista, "Arrokuda"), TOLERANCIA);
            assertEquals(0.5, chance(lista, "Magikarp"), TOLERANCIA);
        }

        @Test
        @DisplayName("Deve ignorar o lugar no Sword/Shield e um lugar que a área não tem")
        void deveIgnorarLugarSemFiltroDeLugar() {

            //Act
            var semLugar = swsh("rolling-fields", padrao(Versao.SWORD, null));
            var comLugar = swsh("rolling-fields", new FiltroEncontros(Versao.SWORD, null, VISIVEIS_E_GRAMA, "Main grass patches", Modo.PONDERADO));
            var lugarDeOutraArea = sv("south-province-area-one", visiveis(Versao.SCARLET, null, "Deserto"));

            //Assert
            assertEquals(semLugar, comLugar);
            assertEquals(sv("south-province-area-one", visiveis(Versao.SCARLET, null, null)), lugarDeOutraArea);
        }

        @Test
        @DisplayName("Deve juntar os níveis das tabelas numa faixa só")
        void deveJuntarNiveisNumaFaixa() {

            //Act
            var pradaria = sv("south-province-area-one", visiveis(Versao.SCARLET, null, "Pradaria"));

            //Assert
            assertEquals("2-8", buscar(pradaria, "Lechonk").orElseThrow().nivel());
            assertEquals("5", buscar(pradaria, "Pachirisu").orElseThrow().nivel());
            assertNull(buscar(swsh("route-1", padrao(Versao.SWORD, null)), "Skwovet").orElseThrow().nivel());
        }

        @Test
        @DisplayName("Deve guardar os métodos, climas e lugares em que cada espécie aparece")
        void deveGuardarMetodosClimasELugares() {

            //Act
            var rota1 = swsh("route-1", padrao(Versao.SWORD, null));
            var neve = swsh("rolling-fields", padrao(Versao.SWORD, Clima.NEVE));

            //Assert
            var skwovet = buscar(rota1, "Skwovet").orElseThrow();
            assertEquals(Set.of(Metodo.VISIVEL, Metodo.GRAMA), skwovet.metodos());
            assertEquals(Set.of(Clima.NORMAL), skwovet.climas());
            assertTrue(skwovet.lugares().isEmpty());
            assertTrue(skwovet.notas().isEmpty());

            var vanillite = buscar(neve, "Vanillite").orElseThrow();
            assertEquals(Set.of("Main grass patches", "Western grass patches"), vanillite.lugares());
        }

        @Test
        @DisplayName("Deve lançar parâmetro inválido quando a versão for de outro jogo")
        void deveLancarParametroInvalidoQuandoVersaoDeOutroJogo() {

            //Act & Assert
            var excecao = assertThrows(ParametroInvalidoException.class,
                    () -> sv("south-province-area-one", visiveis(Versao.SWORD, null, null)));
            assertEquals("Versão inválida para este jogo. Use scarlet ou violet", excecao.getMessage());
        }

        @Test
        @DisplayName("Deve lançar parâmetro inválido quando o clima for de outro jogo")
        void deveLancarParametroInvalidoQuandoClimaDeOutroJogo() {

            //Act & Assert
            var horario = assertThrows(ParametroInvalidoException.class,
                    () -> sv("south-province-area-one", visiveis(Versao.SCARLET, Clima.CHUVA, null)));
            var clima = assertThrows(ParametroInvalidoException.class,
                    () -> swsh("route-1", padrao(Versao.SWORD, Clima.NOITE)));
            assertEquals("Horário inválido para este jogo. Use any, morning, day, evening ou night", horario.getMessage());
            assertEquals("Clima inválido para este jogo. Use any, normal, overcast, rain, thunder, sun, snow, blizzard, sand ou fog", clima.getMessage());
        }

        @Test
        @DisplayName("Deve lançar não encontrado quando a área não existir")
        void deveLancarNaoEncontradoQuandoAreaInexistente() {

            //Act & Assert
            var excecao = assertThrows(RecursoNaoEncontradoException.class,
                    () -> swsh("route-99", padrao(Versao.SWORD, null)));
            assertEquals("Área não encontrada", excecao.getMessage());
        }

        @Test
        @DisplayName("Deve lançar não encontrado quando o jogo não existir")
        void deveLancarNaoEncontradoQuandoJogoInexistente() {

            //Act & Assert
            var excecao = assertThrows(RecursoNaoEncontradoException.class,
                    () -> encontroService.listar("bdsp", "route-1", padrao(Versao.SWORD, null)));
            assertEquals("Jogo não encontrado", excecao.getMessage());
        }
    }

    @Nested
    class juntarNiveis {

        @Test
        @DisplayName("Deve ir do menor ao maior número que aparecer")
        void deveIrDoMenorAoMaiorNumero() {

            //Act & Assert
            assertEquals("2-8", EncontroService.juntarNiveis(List.of("2-8", "5-8", "6")));
            assertEquals("16-23", EncontroService.juntarNiveis(List.of("16-20", "23")));
        }

        @Test
        @DisplayName("Deve mostrar um número só quando a faixa não varia")
        void deveMostrarUmNumeroQuandoFaixaNaoVaria() {

            //Act & Assert
            assertEquals("60", EncontroService.juntarNiveis(List.of("60", "60")));
        }

        @Test
        @DisplayName("Deve retornar nulo quando não houver nível")
        void deveRetornarNuloSemNivel() {

            //Act & Assert
            assertNull(EncontroService.juntarNiveis(List.of()));
        }
    }
}
