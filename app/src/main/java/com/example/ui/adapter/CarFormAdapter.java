package com.example.ui.adapter;

import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.databinding.ItemCarFormCardBinding;
import com.example.model.CarFormItem;
import java.util.ArrayList;
import java.util.List;

public class CarFormAdapter extends RecyclerView.Adapter<CarFormAdapter.CarFormViewHolder> {

    public interface OnCarFormRemoveListener {
        void onRemoveCarForm(int position, CarFormItem item);
    }

    private final List<CarFormItem> items = new ArrayList<>();
    private final OnCarFormRemoveListener removeListener;

    public CarFormAdapter(OnCarFormRemoveListener removeListener) {
        this.removeListener = removeListener;
    }

    public List<CarFormItem> getItems() {
        return items;
    }

    public void setItems(List<CarFormItem> newItems) {
        this.items.clear();
        if (newItems != null) {
            this.items.addAll(newItems);
        }
        notifyDataSetChanged();
    }

    public void addCarForm(CarFormItem item) {
        this.items.add(item);
        notifyItemInserted(this.items.size() - 1);
    }

    public void removeCarForm(int position) {
        if (position >= 0 && position < items.size()) {
            this.items.remove(position);
            notifyItemRemoved(position);
            notifyItemRangeChanged(position, items.size() - position);
        }
    }

    @NonNull
    @Override
    public CarFormViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemCarFormCardBinding binding = ItemCarFormCardBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new CarFormViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull CarFormViewHolder holder, int position) {
        holder.bind(items.get(position), position);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    class CarFormViewHolder extends RecyclerView.ViewHolder {
        private final ItemCarFormCardBinding binding;
        private TextWatcher regWatcher;
        private TextWatcher nameWatcher;
        private TextWatcher yearWatcher;
        private TextWatcher locWatcher;

        public CarFormViewHolder(@NonNull ItemCarFormCardBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(CarFormItem item, int position) {
            binding.tvCarFormTitle.setText(binding.getRoot().getContext().getString(com.example.R.string.car_form_label, position + 1));

            // Remove previous text watchers to avoid multi-triggering
            if (regWatcher != null) binding.etVehicleRegNum.removeTextChangedListener(regWatcher);
            if (nameWatcher != null) binding.etCarName.removeTextChangedListener(nameWatcher);
            if (yearWatcher != null) binding.etCarYear.removeTextChangedListener(yearWatcher);
            if (locWatcher != null) binding.etCarLocation.removeTextChangedListener(locWatcher);

            // Set text values
            binding.etVehicleRegNum.setText(item.getVehicleRegistrationNumber());
            binding.etCarName.setText(item.getCarName());
            binding.etCarYear.setText(item.getModelYearStr());
            binding.etCarLocation.setText(item.getLocation());

            // Display inline error states
            binding.tilVehicleRegNum.setError(item.getRegNumError());
            binding.tilCarName.setError(item.getCarNameError());
            binding.tilCarYear.setError(item.getModelYearError());
            binding.tilCarLocation.setError(item.getLocationError());

            // Attach new text watchers
            regWatcher = createWatcher(text -> {
                item.setVehicleRegistrationNumber(text);
                item.setRegNumError(null);
                binding.tilVehicleRegNum.setError(null);
            });
            nameWatcher = createWatcher(text -> {
                item.setCarName(text);
                item.setCarNameError(null);
                binding.tilCarName.setError(null);
            });
            yearWatcher = createWatcher(text -> {
                item.setModelYearStr(text);
                item.setModelYearError(null);
                binding.tilCarYear.setError(null);
            });
            locWatcher = createWatcher(text -> {
                item.setLocation(text);
                item.setLocationError(null);
                binding.tilCarLocation.setError(null);
            });

            binding.etVehicleRegNum.addTextChangedListener(regWatcher);
            binding.etCarName.addTextChangedListener(nameWatcher);
            binding.etCarYear.addTextChangedListener(yearWatcher);
            binding.etCarLocation.addTextChangedListener(locWatcher);

            binding.btnRemoveCar.setOnClickListener(v -> {
                int pos = getBindingAdapterPosition();
                if (pos != RecyclerView.NO_POSITION && removeListener != null) {
                    removeListener.onRemoveCarForm(pos, items.get(pos));
                }
            });
        }

        private interface OnTextChangeListener {
            void onTextChanged(String text);
        }

        private TextWatcher createWatcher(OnTextChangeListener listener) {
            return new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    listener.onTextChanged(s != null ? s.toString() : "");
                }
                @Override public void afterTextChanged(Editable s) {}
            };
        }
    }
}
