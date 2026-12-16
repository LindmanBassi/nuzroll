package dev.lindmanbassi.nuzroll.dto;

import dev.lindmanbassi.nuzroll.domain.EncontroPossivel;
import dev.lindmanbassi.nuzroll.domain.enums.Clima;
import dev.lindmanbassi.nuzroll.domain.enums.Metodo;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.UnaryOperator;
import java.util.stream.Collectors;

public record EncontroResponse(String especie, String nome, int dex, List<String> tipos, int indiceSprite,
                               double probabilidade, Set<Metodo> metodos, Set<Clima> climas, Set<String> lugares,
                               String nivel, Set<String> notas) {

    public static EncontroResponse from(EncontroPossivel encontro, UnaryOperator<String> traduzir) {
        var especie = encontro.especie();
        return new EncontroResponse(
                especie.id(),
                traduzir.apply(especie.nome()),
                especie.dex(),
                especie.tipos(),
                especie.indiceSprite(),
                encontro.probabilidade(),
                encontro.metodos(),
                encontro.climas(),
                traduzirTodos(encontro.lugares(), traduzir),
                encontro.nivel(),
                traduzirTodos(encontro.notas(), traduzir));
    }

    private static Set<String> traduzirTodos(Set<String> textos, UnaryOperator<String> traduzir) {
        return textos.stream()
                .map(traduzir)
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }
}
