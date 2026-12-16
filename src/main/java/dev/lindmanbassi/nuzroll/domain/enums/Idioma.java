package dev.lindmanbassi.nuzroll.domain.enums;

import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Arrays;

public enum Idioma {

    PT("pt"),
    EN("en");

    private final String codigo;

    Idioma(String codigo) {
        this.codigo = codigo;
    }

    @JsonValue
    public String getCodigo() {
        return codigo;
    }

    public static Idioma deCodigo(String codigo) {
        return Arrays.stream(values())
                .filter(idioma -> idioma.codigo.equals(codigo))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Idioma desconhecido: " + codigo));
    }
}
