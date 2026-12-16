package dev.lindmanbassi.nuzroll.repository;

import dev.lindmanbassi.nuzroll.repository.ArquivoJogo.AreaArquivo;
import dev.lindmanbassi.nuzroll.repository.ArquivoJogo.EspecieArquivo;

import java.util.List;
import java.util.Map;

public record ArquivoDlc(String game, String dlc, List<AreaArquivo> areas, Map<String, EspecieArquivo> species) {
}
