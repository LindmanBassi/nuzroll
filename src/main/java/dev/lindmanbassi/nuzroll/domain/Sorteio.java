package dev.lindmanbassi.nuzroll.domain;

public record Sorteio(ListaEncontros listaEncontros, int indice) {

    public EncontroPossivel sorteado() {
        return listaEncontros.encontros().get(indice);
    }
}
