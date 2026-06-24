package com.example.wordbook;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class WordAdapter extends RecyclerView.Adapter<WordAdapter.WordViewHolder> {

    public interface OnEditListener { void onEdit(Word word); }
    public interface OnDeleteListener { void onDelete(Word word); }

    private List<Word> wordList = new ArrayList<>();
    private Context context;
    private OnEditListener editListener;
    private OnDeleteListener deleteListener;

    public WordAdapter(Context context, OnEditListener editListener, OnDeleteListener deleteListener) {
        this.context = context;
        this.editListener = editListener;
        this.deleteListener = deleteListener;
    }

    public void setWords(List<Word> words) {
        this.wordList = words;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public WordViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_word, parent, false);
        return new WordViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull WordViewHolder holder, int position) {
        Word word = wordList.get(position);
        holder.tvEnglish.setText(word.getEnglish());
        holder.tvKorean.setText(word.getKorean());
        holder.tvAccuracy.setText("정확도: " + word.getAccuracyString());

        if (word.getExample() != null && !word.getExample().isEmpty()) {
            holder.tvExample.setText("예문: " + word.getExample());
            holder.tvExample.setVisibility(View.VISIBLE);
        } else {
            holder.tvExample.setVisibility(View.GONE);
        }

        holder.btnEdit.setOnClickListener(v -> editListener.onEdit(word));
        holder.btnDelete.setOnClickListener(v -> deleteListener.onDelete(word));
    }

    @Override
    public int getItemCount() { return wordList.size(); }

    static class WordViewHolder extends RecyclerView.ViewHolder {
        TextView tvEnglish, tvKorean, tvExample, tvAccuracy;
        ImageButton btnEdit, btnDelete;

        WordViewHolder(@NonNull View itemView) {
            super(itemView);
            tvEnglish = itemView.findViewById(R.id.tvEnglish);
            tvKorean = itemView.findViewById(R.id.tvKorean);
            tvExample = itemView.findViewById(R.id.tvExample);
            tvAccuracy = itemView.findViewById(R.id.tvAccuracy);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
