package dev.lindmanbassi.nuzroll.domain.enums;

import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Arrays;
import java.util.List;

public enum Jogo {

    SWORD_SHIELD("swsh", "data/swsh_encontros.json", List.of("data/swsh_isle_of_armor.json", "data/swsh_crown_tundra.json"), "img/sprites.png", List.of(Metodo.VISIVEL, Metodo.GRAMA), false),

    SCARLET_VIOLET("sv", "data/sv_encontros.json", List.of("data/sv_teal_mask.json", "data/sv_indigo_disk.json"), "img/sprites-sv.png", List.of(Metodo.VISIVEL), true);

    private final String codigo;
    private final String arquivoDados;
    private final List<String> arquivosDlc;
    private final String imagemSprites;
    private final List<Metodo> metodosPadrao;
    private final boolean filtroDeLugar;

    Jogo(String codigo, String arquivoDados, List<String> arquivosDlc, String imagemSprites, List<Metodo> metodosPadrao, boolean filtroDeLugar) {
        this.codigo = codigo;
        this.arquivoDados = arquivoDados;
        this.arquivosDlc = arquivosDlc;
        this.imagemSprites = imagemSprites;
        this.metodosPadrao = metodosPadrao;
        this.filtroDeLugar = filtroDeLugar;
    }

    @JsonValue
    public String getCodigo() {
        return codigo;
    }

    public String getArquivoDados() {
        return arquivoDados;
    }

    public List<String> getArquivosDlc() {
        return arquivosDlc;
    }

    public String getImagemSprites() {
        return imagemSprites;
    }

    public List<Metodo> getMetodosPadrao() {
        return metodosPadrao;
    }

    public boolean isFiltroDeLugar() {
        return filtroDeLugar;
    }

    public static Jogo deCodigo(String codigo) {
        return Arrays.stream(values())
                .filter(jogo -> jogo.codigo.equals(codigo))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Jogo desconhecido: " + codigo));
    }
}
