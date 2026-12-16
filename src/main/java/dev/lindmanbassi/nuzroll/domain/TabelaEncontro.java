package dev.lindmanbassi.nuzroll.domain;

import dev.lindmanbassi.nuzroll.domain.enums.Clima;
import dev.lindmanbassi.nuzroll.domain.enums.Metodo;
import dev.lindmanbassi.nuzroll.domain.enums.Versao;

import java.util.List;
import java.util.Set;

public record TabelaEncontro(Metodo metodo, Set<Clima> climas, String lugar, List<Encontro> encontros) {

    public boolean valePara(Clima clima) {
        return climas.contains(clima);
    }

    public int total(Versao versao) {
        return encontros.stream()
                .mapToInt(encontro -> encontro.taxa(versao))
                .sum();
    }

    public boolean temLugar() {
        return !lugar.isBlank();
    }

    public boolean isSelvagem() {
        return metodo.isSelvagem();
    }
}
