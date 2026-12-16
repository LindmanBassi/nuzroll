package dev.lindmanbassi.nuzroll.dto;

import dev.lindmanbassi.nuzroll.domain.Sorteio;
import dev.lindmanbassi.nuzroll.domain.enums.Clima;
import dev.lindmanbassi.nuzroll.domain.enums.Metodo;

import java.util.List;

public record SorteioResponse(List<Clima> climas, List<Metodo> metodos, List<EncontroResponse> encontros, int indice) {

    public static SorteioResponse from(Sorteio sorteio) {
        var lista = ListaEncontrosResponse.from(sorteio.listaEncontros());
        return new SorteioResponse(lista.climas(), lista.metodos(), lista.encontros(), sorteio.indice());
    }
}
