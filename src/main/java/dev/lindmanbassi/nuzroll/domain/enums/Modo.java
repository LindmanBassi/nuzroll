package dev.lindmanbassi.nuzroll.domain.enums;

import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Arrays;

public enum Modo {

    SIMPLES("simple"),

    PONDERADO("weighted");

    private final String codigo;

    Modo(String codigo) {
        this.codigo = codigo;
    }

    @JsonValue
    public String getCodigo() {
        return codigo;
    }

    public static Modo deCodigo(String codigo) {
        return Arrays.stream(values())
                .filter(modo -> modo.codigo.equals(codigo))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Modo desconhecido: " + codigo));
    }
}
