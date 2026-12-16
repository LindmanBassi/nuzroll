package dev.lindmanbassi.nuzroll.domain;

import dev.lindmanbassi.nuzroll.domain.enums.Clima;
import dev.lindmanbassi.nuzroll.domain.enums.Metodo;

import java.util.List;

public record ListaEncontros(List<Clima> climas, List<Metodo> metodos, List<EncontroPossivel> encontros) {
}
