package com.example.bughunter;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Paint;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.core.view.ViewCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bughunter.databinding.ItemBugBinding;

/**
 * Segura as views de um cartão. Como os cartões são reciclados,
 * bind() redefine TODOS os textos, imagens, cores e estados a cada chamada.
 */
public class BugViewHolder extends RecyclerView.ViewHolder {

    private final ItemBugBinding binding;
    private final View[] blocosGravidade;

    public BugViewHolder(@NonNull ItemBugBinding binding) {
        super(binding.getRoot());
        this.binding = binding;
        this.blocosGravidade = new View[]{
                binding.viewBloco1, binding.viewBloco2, binding.viewBloco3,
                binding.viewBloco4, binding.viewBloco5
        };
    }

    public void bind(Bug bug,
                     BugAdapter.OnBugClickListener cliqueListener,
                     BugAdapter.OnBugLongClickListener cliqueLongoListener) {
        Context ctx = itemView.getContext();
        boolean corrigido = bug.isCorrigido();

        int corGravidade = cor(ctx, Bug.corDe(bug.getGravidade()));
        int corCinza = cor(ctx, R.color.corrigido_cinza);
        int corDestaque = corrigido ? corCinza : corGravidade;

        // ----- Textos -----
        binding.txtCodigo.setText(bug.getCodigo());
        binding.txtTituloBug.setText(bug.getTitulo());
        binding.txtModuloBug.setText(ctx.getString(R.string.modulo_item, bug.getModulo()));
        binding.txtDescricaoBug.setText(bug.getDescricao());
        binding.txtGravidadeBug.setText(ctx.getString(R.string.gravidade_item,
                bug.getGravidade(), ctx.getString(Bug.nivelDe(bug.getGravidade()))));

        // ----- Imagem -----
        if (corrigido) {
            binding.imgBug.setImageResource(R.drawable.ic_bug_corrigido);
            binding.imgBug.setContentDescription(ctx.getString(R.string.cd_bug_corrigido));
        } else {
            binding.imgBug.setImageResource(bug.getImagemResId());
            binding.imgBug.setContentDescription(ctx.getString(Bug.descricaoImagemDe(bug.getGravidade())));
        }

        // ----- Indicadores de gravidade -----
        binding.viewFaixaGravidade.setBackgroundColor(corDestaque);
        tingir(binding.txtGravidadeBug, corDestaque);
        int corVazio = cor(ctx, R.color.gravidade_bloco_vazio);
        for (int i = 0; i < blocosGravidade.length; i++) {
            tingir(blocosGravidade[i], i < bug.getGravidade() ? corDestaque : corVazio);
        }

        // ----- Status: Aberto ou Corrigido -----
        binding.txtStatus.setText(corrigido ? R.string.status_corrigido : R.string.status_aberto);
        binding.txtStatus.setTextColor(cor(ctx, corrigido ? R.color.corrigido_verde : R.color.laranja_alerta));
        tingir(binding.txtStatus, cor(ctx, corrigido ? R.color.status_corrigido_fundo : R.color.status_aberto_fundo));

        // ----- Aparência do cartão -----
        binding.cardBug.setCardBackgroundColor(cor(ctx, corrigido ? R.color.corrigido_fundo : R.color.superficie));
        binding.cardBug.setStrokeColor(cor(ctx, corrigido ? R.color.corrigido_borda : R.color.superficie_borda));

        int flags = binding.txtTituloBug.getPaintFlags();
        binding.txtTituloBug.setPaintFlags(corrigido
                ? flags | Paint.STRIKE_THRU_TEXT_FLAG
                : flags & ~Paint.STRIKE_THRU_TEXT_FLAG);
        float opacidade = corrigido ? 0.6f : 1f;
        binding.txtTituloBug.setAlpha(opacidade);
        binding.txtModuloBug.setAlpha(opacidade);
        binding.txtDescricaoBug.setAlpha(opacidade);

        // ----- Eventos: encaminham o objeto Bug -----
        binding.cardBug.setOnClickListener(v -> cliqueListener.onBugClick(bug));
        binding.cardBug.setOnLongClickListener(v -> {
            cliqueLongoListener.onBugLongClick(bug);
            return true;
        });
    }

    private static int cor(Context ctx, int corRes) {
        return ContextCompat.getColor(ctx, corRes);
    }

    private static void tingir(View view, int cor) {
        ViewCompat.setBackgroundTintList(view, ColorStateList.valueOf(cor));
    }
}
