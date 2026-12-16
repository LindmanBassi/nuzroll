package dev.lindmanbassi.nuzroll.domain.enums;

import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Arrays;

public enum Clima {

    NORMAL("normal"),
    NUBLADO("overcast"),
    CHUVA("rain"),
    TEMPESTADE("thunder"),
    SOL_FORTE("sun"),
    NEVE("snow"),
    NEVASCA("blizzard"),
    TEMPESTADE_DE_AREIA("sand"),
    NEBLINA("fog"),

    MANHA("morning"),
    DIA("day"),
    FIM_DE_TARDE("evening"),
    NOITE("night");

    private final String codigo;

    Clima(String codigo) {
        this.codigo = codigo;
    }

    @JsonValue
    public String getCodigo() {
        return codigo;
    }

    public static Clima deCodigo(String codigo) {
        return Arrays.stream(values())
                .filter(clima -> clima.codigo.equals(codigo))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Clima desconhecido: " + codigo));
    }
}
