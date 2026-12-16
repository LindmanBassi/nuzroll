package dev.lindmanbassi.nuzroll.dto;

import dev.lindmanbassi.nuzroll.domain.ListaEncontros;
import dev.lindmanbassi.nuzroll.domain.enums.Clima;
import dev.lindmanbassi.nuzroll.domain.enums.Metodo;

import java.util.List;

public record ListaEncontrosResponse(List<Clima> climas, List<Metodo> metodos, List<EncontroResponse> encontros) {

    public static ListaEncontrosResponse from(ListaEncontros lista) {
        return new ListaEncontrosResponse(
                lista.climas(),
                lista.metodos(),
                lista.encontros().stream().map(EncontroResponse::from).toList());
    }
}
