package dev.lindmanbassi.nuzroll.domain;

import java.util.List;

public record Especie(String id, String nome, int dex, List<String> tipos, int indiceSprite) {
}
