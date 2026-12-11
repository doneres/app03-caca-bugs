package com.example.bughunter;

import androidx.annotation.ColorRes;
import androidx.annotation.DrawableRes;
import androidx.annotation.StringRes;

/** Classe de modelo: um bug registrado na central. */
public class Bug {

    private final String codigo;
    private final String titulo;
    private final String modulo;
    private final String descricao;
    private final int gravidade;        // 1 a 5
    private boolean corrigido;          // status de resolução
    @DrawableRes
    private final int imagemResId;      // identificador da imagem

    public Bug(String codigo, String titulo, String modulo, String descricao, int gravidade) {
        this.codigo = codigo;
        this.titulo = titulo;
        this.modulo = modulo;
        this.descricao = descricao;
        this.gravidade = gravidade;
        this.corrigido = false;
        this.imagemResId = imagemDe(gravidade);
    }

    /** Aberto passa para corrigido; corrigido volta para aberto. */
    public void alternarStatus() {
        corrigido = !corrigido;
    }

    /** Pontuação = gravidade × 10, apenas se o bug estiver corrigido. */
    public int getPontos() {
        return corrigido ? gravidade * 10 : 0;
    }

    // ---------- Classificação da gravidade ----------

    /** 1 e 2: baixa · 3: média · 4: alta · 5: crítica. */
    @StringRes
    public static int nivelDe(int gravidade) {
        if (gravidade <= 2) return R.string.nivel_baixa;
        if (gravidade == 3) return R.string.nivel_media;
        if (gravidade == 4) return R.string.nivel_alta;
        return R.string.nivel_critica;
    }

    @ColorRes
    public static int corDe(int gravidade) {
        if (gravidade <= 2) return R.color.gravidade_baixa;
        if (gravidade == 3) return R.color.gravidade_media;
        return R.color.gravidade_alta;
    }

    @DrawableRes
    public static int imagemDe(int gravidade) {
        if (gravidade <= 2) return R.drawable.ic_bug_baixa;
        if (gravidade == 3) return R.drawable.ic_bug_media;
        return R.drawable.ic_bug_alta;
    }

    @StringRes
    public static int descricaoImagemDe(int gravidade) {
        if (gravidade <= 2) return R.string.cd_bug_baixa;
        if (gravidade == 3) return R.string.cd_bug_media;
        return R.string.cd_bug_alta;
    }

    // ---------- Getters ----------

    public String getCodigo() { return codigo; }
    public String getTitulo() { return titulo; }
    public String getModulo() { return modulo; }
    public String getDescricao() { return descricao; }
    public int getGravidade() { return gravidade; }
    public boolean isCorrigido() { return corrigido; }
    public int getImagemResId() { return imagemResId; }
}
