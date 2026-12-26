package com.example.ui.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.RecyclerView;
import com.example.data.entity.Car;
import com.example.databinding.ItemCarRecordBinding;
import com.example.databinding.ItemWeeklyHeaderBinding;
import com.example.model.CarWithOwner;
import com.example.util.WeeklyGroupingUtils;
import com.example.util.WeeklySectionItem;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class CarAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    public interface OnCarActionListener {
        void onView(CarWithOwner carWithOwner);
        void onEdit(CarWithOwner carWithOwner);
        void onDelete(CarWithOwner carWithOwner);
    }

    private final List<WeeklySectionItem<CarWithOwner>> items = new ArrayList<>();
    private final OnCarActionListener listener;

    public CarAdapter(OnCarActionListener listener) {
        this.listener = listener;
    }

    public void setItems(List<CarWithOwner> rawCars) {
        List<WeeklySectionItem<CarWithOwner>> newItems = WeeklyGroupingUtils.groupAndFlatten(
                rawCars,
                item -> (item != null && item.getCar() != null) ? item.getCar().getCreatedAt() : 0L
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
                WeeklySectionItem<CarWithOwner> oldItem = items.get(oldItemPosition);
                WeeklySectionItem<CarWithOwner> newItem = newItems != null ? newItems.get(newItemPosition) : null;
                if (oldItem == null || newItem == null || oldItem.getViewType() != newItem.getViewType()) return false;
                if (oldItem.getViewType() == WeeklySectionItem.TYPE_HEADER) {
                    return Objects.equals(oldItem.getHeaderTitle(), newItem.getHeaderTitle());
                } else {
                    CarWithOwner oldC = oldItem.getRecord();
                    CarWithOwner newC = newItem.getRecord();
                    if (oldC == null || oldC.getCar() == null || newC == null || newC.getCar() == null) return false;
                    return oldC.getCar().getCarId() == newC.getCar().getCarId();
                }
            }

            @Override
            public boolean areContentsTheSame(int oldItemPosition, int newItemPosition) {
                WeeklySectionItem<CarWithOwner> oldItem = items.get(oldItemPosition);
                WeeklySectionItem<CarWithOwner> newItem = newItems != null ? newItems.get(newItemPosition) : null;
                if (oldItem == null || newItem == null || oldItem.getViewType() != newItem.getViewType()) return false;
                if (oldItem.getViewType() == WeeklySectionItem.TYPE_HEADER) {
                    return Objects.equals(oldItem.getHeaderTitle(), newItem.getHeaderTitle()) &&
                            oldItem.getItemCount() == newItem.getItemCount();
                } else {
                    CarWithOwner oldItemRecord = oldItem.getRecord();
                    CarWithOwner newItemRecord = newItem.getRecord();
                    if (oldItemRecord == null || oldItemRecord.getCar() == null || newItemRecord == null || newItemRecord.getCar() == null) {
                        return false;
                    }
                    Car oldCar = oldItemRecord.getCar();
                    Car newCar = newItemRecord.getCar();
                    String oldOwner = oldItemRecord.getOwnerName();
                    String newOwner = newItemRecord.getOwnerName();
                    return Objects.equals(oldCar.getVehicleRegistrationNumber(), newCar.getVehicleRegistrationNumber()) &&
                            Objects.equals(oldCar.getCarName(), newCar.getCarName()) &&
                            oldCar.getModelYear() == newCar.getModelYear() &&
                            Objects.equals(oldCar.getLocation(), newCar.getLocation()) &&
                            Objects.equals(oldCar.getOwnerId(), newCar.getOwnerId()) &&
                            Objects.equals(oldOwner, newOwner);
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
            ItemCarRecordBinding binding = ItemCarRecordBinding.inflate(
                    LayoutInflater.from(parent.getContext()), parent, false);
            return new CarViewHolder(binding);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        if (getItemViewType(position) == WeeklySectionItem.TYPE_HEADER) {
            ((WeeklyHeaderViewHolder) holder).bind(items.get(position));
        } else {
            ((CarViewHolder) holder).bind(items.get(position).getRecord());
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

    class CarViewHolder extends RecyclerView.ViewHolder {
        private final ItemCarRecordBinding binding;

        public CarViewHolder(@NonNull ItemCarRecordBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(CarWithOwner item) {
            if (item == null || item.getCar() == null) return;
            Car car = item.getCar();
            binding.tvCarName.setText(car.getCarName() != null ? car.getCarName() : "");
            binding.tvCarYearBadge.setText(String.valueOf(car.getModelYear()));
            binding.tvCarLocation.setText(car.getLocation() != null ? car.getLocation() : "");

            if (item.getOwnerName() != null && !item.getOwnerName().trim().isEmpty()) {
                binding.tvCarOwner.setText("Owner: " + item.getOwnerName());
                binding.tvCarOwner.setTextColor(binding.getRoot().getContext().getColor(com.example.R.color.secondary_dark));
            } else {
                binding.tvCarOwner.setText("No Owner Assigned");
                binding.tvCarOwner.setTextColor(binding.getRoot().getContext().getColor(com.example.R.color.on_surface_variant));
            }

            binding.getRoot().setOnClickListener(v -> {
                if (listener != null) listener.onView(item);
            });
            binding.btnViewCar.setOnClickListener(v -> {
                if (listener != null) listener.onView(item);
            });
            binding.btnEditCar.setOnClickListener(v -> {
                if (listener != null) listener.onEdit(item);
            });
            binding.btnDeleteCar.setOnClickListener(v -> {
                if (listener != null) listener.onDelete(item);
            });
        }
    }
}
