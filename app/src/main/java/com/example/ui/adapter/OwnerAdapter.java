package com.example.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.RecyclerView;
import com.example.data.entity.Owner;
import com.example.databinding.ItemOwnerRecordBinding;
import com.example.databinding.ItemWeeklyHeaderBinding;
import com.example.model.OwnerWithCarCount;
import com.example.util.WeeklyGroupingUtils;
import com.example.util.WeeklySectionItem;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class OwnerAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    public interface OnOwnerActionListener {
        void onView(OwnerWithCarCount item);
        void onEdit(OwnerWithCarCount item);
        void onDelete(OwnerWithCarCount item);
    }

    private final List<WeeklySectionItem<OwnerWithCarCount>> items = new ArrayList<>();
    private final OnOwnerActionListener listener;

    public OwnerAdapter(OnOwnerActionListener listener) {
        this.listener = listener;
    }

    public void setItems(List<OwnerWithCarCount> rawOwners) {
        List<WeeklySectionItem<OwnerWithCarCount>> newItems = WeeklyGroupingUtils.groupAndFlatten(
                rawOwners,
                item -> (item != null && item.getOwner() != null) ? item.getOwner().getCreatedAt() : 0L
        );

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
                WeeklySectionItem<OwnerWithCarCount> oldItem = items.get(oldItemPosition);
                WeeklySectionItem<OwnerWithCarCount> newItem = newItems != null ? newItems.get(newItemPosition) : null;
                if (oldItem == null || newItem == null || oldItem.getViewType() != newItem.getViewType()) return false;
                if (oldItem.getViewType() == WeeklySectionItem.TYPE_HEADER) {
                    return Objects.equals(oldItem.getHeaderTitle(), newItem.getHeaderTitle());
                } else {
                    OwnerWithCarCount oldO = oldItem.getRecord();
                    OwnerWithCarCount newO = newItem.getRecord();
                    if (oldO == null || oldO.getOwner() == null || newO == null || newO.getOwner() == null) return false;
                    return oldO.getOwner().getOwnerId() == newO.getOwner().getOwnerId();
                }
            }

            @Override
            public boolean areContentsTheSame(int oldItemPosition, int newItemPosition) {
                WeeklySectionItem<OwnerWithCarCount> oldItem = items.get(oldItemPosition);
                WeeklySectionItem<OwnerWithCarCount> newItem = newItems != null ? newItems.get(newItemPosition) : null;
                if (oldItem == null || newItem == null || oldItem.getViewType() != newItem.getViewType()) return false;
                if (oldItem.getViewType() == WeeklySectionItem.TYPE_HEADER) {
                    return Objects.equals(oldItem.getHeaderTitle(), newItem.getHeaderTitle()) &&
                            oldItem.getItemCount() == newItem.getItemCount();
                } else {
                    OwnerWithCarCount oldItemRecord = oldItem.getRecord();
                    OwnerWithCarCount newItemRecord = newItem.getRecord();
                    if (oldItemRecord == null || oldItemRecord.getOwner() == null || newItemRecord == null || newItemRecord.getOwner() == null) {
                        return false;
                    }
                    Owner oldOwner = oldItemRecord.getOwner();
                    Owner newOwner = newItemRecord.getOwner();
                    int oldCount = oldItemRecord.getCarCount();
                    int newCount = newItemRecord.getCarCount();

                    return Objects.equals(oldOwner.getOwnerName(), newOwner.getOwnerName()) &&
                            Objects.equals(oldOwner.getPhoneNumber(), newOwner.getPhoneNumber()) &&
                            Objects.equals(oldOwner.getAge(), newOwner.getAge()) &&
                            Objects.equals(oldOwner.getLocation(), newOwner.getLocation()) &&
                            oldCount == newCount;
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
            ItemOwnerRecordBinding binding = ItemOwnerRecordBinding.inflate(
                    LayoutInflater.from(parent.getContext()), parent, false);
            return new OwnerViewHolder(binding);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        if (getItemViewType(position) == WeeklySectionItem.TYPE_HEADER) {
            ((WeeklyHeaderViewHolder) holder).bind(items.get(position));
        } else {
            ((OwnerViewHolder) holder).bind(items.get(position).getRecord());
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

    class OwnerViewHolder extends RecyclerView.ViewHolder {
        private final ItemOwnerRecordBinding binding;

        public OwnerViewHolder(@NonNull ItemOwnerRecordBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(OwnerWithCarCount item) {
            if (item == null || item.getOwner() == null) return;
            Owner owner = item.getOwner();
            binding.tvOwnerName.setText(owner.getOwnerName() != null ? owner.getOwnerName() : "");

            int count = item.getCarCount();
            binding.tvOwnerCarsBadge.setText(count == 1 ? "1 Car" : count + " Cars");

            binding.tvOwnerLocation.setText(owner.getLocation() != null ? owner.getLocation() : "");
            binding.tvOwnerPhone.setText(owner.getPhoneNumber() != null ? owner.getPhoneNumber() : "");

            if (owner.getAge() != null) {
                binding.tvOwnerAge.setVisibility(View.VISIBLE);
                binding.tvOwnerAge.setText("Age: " + owner.getAge());
            } else {
                binding.tvOwnerAge.setVisibility(View.GONE);
            }

            binding.getRoot().setOnClickListener(v -> {
                if (listener != null) listener.onView(item);
            });
            binding.btnViewOwner.setOnClickListener(v -> {
                if (listener != null) listener.onView(item);
            });
            binding.btnEditOwner.setOnClickListener(v -> {
                if (listener != null) listener.onEdit(item);
            });
            binding.btnDeleteOwner.setOnClickListener(v -> {
                if (listener != null) listener.onDelete(item);
            });
        }
    }
}
