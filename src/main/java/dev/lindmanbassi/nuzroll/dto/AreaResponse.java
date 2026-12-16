package dev.lindmanbassi.nuzroll.dto;

import dev.lindmanbassi.nuzroll.domain.Area;
import dev.lindmanbassi.nuzroll.domain.DadosJogo;
import dev.lindmanbassi.nuzroll.domain.enums.Clima;
import dev.lindmanbassi.nuzroll.domain.enums.Metodo;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public record AreaResponse(String id, String nome, String grupo, String dlc, List<Clima> climas, boolean condicaoImporta,
                           List<String> lugares, Map<String, List<Metodo>> metodos) {

    public static AreaResponse from(Area area, DadosJogo dados) {

        var metodos = new LinkedHashMap<String, List<Metodo>>();
        dados.versoes().forEach(versao -> metodos.put(versao.getCodigo(), area.metodosDisponiveis(versao)));

        return new AreaResponse(
                area.id(),
                area.nome(),
                area.grupo(),
                area.dlc(),
                area.climas(),
                area.isCondicaoImporta(),
                dados.jogo().isFiltroDeLugar() ? area.lugares() : List.of(),
                metodos);
    }
}
