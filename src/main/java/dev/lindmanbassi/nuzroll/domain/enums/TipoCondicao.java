package dev.lindmanbassi.nuzroll.domain.enums;

import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Arrays;

public enum TipoCondicao {

    CLIMA("weather", "Clima"),
    HORARIO("time", "Horário");

    private final String codigo;

    private final String nome;

    TipoCondicao(String codigo, String nome) {
        this.codigo = codigo;
        this.nome = nome;
    }

    @JsonValue
    public String getCodigo() {
        return codigo;
    }

    public String getNome() {
        return nome;
    }

    public static TipoCondicao deCodigo(String codigo) {
        return Arrays.stream(values())
                .filter(tipo -> tipo.codigo.equals(codigo))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Tipo de condição desconhecido: " + codigo));
    }
}
