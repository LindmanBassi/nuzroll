package dev.lindmanbassi.nuzroll.repository;

import dev.lindmanbassi.nuzroll.domain.enums.Versao;

import java.util.List;
import java.util.Map;

public record ArquivoJogo(String game, List<String> versions, List<String> weathers, String conditionKind,
                          List<AreaArquivo> areas, Map<String, EspecieArquivo> species, FolhaArquivo sheet) {

    public record AreaArquivo(String id, String name, String group, List<String> weathers, List<TabelaArquivo> tables) {
    }

    public record TabelaArquivo(String method, List<String> weather, String place, List<EncontroArquivo> encounters) {
    }

    public record EncontroArquivo(String species, Integer sword, Integer shield, Integer scarlet, Integer violet,
                                  String level, String note) {

        public int taxa(Versao versao) {
            var taxa = switch (versao) {
                case SWORD -> sword;
                case SHIELD -> shield;
                case SCARLET -> scarlet;
                case VIOLET -> violet;
            };
            return taxa == null ? 0 : taxa;
        }
    }

    public record EspecieArquivo(int dex, List<String> types, String sprite, String name, int i) {
    }

    public record FolhaArquivo(int cols, int w, int h, int rows, Boolean pixel) {
    }
}
