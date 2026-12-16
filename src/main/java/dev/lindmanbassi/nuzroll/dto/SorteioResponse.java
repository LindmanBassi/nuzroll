package dev.lindmanbassi.nuzroll.dto;

import dev.lindmanbassi.nuzroll.domain.Sorteio;
import dev.lindmanbassi.nuzroll.domain.enums.Clima;
import dev.lindmanbassi.nuzroll.domain.enums.Metodo;

import java.util.List;
import java.util.function.UnaryOperator;

public record SorteioResponse(List<Clima> climas, List<Metodo> metodos, List<EncontroResponse> encontros, int indice) {

    public static SorteioResponse from(Sorteio sorteio, UnaryOperator<String> traduzir) {
        var lista = ListaEncontrosResponse.from(sorteio.listaEncontros(), traduzir);
        return new SorteioResponse(lista.climas(), lista.metodos(), lista.encontros(), sorteio.indice());
    }
}
