package com.bookshelf.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bookshelf.R;
import com.bookshelf.models.Author;

import java.util.List;

/**
 * Адаптер для відображення списку авторів у RecyclerView.
 * Зв'язує дані з моделі Author з елементами інтерфейсу (item_author.xml).
 */
public class AuthorAdapter extends RecyclerView.Adapter<AuthorAdapter.AuthorViewHolder> {

    private List<Author> authorList;

    public AuthorAdapter(List<Author> authorList) {
        this.authorList = authorList;
    }

    @NonNull
    @Override
    public AuthorViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_author, parent, false);
        return new AuthorViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AuthorViewHolder holder, int position) {
        // Отримуємо об'єкт автора з моделі
        Author author = authorList.get(position);

        // Заповнюємо UI даними з моделі Author
        holder.tvName.setText(author.getName());
        holder.tvInfo.setText(author.getCountry() + ", " + author.getBirthYear() + " р.");
        holder.tvBooksCount.setText("Написано книг: " + author.getBooksCount());
        holder.tvBio.setText(author.getBiography());
    }

    @Override
    public int getItemCount() {
        return authorList.size();
    }

    /**
     * Оновити список авторів (Практична 2 — викликається з LiveData observer)
     */
    public void updateList(List<Author> newList) {
        this.authorList = newList;
        notifyDataSetChanged();
    }

    /**
     * ViewHolder — зберігає посилання на елементи інтерфейсу одного елемента списку
     */
    static class AuthorViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvInfo, tvBooksCount, tvBio;

        AuthorViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tv_author_name);
            tvInfo = itemView.findViewById(R.id.tv_author_info);
            tvBooksCount = itemView.findViewById(R.id.tv_author_books_count);
            tvBio = itemView.findViewById(R.id.tv_author_bio);
        }
    }
}
