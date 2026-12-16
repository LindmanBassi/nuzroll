package dev.lindmanbassi.nuzroll.repository;

import java.util.List;
import java.util.Map;

public record ArquivoTraducoes(Map<String, String> grupos, Map<String, String> areas, Map<String, String> lugares,
                               Map<String, String> especies, Map<String, String> notas, List<String> semTraducao) {
}
