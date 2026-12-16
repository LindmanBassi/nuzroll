package dev.lindmanbassi.nuzroll.domain;

import dev.lindmanbassi.nuzroll.domain.enums.Versao;

import java.util.Map;

public record Encontro(String especie, Map<Versao, Integer> taxas, String nivel, String nota) {

    public int taxa(Versao versao) {
        return taxas.getOrDefault(versao, 0);
    }
}
