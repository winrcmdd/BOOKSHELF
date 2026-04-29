package com.bookshelf.adapters;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bookshelf.R;
import com.bookshelf.db.BookEntity;
import com.bookshelf.db.EntityMapper;
import com.bookshelf.models.Book;

import java.util.List;

/**
 * Адаптер для відображення списку книг у RecyclerView.
 *
 * Практична 2: приймає List<BookEntity> замість List<Book>,
 * щоб мати доступ до syncStatus для відображення на картці.
 */
public class BookAdapter extends RecyclerView.Adapter<BookAdapter.BookViewHolder> {

    private List<BookEntity> bookEntityList;
    private OnBookClickListener listener;

    /**
     * Інтерфейс для обробки натискання на книгу у списку
     */
    public interface OnBookClickListener {
        void onBookClick(Book book);
    }

    public BookAdapter(List<BookEntity> bookEntityList, OnBookClickListener listener) {
        this.bookEntityList = bookEntityList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public BookViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_book, parent, false);
        return new BookViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BookViewHolder holder, int position) {
        BookEntity entity = bookEntityList.get(position);
        Book book = EntityMapper.toBook(entity);

        // Заповнюємо UI даними з моделі Book
        holder.tvTitle.setText(book.getTitle());
        holder.tvAuthor.setText(book.getAuthor());
        holder.tvRating.setText(book.getRatingStars());

        // Встановлюємо статус прочитання
        if (book.isRead()) {
            holder.tvStatus.setText("Прочитано");
            holder.tvStatus.setTextColor(Color.parseColor("#4CAF50"));
            holder.tvStatus.setBackgroundColor(Color.parseColor("#E8F5E9"));
        } else {
            holder.tvStatus.setText("Не прочитано");
            holder.tvStatus.setTextColor(Color.parseColor("#F44336"));
            holder.tvStatus.setBackgroundColor(Color.parseColor("#FFEBEE"));
        }

        // Відображення syncStatus (Практична 2 — offline-first)
        String syncStatus = entity.getSyncStatus();
        if (syncStatus != null) {
            switch (syncStatus) {
                case "SYNCED":
                    holder.tvSyncStatus.setText("\u2714 \u0421\u0438\u043d\u0445\u0440\u043e\u043d\u0456\u0437\u043e\u0432\u0430\u043d\u043e");
                    holder.tvSyncStatus.setTextColor(Color.parseColor("#4CAF50"));
                    holder.tvSyncStatus.setBackgroundColor(Color.parseColor("#E8F5E9"));
                    break;
                case "PENDING":
                    holder.tvSyncStatus.setText("\u23f3 \u041e\u0447\u0456\u043a\u0443\u0454 \u0441\u0438\u043d\u0445\u0440\u043e\u043d\u0456\u0437\u0430\u0446\u0456\u0457");
                    holder.tvSyncStatus.setTextColor(Color.parseColor("#FF6F00"));
                    holder.tvSyncStatus.setBackgroundColor(Color.parseColor("#FFF3E0"));
                    break;
                case "ERROR":
                    holder.tvSyncStatus.setText("\u26a0 \u041f\u043e\u043c\u0438\u043b\u043a\u0430");
                    holder.tvSyncStatus.setTextColor(Color.parseColor("#F44336"));
                    holder.tvSyncStatus.setBackgroundColor(Color.parseColor("#FFEBEE"));
                    break;
                default:
                    holder.tvSyncStatus.setText(syncStatus);
                    holder.tvSyncStatus.setTextColor(Color.parseColor("#757575"));
                    break;
            }
        }

        // Обробка натискання — передаємо об'єкт моделі
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onBookClick(book);
            }
        });
    }

    @Override
    public int getItemCount() {
        return bookEntityList.size();
    }

    /**
     * Оновлює список книг (приймає BookEntity для доступу до syncStatus)
     */
    public void updateList(List<BookEntity> newList) {
        this.bookEntityList = newList;
        notifyDataSetChanged();
    }

    /**
     * ViewHolder — зберігає посилання на елементи інтерфейсу одного елемента списку
     */
    static class BookViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvAuthor, tvRating, tvStatus, tvSyncStatus;

        BookViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tv_book_title);
            tvAuthor = itemView.findViewById(R.id.tv_book_author);
            tvRating = itemView.findViewById(R.id.tv_book_rating);
            tvStatus = itemView.findViewById(R.id.tv_book_status);
            tvSyncStatus = itemView.findViewById(R.id.tv_book_sync_status);
        }
    }
}
