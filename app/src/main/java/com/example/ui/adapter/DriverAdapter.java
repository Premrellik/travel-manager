package com.example.ui.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.RecyclerView;
import com.example.R;
import com.example.data.entity.Driver;
import com.example.databinding.ItemDriverRecordBinding;
import com.example.databinding.ItemWeeklyHeaderBinding;
import com.example.util.WeeklyGroupingUtils;
import com.example.util.WeeklySectionItem;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class DriverAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    public interface OnDriverActionListener {
        void onView(Driver driver);
        void onEdit(Driver driver);
        void onDelete(Driver driver);
    }

    private final List<WeeklySectionItem<Driver>> items = new ArrayList<>();
    private final OnDriverActionListener listener;

    public DriverAdapter(OnDriverActionListener listener) {
        this.listener = listener;
    }

    public void setItems(List<Driver> rawDrivers) {
        List<WeeklySectionItem<Driver>> newItems = WeeklyGroupingUtils.groupAndFlatten(rawDrivers, Driver::getCreatedAt);

        DiffUtil.DiffResult diffResult = DiffUtil.calculateDiff(new DiffUtil.Callback() {
            @Override
            public int getOldListSize() {
                return items.size();
            }

            @Override
            public int getNewListSize() {
                return newItems != null ? newItems.size() : 0;
            }

            @Override
            public boolean areItemsTheSame(int oldItemPosition, int newItemPosition) {
                WeeklySectionItem<Driver> oldItem = items.get(oldItemPosition);
                WeeklySectionItem<Driver> newItem = newItems != null ? newItems.get(newItemPosition) : null;
                if (oldItem == null || newItem == null || oldItem.getViewType() != newItem.getViewType()) return false;
                if (oldItem.getViewType() == WeeklySectionItem.TYPE_HEADER) {
                    return Objects.equals(oldItem.getHeaderTitle(), newItem.getHeaderTitle());
                } else {
                    Driver oldD = oldItem.getRecord();
                    Driver newD = newItem.getRecord();
                    if (oldD == null || newD == null) return false;
                    return oldD.getDriverId() == newD.getDriverId();
                }
            }

            @Override
            public boolean areContentsTheSame(int oldItemPosition, int newItemPosition) {
                WeeklySectionItem<Driver> oldItem = items.get(oldItemPosition);
                WeeklySectionItem<Driver> newItem = newItems != null ? newItems.get(newItemPosition) : null;
                if (oldItem == null || newItem == null || oldItem.getViewType() != newItem.getViewType()) return false;
                if (oldItem.getViewType() == WeeklySectionItem.TYPE_HEADER) {
                    return Objects.equals(oldItem.getHeaderTitle(), newItem.getHeaderTitle()) &&
                            oldItem.getItemCount() == newItem.getItemCount();
                } else {
                    Driver oldD = oldItem.getRecord();
                    Driver newD = newItem.getRecord();
                    if (oldD == null || newD == null) return false;
                    return Objects.equals(oldD.getName(), newD.getName()) &&
                            oldD.getAge() == newD.getAge() &&
                            oldD.getExperience() == newD.getExperience() &&
                            Objects.equals(oldD.getLocation(), newD.getLocation()) &&
                            Objects.equals(oldD.getPhoneNumber(), newD.getPhoneNumber());
                }
            }
        });

        items.clear();
        if (newItems != null) {
            items.addAll(newItems);
        }
        diffResult.dispatchUpdatesTo(this);
    }

    @Override
    public int getItemViewType(int position) {
        return items.get(position).getViewType();
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (viewType == WeeklySectionItem.TYPE_HEADER) {
            ItemWeeklyHeaderBinding binding = ItemWeeklyHeaderBinding.inflate(
                    LayoutInflater.from(parent.getContext()), parent, false);
            return new WeeklyHeaderViewHolder(binding);
        } else {
            ItemDriverRecordBinding binding = ItemDriverRecordBinding.inflate(
                    LayoutInflater.from(parent.getContext()), parent, false);
            return new DriverViewHolder(binding);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        if (getItemViewType(position) == WeeklySectionItem.TYPE_HEADER) {
            ((WeeklyHeaderViewHolder) holder).bind(items.get(position));
        } else {
            ((DriverViewHolder) holder).bind(items.get(position).getRecord());
        }
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class WeeklyHeaderViewHolder extends RecyclerView.ViewHolder {
        private final ItemWeeklyHeaderBinding binding;

        public WeeklyHeaderViewHolder(@NonNull ItemWeeklyHeaderBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(WeeklySectionItem<?> headerItem) {
            binding.tvWeeklyHeaderTitle.setText(headerItem.getHeaderTitle());
            int count = headerItem.getItemCount();
            String countText = count == 1 ? "1 record" : count + " records";
            binding.tvWeeklyHeaderBadge.setText(countText);
        }
    }

    class DriverViewHolder extends RecyclerView.ViewHolder {
        private final ItemDriverRecordBinding binding;

        public DriverViewHolder(@NonNull ItemDriverRecordBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(Driver driver) {
            if (driver == null) return;
            binding.tvDriverName.setText(driver.getName() != null ? driver.getName() : "");
            binding.tvDriverAgeBadge.setText(driver.getAge() + " yrs");
            binding.tvDriverExpBadge.setText(driver.getExperience() + " yrs exp");
            binding.tvDriverLocation.setText(driver.getLocation() != null ? driver.getLocation() : "");
            binding.tvDriverPhone.setText(driver.getPhoneNumber() != null ? driver.getPhoneNumber() : "");

            binding.getRoot().setOnClickListener(v -> {
                if (listener != null) listener.onView(driver);
            });
            binding.btnViewDriver.setOnClickListener(v -> {
                if (listener != null) listener.onView(driver);
            });
            binding.btnEditDriver.setOnClickListener(v -> {
                if (listener != null) listener.onEdit(driver);
            });
            binding.btnDeleteDriver.setOnClickListener(v -> {
                if (listener != null) listener.onDelete(driver);
            });
        }
    }
}
