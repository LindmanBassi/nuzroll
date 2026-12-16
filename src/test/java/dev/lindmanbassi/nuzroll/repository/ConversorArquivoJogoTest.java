package dev.lindmanbassi.nuzroll.repository;

import dev.lindmanbassi.nuzroll.domain.Encontro;
import dev.lindmanbassi.nuzroll.domain.enums.Clima;
import dev.lindmanbassi.nuzroll.domain.enums.Jogo;
import dev.lindmanbassi.nuzroll.domain.enums.Metodo;
import dev.lindmanbassi.nuzroll.domain.enums.TipoCondicao;
import dev.lindmanbassi.nuzroll.domain.enums.Versao;
import dev.lindmanbassi.nuzroll.repository.ArquivoJogo.AreaArquivo;
import dev.lindmanbassi.nuzroll.repository.ArquivoJogo.EncontroArquivo;
import dev.lindmanbassi.nuzroll.repository.ArquivoJogo.EspecieArquivo;
import dev.lindmanbassi.nuzroll.repository.ArquivoJogo.FolhaArquivo;
import dev.lindmanbassi.nuzroll.repository.ArquivoJogo.TabelaArquivo;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class ConversorArquivoJogoTest {

    private static final FolhaArquivo FOLHA = new FolhaArquivo(20, 68, 56, 15, null);
    private static final List<String> CLIMAS_SWSH = List.of("normal", "rain", "fog");

    private EspecieArquivo especie(int indiceSprite) {
        return new EspecieArquivo(1, List.of("Normal"), "teste", "Teste", indiceSprite);
    }

    private EncontroArquivo encontroSwsh(String especie) {
        return new EncontroArquivo(especie, 40, 0, null, null, null, null);
    }

    private TabelaArquivo tabela(List<String> climas, EncontroArquivo encontro) {
        return new TabelaArquivo("grass", climas, "Mancha principal", List.of(encontro));
    }

    private ArquivoJogo arquivo(List<String> climasDaArea, TabelaArquivo tabela, Map<String, EspecieArquivo> especies) {
        var area = new AreaArquivo("area-teste", "Área de teste", "Rotas", climasDaArea, List.of(tabela));
        return new ArquivoJogo("swsh", List.of("sword", "shield"), CLIMAS_SWSH, null, List.of(area), especies, FOLHA);
    }

    @Nested
    class converter {

        @Test
        @DisplayName("Deve converter método, climas, lugar e taxas por versão")
        void deveConverterTabela() {

            //Arrange
            var arquivo = arquivo(List.of("normal", "rain"), tabela(List.of("rain"), encontroSwsh("Skwovet")), Map.of("Skwovet", especie(0)));

            //Act
            var dados = ConversorArquivoJogo.converter(arquivo);

            //Assert
            var area = dados.areas().getFirst();
            var tabela = area.tabelas().getFirst();
            assertEquals(List.of(Clima.NORMAL, Clima.CHUVA), area.climas());
            assertEquals(Metodo.GRAMA, tabela.metodo());
            assertEquals(Set.of(Clima.CHUVA), tabela.climas());
            assertEquals("Mancha principal", tabela.lugar());
            assertEquals(List.of(new Encontro("Skwovet", Map.of(Versao.SWORD, 40, Versao.SHIELD, 0), null, null)), tabela.encontros());
        }

        @Test
        @DisplayName("Deve converter jogo, versões, climas e assumir clima quando o tipo de condição não vier")
        void deveConverterDadosDoJogo() {

            //Arrange
            var arquivo = arquivo(List.of("normal"), tabela(List.of("*"), encontroSwsh("Skwovet")), Map.of("Skwovet", especie(0)));

            //Act
            var dados = ConversorArquivoJogo.converter(arquivo);

            //Assert
            assertEquals(Jogo.SWORD_SHIELD, dados.jogo());
            assertEquals(List.of(Versao.SWORD, Versao.SHIELD), dados.versoes());
            assertEquals(List.of(Clima.NORMAL, Clima.CHUVA, Clima.NEBLINA), dados.climas());
            assertEquals(TipoCondicao.CLIMA, dados.tipoCondicao());
        }

        @Test
        @DisplayName("Deve converter horários, taxas do Scarlet/Violet, nível e nota")
        void deveConverterArquivoDoScarletViolet() {

            //Arrange
            var encontro = new EncontroArquivo("Lechonk", null, null, 80, 75, "2-8", "Fixo no mapa");
            var tabela = new TabelaArquivo("ow", List.of("*"), "Pradaria", List.of(encontro));
            var area = new AreaArquivo("area-teste", "Área de teste", "Província Sul", List.of("morning", "night"), List.of(tabela));
            var arquivo = new ArquivoJogo("sv", List.of("scarlet", "violet"), List.of("morning", "day", "evening", "night"),
                    "time", List.of(area), Map.of("Lechonk", especie(0)), FOLHA);

            //Act
            var dados = ConversorArquivoJogo.converter(arquivo);

            //Assert
            var convertido = dados.areas().getFirst().tabelas().getFirst().encontros().getFirst();
            assertEquals(Jogo.SCARLET_VIOLET, dados.jogo());
            assertEquals(TipoCondicao.HORARIO, dados.tipoCondicao());
            assertEquals(Set.of(Clima.MANHA, Clima.NOITE), dados.areas().getFirst().tabelas().getFirst().climas());
            assertEquals(80, convertido.taxa(Versao.SCARLET));
            assertEquals(75, convertido.taxa(Versao.VIOLET));
            assertEquals(0, convertido.taxa(Versao.SWORD));
            assertEquals("2-8", convertido.nivel());
            assertEquals("Fixo no mapa", convertido.nota());
        }

        @Test
        @DisplayName("Deve lançar exceção quando a tabela citar espécie inexistente")
        void deveLancarExcecaoQuandoEspecieInexistente() {

            //Arrange
            var arquivo = arquivo(List.of("normal"), tabela(List.of("normal"), encontroSwsh("Missingno")), Map.of("Skwovet", especie(0)));

            //Act & Assert
            var excecao = assertThrows(IllegalStateException.class, () -> ConversorArquivoJogo.converter(arquivo));
            assertEquals("Área 'area-teste' cita a espécie 'Missingno', que não existe no arquivo", excecao.getMessage());
        }

        @Test
        @DisplayName("Deve lançar exceção quando o índice do sprite estiver fora da folha")
        void deveLancarExcecaoQuandoSpriteForaDaFolha() {

            //Arrange
            var arquivo = arquivo(List.of("normal"), tabela(List.of("normal"), encontroSwsh("Skwovet")), Map.of("Skwovet", especie(300)));

            //Act & Assert
            assertThrows(IllegalStateException.class, () -> ConversorArquivoJogo.converter(arquivo));
        }

        @Test
        @DisplayName("Deve lançar exceção quando o clima for desconhecido")
        void deveLancarExcecaoQuandoClimaDesconhecido() {

            //Arrange
            var arquivo = arquivo(List.of("acid-rain"), tabela(List.of("*"), encontroSwsh("Skwovet")), Map.of("Skwovet", especie(0)));

            //Act & Assert
            assertThrows(IllegalArgumentException.class, () -> ConversorArquivoJogo.converter(arquivo));
        }

        @Test
        @DisplayName("Deve lançar exceção quando a área usar clima que o jogo não tem")
        void deveLancarExcecaoQuandoClimaForaDoJogo() {

            //Arrange
            var arquivo = arquivo(List.of("normal", "snow"), tabela(List.of("*"), encontroSwsh("Skwovet")), Map.of("Skwovet", especie(0)));

            //Act & Assert
            assertThrows(IllegalStateException.class, () -> ConversorArquivoJogo.converter(arquivo));
        }

        @Test
        @DisplayName("Deve lançar exceção quando a tabela usar clima que a área não tem")
        void deveLancarExcecaoQuandoClimaForaDaArea() {

            //Arrange
            var arquivo = arquivo(List.of("normal"), tabela(List.of("fog"), encontroSwsh("Skwovet")), Map.of("Skwovet", especie(0)));

            //Act & Assert
            assertThrows(IllegalStateException.class, () -> ConversorArquivoJogo.converter(arquivo));
        }

        @Test
        @DisplayName("Deve colocar as áreas da DLC depois das do jogo base, com o nome da DLC e as espécies novas")
        void deveJuntarAreasDaDlc() {

            //Arrange
            var arquivo = arquivo(List.of("normal"), tabela(List.of("*"), encontroSwsh("Skwovet")), Map.of("Skwovet", especie(0)));
            var areaDlc = new AreaArquivo("fields-of-honor", "Fields of Honor (DLC - The Isle of Armor)", "Isle of Armor",
                    List.of("normal"), List.of(tabela(List.of("*"), encontroSwsh("Kubfu"))));
            var dlc = new ArquivoDlc("swsh", "The Isle of Armor", List.of(areaDlc), Map.of("Kubfu", especie(1)));

            //Act
            var dados = ConversorArquivoJogo.converter(arquivo, List.of(dlc));

            //Assert
            assertEquals(List.of("area-teste", "fields-of-honor"), dados.areas().stream().map(area -> area.id()).toList());
            assertNull(dados.areas().getFirst().dlc());
            assertEquals("The Isle of Armor", dados.areas().getLast().dlc());
            assertTrue(dados.buscarEspecie("Kubfu").isPresent());
        }

        @Test
        @DisplayName("Deve lançar exceção quando o nome da área da DLC não disser de qual DLC ela é")
        void deveLancarExcecaoQuandoNomeSemDlc() {

            //Arrange
            var arquivo = arquivo(List.of("normal"), tabela(List.of("*"), encontroSwsh("Skwovet")), Map.of("Skwovet", especie(0)));
            var areaDlc = new AreaArquivo("fields-of-honor", "Fields of Honor", "Isle of Armor",
                    List.of("normal"), List.of(tabela(List.of("*"), encontroSwsh("Skwovet"))));
            var dlc = new ArquivoDlc("swsh", "The Isle of Armor", List.of(areaDlc), Map.of());

            //Act & Assert
            var excecao = assertThrows(IllegalStateException.class, () -> ConversorArquivoJogo.converter(arquivo, List.of(dlc)));
            assertTrue(excecao.getMessage().contains("(DLC - The Isle of Armor)"));
        }

        @Test
        @DisplayName("Deve lançar exceção quando a DLC cadastrar de novo uma espécie do jogo base")
        void deveLancarExcecaoQuandoDlcRepetirEspecie() {

            //Arrange
            var arquivo = arquivo(List.of("normal"), tabela(List.of("*"), encontroSwsh("Skwovet")), Map.of("Skwovet", especie(0)));
            var dlc = new ArquivoDlc("swsh", "The Isle of Armor", List.of(), Map.of("Skwovet", especie(1)));

            //Act & Assert
            assertThrows(IllegalStateException.class, () -> ConversorArquivoJogo.converter(arquivo, List.of(dlc)));
        }

        @Test
        @DisplayName("Deve lançar exceção quando a área da DLC repetir o id de uma área do jogo base")
        void deveLancarExcecaoQuandoDlcRepetirArea() {

            //Arrange
            var arquivo = arquivo(List.of("normal"), tabela(List.of("*"), encontroSwsh("Skwovet")), Map.of("Skwovet", especie(0)));
            var areaDlc = new AreaArquivo("area-teste", "Área de teste (DLC - The Isle of Armor)", "Isle of Armor",
                    List.of("normal"), List.of(tabela(List.of("*"), encontroSwsh("Skwovet"))));
            var dlc = new ArquivoDlc("swsh", "The Isle of Armor", List.of(areaDlc), Map.of());

            //Act & Assert
            assertThrows(IllegalStateException.class, () -> ConversorArquivoJogo.converter(arquivo, List.of(dlc)));
        }

        @Test
        @DisplayName("Deve lançar exceção quando a DLC for de outro jogo")
        void deveLancarExcecaoQuandoDlcDeOutroJogo() {

            //Arrange
            var arquivo = arquivo(List.of("normal"), tabela(List.of("*"), encontroSwsh("Skwovet")), Map.of("Skwovet", especie(0)));
            var dlc = new ArquivoDlc("sv", "The Teal Mask", List.of(), Map.of());

            //Act & Assert
            assertThrows(IllegalStateException.class, () -> ConversorArquivoJogo.converter(arquivo, List.of(dlc)));
        }
    }
}
