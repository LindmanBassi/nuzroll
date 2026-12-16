package dev.lindmanbassi.nuzroll.domain.enums;

import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Arrays;

public enum Versao {

    SWORD("sword"),
    SHIELD("shield"),
    SCARLET("scarlet"),
    VIOLET("violet");

    private final String codigo;

    Versao(String codigo) {
        this.codigo = codigo;
    }

    @JsonValue
    public String getCodigo() {
        return codigo;
    }

    public static Versao deCodigo(String codigo) {
        return Arrays.stream(values())
                .filter(versao -> versao.codigo.equals(codigo))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Versão desconhecida: " + codigo));
    }
}
