package com.example.bughunter;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bughunter.databinding.ItemBugBinding;

import java.util.List;

/** Liga a lista de bugs aos cartões da RecyclerView. */
public class BugAdapter extends RecyclerView.Adapter<BugViewHolder> {

    /** Clique simples: recebe o próprio objeto Bug, não a posição. */
    public interface OnBugClickListener {
        void onBugClick(Bug bug);
    }

    /** Clique longo: recebe o próprio objeto Bug, não a posição. */
    public interface OnBugLongClickListener {
        void onBugLongClick(Bug bug);
    }

    private final List<Bug> bugs;
    private final OnBugClickListener cliqueListener;
    private final OnBugLongClickListener cliqueLongoListener;

    public BugAdapter(List<Bug> bugs,
                      OnBugClickListener cliqueListener,
                      OnBugLongClickListener cliqueLongoListener) {
        this.bugs = bugs;
        this.cliqueListener = cliqueListener;
        this.cliqueLongoListener = cliqueLongoListener;
    }

    @NonNull
    @Override
    public BugViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemBugBinding binding = ItemBugBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new BugViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull BugViewHolder holder, int position) {
        holder.bind(bugs.get(position), cliqueListener, cliqueLongoListener);
    }

    @Override
    public int getItemCount() {
        return bugs.size();
    }
}
