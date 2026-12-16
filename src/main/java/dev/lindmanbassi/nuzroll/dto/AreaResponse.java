package dev.lindmanbassi.nuzroll.dto;

import dev.lindmanbassi.nuzroll.domain.Area;
import dev.lindmanbassi.nuzroll.domain.DadosJogo;
import dev.lindmanbassi.nuzroll.domain.enums.Clima;
import dev.lindmanbassi.nuzroll.domain.enums.Metodo;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.UnaryOperator;

public record AreaResponse(String id, String nome, String grupo, String dlc, List<Clima> climas, boolean condicaoImporta,
                           List<LugarResponse> lugares, Map<String, List<Metodo>> metodos) {

    public static AreaResponse from(Area area, DadosJogo dados, UnaryOperator<String> traduzir) {

        var metodos = new LinkedHashMap<String, List<Metodo>>();
        dados.versoes().forEach(versao -> metodos.put(versao.getCodigo(), area.metodosDisponiveis(versao)));

        return new AreaResponse(
                area.id(),
                traduzir.apply(area.nome()),
                traduzir.apply(area.grupo()),
                area.dlc(),
                area.climas(),
                area.isCondicaoImporta(),
                dados.jogo().isFiltroDeLugar() ? lugares(area, traduzir) : List.of(),
                metodos);
    }

    private static List<LugarResponse> lugares(Area area, UnaryOperator<String> traduzir) {
        return area.lugares()
                .stream()
                .map(lugar -> new LugarResponse(lugar, traduzir.apply(lugar)))
                .toList();
    }
}
