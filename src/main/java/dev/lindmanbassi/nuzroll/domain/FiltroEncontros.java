package dev.lindmanbassi.nuzroll.domain;

import dev.lindmanbassi.nuzroll.domain.enums.Clima;
import dev.lindmanbassi.nuzroll.domain.enums.Metodo;
import dev.lindmanbassi.nuzroll.domain.enums.Modo;
import dev.lindmanbassi.nuzroll.domain.enums.Versao;

import java.util.Set;

public record FiltroEncontros(Versao versao, Clima clima, Set<Metodo> metodos, String lugar, Modo modo) {

    public boolean isQualquerClima() {
        return clima == null;
    }

    public boolean isQualquerLugar() {
        return lugar == null;
    }
}
