package dev.lindmanbassi.nuzroll.dto;

import dev.lindmanbassi.nuzroll.domain.EncontroPossivel;
import dev.lindmanbassi.nuzroll.domain.enums.Clima;
import dev.lindmanbassi.nuzroll.domain.enums.Metodo;

import java.util.List;
import java.util.Set;

public record EncontroResponse(String especie, String nome, int dex, List<String> tipos, int indiceSprite,
                               double probabilidade, Set<Metodo> metodos, Set<Clima> climas, Set<String> lugares,
                               String nivel, Set<String> notas) {

    public static EncontroResponse from(EncontroPossivel encontro) {
        var especie = encontro.especie();
        return new EncontroResponse(
                especie.id(),
                especie.nome(),
                especie.dex(),
                especie.tipos(),
                especie.indiceSprite(),
                encontro.probabilidade(),
                encontro.metodos(),
                encontro.climas(),
                encontro.lugares(),
                encontro.nivel(),
                encontro.notas());
    }
}
