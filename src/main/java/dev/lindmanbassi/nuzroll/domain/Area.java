package dev.lindmanbassi.nuzroll.domain;

import dev.lindmanbassi.nuzroll.domain.enums.Clima;
import dev.lindmanbassi.nuzroll.domain.enums.Metodo;
import dev.lindmanbassi.nuzroll.domain.enums.Versao;

import java.util.Arrays;
import java.util.List;

public record Area(String id, String nome, String grupo, List<Clima> climas, List<TabelaEncontro> tabelas, String dlc) {

    public List<Metodo> metodosDisponiveis(Versao versao) {
        return metodosDisponiveis(versao, null);
    }

    public List<Metodo> metodosDisponiveis(Versao versao, String lugar) {
        return Arrays.stream(Metodo.values())
                .filter(metodo -> tabelas.stream()
                        .filter(tabela -> lugar == null || !tabela.isSelvagem() || tabela.lugar().equals(lugar))
                        .anyMatch(tabela -> tabela.metodo() == metodo && tabela.total(versao) > 0))
                .toList();
    }

    public List<String> lugares() {
        return tabelas.stream()
                .filter(TabelaEncontro::isSelvagem)
                .filter(TabelaEncontro::temLugar)
                .map(TabelaEncontro::lugar)
                .distinct()
                .toList();
    }

    public boolean isCondicaoImporta() {
        return climas.size() > 1 && tabelas.stream()
                .anyMatch(tabela -> !tabela.climas().containsAll(climas));
    }
}
