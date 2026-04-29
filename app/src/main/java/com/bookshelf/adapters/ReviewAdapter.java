package com.bookshelf.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bookshelf.R;
import com.bookshelf.models.Review;

import java.util.List;

/**
 * Адаптер для відображення списку відгуків у RecyclerView.
 * Зв'язує дані з моделі Review з елементами інтерфейсу (item_review.xml).
 */
public class ReviewAdapter extends RecyclerView.Adapter<ReviewAdapter.ReviewViewHolder> {

    private List<Review> reviewList;

    public ReviewAdapter(List<Review> reviewList) {
        this.reviewList = reviewList;
    }

    @NonNull
    @Override
    public ReviewViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_review, parent, false);
        return new ReviewViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ReviewViewHolder holder, int position) {
        // Отримуємо об'єкт відгуку з моделі
        Review review = reviewList.get(position);

        // Заповнюємо UI даними з моделі Review
        holder.tvName.setText(review.getReviewerName());
        holder.tvDate.setText(review.getFormattedDate());
        holder.tvScore.setText(review.getScoreStars());
        holder.tvText.setText(review.getText());
    }

    @Override
    public int getItemCount() {
        return reviewList.size();
    }

    /**
     * Оновити список відгуків (Практична 2 — викликається з LiveData observer)
     */
    public void updateList(List<Review> newList) {
        this.reviewList = newList;
        notifyDataSetChanged();
    }

    /**
     * ViewHolder — зберігає посилання на елементи інтерфейсу одного елемента списку
     */
    static class ReviewViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvDate, tvScore, tvText;

        ReviewViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tv_review_name);
            tvDate = itemView.findViewById(R.id.tv_review_date);
            tvScore = itemView.findViewById(R.id.tv_review_score);
            tvText = itemView.findViewById(R.id.tv_review_text);
        }
    }
}
