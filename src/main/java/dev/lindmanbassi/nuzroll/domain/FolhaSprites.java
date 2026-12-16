package dev.lindmanbassi.nuzroll.domain;

public record FolhaSprites(int colunas, int largura, int altura, int linhas) {

    public int capacidade() {
        return colunas * linhas;
    }
}
