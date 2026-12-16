package dev.lindmanbassi.nuzroll.domain;

import dev.lindmanbassi.nuzroll.domain.enums.Clima;
import dev.lindmanbassi.nuzroll.domain.enums.Metodo;

import java.util.Set;

public record EncontroPossivel(Especie especie, double probabilidade, Set<Metodo> metodos, Set<Clima> climas,
                               Set<String> lugares, String nivel, Set<String> notas) {
}
