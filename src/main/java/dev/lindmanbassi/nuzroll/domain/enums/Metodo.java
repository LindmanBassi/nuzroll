package dev.lindmanbassi.nuzroll.domain.enums;

import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Arrays;

public enum Metodo {

    VISIVEL("ow", true),

    GRAMA("grass", true),

    AGUA("water", true),

    PESCA("fish", true),

    ARVORE("tree", true),

    PRESENTE("gift", false),

    TROCA("trade", false),

    FOSSIL("fossil", false),

    ESTATICO("static", false),

    FIXO("fixed", false);

    private final String codigo;

    private final boolean selvagem;

    Metodo(String codigo, boolean selvagem) {
        this.codigo = codigo;
        this.selvagem = selvagem;
    }

    @JsonValue
    public String getCodigo() {
        return codigo;
    }

    public boolean isSelvagem() {
        return selvagem;
    }

    public boolean isPesoPorEspecie() {
        return this == ARVORE || !selvagem;
    }

    public static Metodo deCodigo(String codigo) {
        return Arrays.stream(values())
                .filter(metodo -> metodo.codigo.equals(codigo))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Método de encontro desconhecido: " + codigo));
    }
}
