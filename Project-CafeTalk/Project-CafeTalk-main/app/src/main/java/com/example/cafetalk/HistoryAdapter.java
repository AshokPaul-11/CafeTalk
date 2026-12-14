package com.example.cafetalk;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;
import java.util.Locale;

public class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.HistoryViewHolder> {

    private List<WeeklyHistory> weeklyHistoryList;

    public HistoryAdapter(List<WeeklyHistory> weeklyHistoryList) {
        this.weeklyHistoryList = weeklyHistoryList;
    }

    @NonNull
    @Override
    public HistoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_weekly_history, parent, false);
        return new HistoryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull HistoryViewHolder holder, int position) {
        WeeklyHistory history = weeklyHistoryList.get(position);
        holder.bind(history);
    }

    @Override
    public int getItemCount() {
        return weeklyHistoryList.size();
    }

    public void updateData(List<WeeklyHistory> newWeeklyHistoryList) {
        this.weeklyHistoryList = newWeeklyHistoryList;
        notifyDataSetChanged();
    }

    static class HistoryViewHolder extends RecyclerView.ViewHolder {
        private TextView weekNumberText, dateRangeText, descriptionText, hoursText, costText;

        public HistoryViewHolder(@NonNull View itemView) {
            super(itemView);
            weekNumberText = itemView.findViewById(R.id.text_week_number);
            dateRangeText = itemView.findViewById(R.id.text_date_range);
            descriptionText = itemView.findViewById(R.id.text_description);
            hoursText = itemView.findViewById(R.id.text_hours);
            costText = itemView.findViewById(R.id.text_week_cost);
        }

        public void bind(WeeklyHistory history) {
            weekNumberText.setText(history.getWeekNumber());
            dateRangeText.setText(history.getDateRange());
            descriptionText.setText(history.getDescription());

            // Set status color
            if (history.getStatus() != null) {
                switch (history.getStatus()) {
                    case "pending":
                        descriptionText.setTextColor(itemView.getResources().getColor(android.R.color.holo_orange_dark));
                        break;
                    case "preparing":
                        descriptionText.setTextColor(itemView.getResources().getColor(android.R.color.holo_blue_dark));
                        break;
                    case "completed":
                        descriptionText.setTextColor(itemView.getResources().getColor(android.R.color.holo_green_dark));
                        break;
                    default:
                        descriptionText.setTextColor(itemView.getResources().getColor(android.R.color.darker_gray));
                }
            }

            // If hours is 0, it means no orders - show different text
            if (history.getHours() == 0) {
                hoursText.setText("No items");
            } else {
                hoursText.setText(String.format(Locale.getDefault(), "%d items", history.getHours()));
            }

            costText.setText(String.format(Locale.getDefault(), "%.2f TK", history.getCost()));
        }
    }
}