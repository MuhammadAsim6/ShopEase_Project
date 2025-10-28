package com.example.shopease;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class FaqAdapter extends RecyclerView.Adapter<FaqAdapter.FaqViewHolder> {

    private List<FaqItem> faqItems;

    public FaqAdapter(List<FaqItem> faqItems) {
        this.faqItems = faqItems;
    }

    @NonNull
    @Override
    public FaqViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.activity_faq_item, parent, false);
        return new FaqViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FaqViewHolder holder, int position) {
        FaqItem faqItem = faqItems.get(position);
        holder.questionTextView.setText(faqItem.getQuestion());
        holder.answerTextView.setText(faqItem.getAnswer());

        holder.itemView.setOnClickListener(v -> {
            boolean isExpanded = holder.answerTextView.getVisibility() == View.VISIBLE;
            holder.answerTextView.setVisibility(isExpanded ? View.GONE : View.VISIBLE); //arrow up and down
            holder.expandCollapseIcon.setImageResource(isExpanded ? R.drawable.ic_person : R.drawable.ic_email);
        });
    }

    @Override
    public int getItemCount() {
        return faqItems.size();
    }

    public void setFaqItems(List<FaqItem> faqItems) {
        this.faqItems = faqItems;
        notifyDataSetChanged();
    }

    public static class FaqViewHolder extends RecyclerView.ViewHolder {
        TextView questionTextView;
        TextView answerTextView;
        ImageView expandCollapseIcon;

        public FaqViewHolder(@NonNull View itemView) {
            super(itemView);
            questionTextView = itemView.findViewById(R.id.questionTextView);
            answerTextView = itemView.findViewById(R.id.answerTextView);
            expandCollapseIcon = itemView.findViewById(R.id.expandCollapseIcon);
        }
    }
}