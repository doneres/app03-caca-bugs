package com.example.bughunter;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.text.Editable;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.SeekBar;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.bughunter.databinding.ActivityMainBinding;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;
import java.util.Locale;

/** Tela única do Caça-Bugs: cadastro, painel e lista de bugs. */
public class MainActivity extends AppCompatActivity
        implements BugAdapter.OnBugClickListener, BugAdapter.OnBugLongClickListener {

    private static final int TAMANHO_MINIMO_DESCRICAO = 10;

    private ActivityMainBinding binding;
    private final ArrayList<Bug> bugs = new ArrayList<>(); // a lista começa vazia
    private BugAdapter adapter;
    private int proximoNumero = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        aplicarMargensDoSistema();
        configurarLista();
        configurarSeekBar();
        binding.btnRegistrar.setOnClickListener(v -> registrarBug());
        atualizarPainel();
    }

    // ===================== Lista =====================

    private void configurarLista() {
        adapter = new BugAdapter(bugs, this, this);
        binding.recyclerBugs.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerBugs.setAdapter(adapter);
    }

    /** Clique: alterna entre aberto e corrigido e atualiza só esse cartão. */
    @Override
    public void onBugClick(Bug bug) {
        int posicao = bugs.indexOf(bug);
        if (posicao == -1) {
            return;
        }
        bug.alternarStatus();
        adapter.notifyItemChanged(posicao);
        atualizarPainel();

        String mensagem = bug.isCorrigido()
                ? getString(R.string.msg_corrigido, bug.getCodigo(), bug.getPontos())
                : getString(R.string.msg_reaberto, bug.getCodigo());
        mostrarMensagem(mensagem);
    }

    /** Clique longo: remove o bug da lista. */
    @Override
    public void onBugLongClick(Bug bug) {
        int posicao = bugs.indexOf(bug);
        if (posicao == -1) {
            return;
        }
        bugs.remove(posicao);
        adapter.notifyItemRemoved(posicao);
        atualizarPainel();
        mostrarMensagem(getString(R.string.msg_removido, bug.getCodigo(), bug.getTitulo()));
    }

    // ===================== Cadastro =====================

    private void configurarSeekBar() {
        atualizarGravidade();
        binding.seekGravidade.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                atualizarGravidade();
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
                // Não utilizado
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                // Não utilizado
            }
        });
    }

    /** A SeekBar vai de 0 a 4; a gravidade vai de 1 a 5. */
    private int gravidadeSelecionada() {
        return binding.seekGravidade.getProgress() + 1;
    }

    private void atualizarGravidade() {
        int gravidade = gravidadeSelecionada();
        binding.txtValorGravidade.setText(getString(R.string.valor_gravidade,
                gravidade, getString(Bug.nivelDe(gravidade))));
        ViewCompat.setBackgroundTintList(binding.txtValorGravidade,
                ColorStateList.valueOf(ContextCompat.getColor(this, Bug.corDe(gravidade))));
    }

    private void registrarBug() {
        if (!formularioValido()) {
            return;
        }

        Bug novo = new Bug(
                gerarCodigo(),
                textoDe(binding.edtTitulo),
                textoDe(binding.edtModulo),
                textoDe(binding.edtDescricao),
                gravidadeSelecionada());

        bugs.add(novo);                              // adiciona ao final
        int posicao = bugs.size() - 1;
        adapter.notifyItemInserted(posicao);          // atualiza só o novo item
        binding.recyclerBugs.smoothScrollToPosition(posicao);

        limparFormulario();
        atualizarPainel();
        mostrarMensagem(getString(R.string.msg_registrado, novo.getCodigo()));
    }

    /** BUG-001, BUG-002, BUG-003… (códigos não são reutilizados após exclusões). */
    private String gerarCodigo() {
        return String.format(Locale.ROOT, "BUG-%03d", proximoNumero++);
    }

    /** Remove a mensagem de erro e o espaço reservado para ela. */
    private void limparErro(TextInputLayout campo) {
        campo.setError(null);
        campo.setErrorEnabled(false);
    }

    private boolean formularioValido() {
        limparErro(binding.tilTitulo);
        limparErro(binding.tilModulo);
        limparErro(binding.tilDescricao);

        if (textoDe(binding.edtTitulo).isEmpty()) {
            binding.tilTitulo.setError(getString(R.string.erro_titulo));
            binding.edtTitulo.requestFocus();
            return false;
        }
        if (textoDe(binding.edtModulo).isEmpty()) {
            binding.tilModulo.setError(getString(R.string.erro_modulo));
            binding.edtModulo.requestFocus();
            return false;
        }
        if (textoDe(binding.edtDescricao).length() < TAMANHO_MINIMO_DESCRICAO) {
            binding.tilDescricao.setError(getString(R.string.erro_descricao, TAMANHO_MINIMO_DESCRICAO));
            binding.edtDescricao.requestFocus();
            return false;
        }
        return true;
    }

    private void limparFormulario() {
        binding.edtTitulo.setText("");
        binding.edtModulo.setText("");
        binding.edtDescricao.setText("");
        binding.seekGravidade.setProgress(0);
        binding.edtTitulo.clearFocus();
        binding.edtModulo.clearFocus();
        binding.edtDescricao.clearFocus();
        esconderTeclado();
    }

    // ===================== Painel =====================

    /** Recalcula total, abertos, corrigidos e pontuação a partir da lista. */
    private void atualizarPainel() {
        int corrigidos = 0;
        int pontos = 0;
        for (Bug bug : bugs) {
            if (bug.isCorrigido()) {
                corrigidos++;
            }
            pontos += bug.getPontos();
        }
        int total = bugs.size();

        binding.txtTotal.setText(String.valueOf(total));
        binding.txtAbertos.setText(String.valueOf(total - corrigidos));
        binding.txtCorrigidos.setText(String.valueOf(corrigidos));
        binding.txtPontos.setText(String.valueOf(pontos));

        binding.txtListaVazia.setVisibility(bugs.isEmpty() ? View.VISIBLE : View.GONE);
    }

    // ===================== Utilitários =====================

    private void mostrarMensagem(String mensagem) {
        Snackbar.make(binding.getRoot(), mensagem, Snackbar.LENGTH_SHORT).show();
    }

    private void esconderTeclado() {
        InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
        if (imm != null) {
            imm.hideSoftInputFromWindow(binding.getRoot().getWindowToken(), 0);
        }
    }

    private String textoDe(EditText campo) {
        Editable texto = campo.getText();
        return texto == null ? "" : texto.toString().trim();
    }

    /** Soma ao padding o espaço das barras do sistema e do teclado. */
    private void aplicarMargensDoSistema() {
        View raiz = binding.getRoot();
        int esquerda = raiz.getPaddingLeft();
        int topo = raiz.getPaddingTop();
        int direita = raiz.getPaddingRight();
        int base = raiz.getPaddingBottom();

        ViewCompat.setOnApplyWindowInsetsListener(raiz, (view, insets) -> {
            Insets barras = insets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            view.setPadding(esquerda + barras.left, topo + barras.top,
                    direita + barras.right, base + barras.bottom);
            return insets;
        });
    }
}
