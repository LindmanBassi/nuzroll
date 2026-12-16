package dev.lindmanbassi.nuzroll.dto;

import dev.lindmanbassi.nuzroll.domain.ListaEncontros;
import dev.lindmanbassi.nuzroll.domain.enums.Clima;
import dev.lindmanbassi.nuzroll.domain.enums.Metodo;

import java.util.List;
import java.util.function.UnaryOperator;

public record ListaEncontrosResponse(List<Clima> climas, List<Metodo> metodos, List<EncontroResponse> encontros) {

    public static ListaEncontrosResponse from(ListaEncontros lista, UnaryOperator<String> traduzir) {
        return new ListaEncontrosResponse(
                lista.climas(),
                lista.metodos(),
                lista.encontros().stream().map(encontro -> EncontroResponse.from(encontro, traduzir)).toList());
    }
}
