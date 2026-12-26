package com.example.ui.fragment;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.example.R;
import com.example.data.entity.Car;
import com.example.data.repository.Callback;
import com.example.databinding.DialogRecordDetailsBinding;
import com.example.databinding.FragmentRecordsListBinding;
import com.example.model.CarWithOwner;
import com.example.ui.adapter.CarAdapter;
import com.example.util.CarExcelExporter;
import com.example.viewmodel.CarViewModel;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class CarRecordsFragment extends Fragment implements CarAdapter.OnCarActionListener {

    private FragmentRecordsListBinding binding;
    private CarViewModel viewModel;
    private CarAdapter adapter;

    private boolean isExportingSearch = false;

    private final ActivityResultLauncher<Intent> exportFileLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    Uri uri = result.getData().getData();
                    if (uri != null) {
                        performExcelExportToUri(uri);
                    }
                }
            });

    public static CarRecordsFragment newInstance() {
        return new CarRecordsFragment();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentRecordsListBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(CarViewModel.class);

        setupRecyclerView();
        setupSearch();
        setupExcelExport();
        observeCars();
    }

    private void setupExcelExport() {
        binding.btnExportExcel.setVisibility(View.VISIBLE);
        binding.btnExportExcel.setOnClickListener(v -> showExportDialog());
    }

    private void showExportDialog() {
        String currentQuery = binding.etSearch.getText() != null ? binding.etSearch.getText().toString().trim() : "";
        String[] options;
        if (!currentQuery.isEmpty()) {
            options = new String[]{
                    getString(R.string.export_option_all),
                    getString(R.string.export_option_search) + " (" + currentQuery + ")"
            };
        } else {
            options = new String[]{
                    getString(R.string.export_option_all)
            };
        }

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Export Car Records")
                .setItems(options, (dialog, which) -> {
                    boolean exportSearchResults = (!currentQuery.isEmpty() && which == 1);
                    launchCreateDocumentPicker(exportSearchResults);
                })
                .setNegativeButton(R.string.action_cancel, null)
                .show();
    }

    private void launchCreateDocumentPicker(boolean exportSearchResults) {
        this.isExportingSearch = exportSearchResults;
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault());
        String timeStamp = sdf.format(new Date());
        String fileName = "Car_Records_" + timeStamp + ".xlsx";

        Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        intent.putExtra(Intent.EXTRA_TITLE, fileName);
        intent.putExtra(Intent.EXTRA_MIME_TYPES, new String[]{
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                "application/vnd.ms-excel",
                "application/octet-stream"
        });

        try {
            exportFileLauncher.launch(intent);
        } catch (Exception e) {
            Toast.makeText(requireContext(), "Unable to open file picker: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void performExcelExportToUri(Uri uri) {
        String currentQuery = binding.etSearch.getText() != null ? binding.etSearch.getText().toString().trim() : "";

        Callback<List<CarWithOwner>> queryCallback = new Callback<List<CarWithOwner>>() {
            @Override
            public void onResult(List<CarWithOwner> cars) {
                if (!isAdded()) return;
                if (cars == null || cars.isEmpty()) {
                    Toast.makeText(requireContext(), "No car records found to export.", Toast.LENGTH_SHORT).show();
                    return;
                }

                CarExcelExporter.exportCarsToUri(requireContext().getApplicationContext(), uri, cars, new Callback<Integer>() {
                    @Override
                    public void onResult(Integer rowCount) {
                        if (!isAdded()) return;
                        String msg = "Car records exported successfully (" + (rowCount != null ? rowCount : 0) + " rows).";
                        Toast.makeText(requireContext(), msg, Toast.LENGTH_LONG).show();
                    }

                    @Override
                    public void onError(Throwable t) {
                        if (!isAdded()) return;
                        Toast.makeText(requireContext(), "Failed to export Excel file: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
            }

            @Override
            public void onError(Throwable t) {
                if (!isAdded()) return;
                Toast.makeText(requireContext(), "Error fetching records to export: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        };

        if (isExportingSearch && !currentQuery.isEmpty()) {
            viewModel.searchCarsWithOwnerSync(currentQuery, queryCallback);
        } else {
            viewModel.getAllCarsWithOwnerSync(queryCallback);
        }
    }

    private void setupRecyclerView() {
        adapter = new CarAdapter(this);
        binding.rvRecords.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvRecords.setAdapter(adapter);
    }

    private void setupSearch() {
        binding.etSearch.setHint("Search cars by name, year, location, owner...");
        binding.etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String query = s != null ? s.toString() : "";
                binding.btnClearSearch.setVisibility(query.isEmpty() ? View.GONE : View.VISIBLE);
                viewModel.setSearchQuery(query);
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        binding.btnClearSearch.setOnClickListener(v -> {
            binding.etSearch.setText("");
            viewModel.setSearchQuery("");
        });
    }

    private int totalCarCount = 0;

    private void observeCars() {
        binding.progressBar.setVisibility(View.VISIBLE);

        viewModel.getTotalCarCount().observe(getViewLifecycleOwner(), total -> {
            totalCarCount = total != null ? total : 0;
            updateCountSummary(binding.etSearch.getText() != null ? binding.etSearch.getText().toString().trim() : "", adapter.getItemCount());
        });

        viewModel.getCarList().observe(getViewLifecycleOwner(), cars -> {
            binding.progressBar.setVisibility(View.GONE);
            adapter.setItems(cars);

            int filteredCount = cars != null ? cars.size() : 0;
            String currentQuery = binding.etSearch.getText() != null ? binding.etSearch.getText().toString().trim() : "";
            updateCountSummary(currentQuery, filteredCount);

            if (cars == null || cars.isEmpty()) {
                binding.layoutEmptyState.setVisibility(View.VISIBLE);
                if (!currentQuery.isEmpty()) {
                    binding.tvEmptyTitle.setText(R.string.no_matching_records);
                    binding.tvEmptySubtitle.setText("Try searching with different keywords or clear the search query.");
                } else {
                    binding.tvEmptyTitle.setText(R.string.no_records_registered);
                    binding.tvEmptySubtitle.setText("Go to Car Registration to add your first car.");
                }
            } else {
                binding.layoutEmptyState.setVisibility(View.GONE);
            }
        });
    }

    private void updateCountSummary(String query, int filteredCount) {
        if (query.isEmpty()) {
            binding.tvRecordCountSummary.setText(getString(R.string.summary_total_cars, totalCarCount));
        } else {
            binding.tvRecordCountSummary.setText(getString(R.string.summary_showing_cars, filteredCount, totalCarCount));
        }
    }

    @Override
    public void onView(CarWithOwner item) {
        Car car = item.getCar();
        DialogRecordDetailsBinding detailsBinding = DialogRecordDetailsBinding.inflate(getLayoutInflater());
        detailsBinding.imgDetailsIcon.setImageResource(R.drawable.ic_car);
        detailsBinding.tvDetailsTitle.setText(car.getCarName());

        SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault());
        String created = sdf.format(new Date(car.getCreatedAt()));

        String ownerStr = (item.getOwnerName() != null && !item.getOwnerName().trim().isEmpty())
                ? item.getOwnerName() + " (ID: " + car.getOwnerId() + ")"
                : "None";

        String content = "• Car ID: " + car.getCarId() + "\n" +
                "• Model / Name: " + car.getCarName() + "\n" +
                "• Model Year: " + car.getModelYear() + "\n" +
                "• Depot / Location: " + car.getLocation() + "\n" +
                "• Associated Owner: " + ownerStr + "\n" +
                "• Registered: " + created;

        detailsBinding.tvDetailsContent.setText(content);

        androidx.appcompat.app.AlertDialog dialog = new MaterialAlertDialogBuilder(requireContext())
                .setView(detailsBinding.getRoot())
                .create();

        detailsBinding.btnCloseDetails.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    @Override
    public void onEdit(CarWithOwner item) {
        Car car = item.getCar();
        com.example.databinding.DialogEditCarBinding editBinding = com.example.databinding.DialogEditCarBinding.inflate(getLayoutInflater());

        editBinding.etEditVehicleRegNum.setText(car.getVehicleRegistrationNumber());
        editBinding.etEditCarName.setText(car.getCarName());
        editBinding.etEditCarYear.setText(String.valueOf(car.getModelYear()));
        editBinding.etEditCarLocation.setText(car.getLocation());

        androidx.appcompat.app.AlertDialog dialog = new MaterialAlertDialogBuilder(requireContext())
                .setView(editBinding.getRoot())
                .setPositiveButton(R.string.action_update, null)
                .setNegativeButton(R.string.action_cancel, null)
                .create();

        dialog.setOnShowListener(d -> {
            dialog.getButton(androidx.appcompat.app.AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
                editBinding.tilEditVehicleRegNum.setError(null);
                editBinding.tilEditCarName.setError(null);
                editBinding.tilEditCarYear.setError(null);
                editBinding.tilEditCarLocation.setError(null);

                String regNum = com.example.validation.ValidationUtils.trim(editBinding.etEditVehicleRegNum.getText() != null ? editBinding.etEditVehicleRegNum.getText().toString() : "");
                String carName = com.example.validation.ValidationUtils.trim(editBinding.etEditCarName.getText() != null ? editBinding.etEditCarName.getText().toString() : "");
                String yearStr = com.example.validation.ValidationUtils.trim(editBinding.etEditCarYear.getText() != null ? editBinding.etEditCarYear.getText().toString() : "");
                String carLoc = com.example.validation.ValidationUtils.trim(editBinding.etEditCarLocation.getText() != null ? editBinding.etEditCarLocation.getText().toString() : "");

                boolean hasError = false;

                com.example.validation.ValidationResult regRes = com.example.validation.ValidationUtils.validateVehicleRegistrationNumber(regNum);
                if (!regRes.isValid()) {
                    editBinding.tilEditVehicleRegNum.setError(regRes.getErrorMessage());
                    hasError = true;
                }

                com.example.validation.ValidationResult nameRes = com.example.validation.ValidationUtils.validateRequired(carName, "Car Name");
                if (!nameRes.isValid()) {
                    editBinding.tilEditCarName.setError(nameRes.getErrorMessage());
                    hasError = true;
                }

                com.example.validation.ValidationResult yearRes = com.example.validation.ValidationUtils.validateModelYear(yearStr);
                if (!yearRes.isValid()) {
                    editBinding.tilEditCarYear.setError(yearRes.getErrorMessage());
                    hasError = true;
                }

                com.example.validation.ValidationResult locRes = com.example.validation.ValidationUtils.validateRequired(carLoc, "Location");
                if (!locRes.isValid()) {
                    editBinding.tilEditCarLocation.setError(locRes.getErrorMessage());
                    hasError = true;
                }

                if (hasError) return;

                String normRegNum = com.example.validation.ValidationUtils.normalizeRegistrationNumber(regNum);
                int modelYear = Integer.parseInt(yearStr);

                // Check duplicate vehicle registration number excluding this car's carId
                new com.example.data.repository.TravelRepository(requireActivity().getApplication()).checkVehicleRegistrationNumberDuplicate(
                        normRegNum, car.getCarId(), new Callback<Car>() {
                            @Override
                            public void onResult(Car duplicate) {
                                if (!isAdded()) return;
                                if (duplicate != null) {
                                    editBinding.tilEditVehicleRegNum.setError("Registration number " + normRegNum + " is already in use by another car.");
                                } else {
                                    long now = System.currentTimeMillis();
                                    Car updatedCar = new Car(normRegNum, carName, modelYear, carLoc, car.getOwnerId(), car.getCreatedAt(), now);
                                    updatedCar.setCarId(car.getCarId());

                                    viewModel.updateCar(updatedCar, new Callback<Boolean>() {
                                        @Override
                                        public void onResult(Boolean success) {
                                            if (!isAdded()) return;
                                            if (Boolean.TRUE.equals(success)) {
                                                Toast.makeText(requireContext(), R.string.msg_car_updated, Toast.LENGTH_SHORT).show();
                                                dialog.dismiss();
                                            } else {
                                                Toast.makeText(requireContext(), "Failed to update car.", Toast.LENGTH_SHORT).show();
                                            }
                                        }

                                        @Override
                                        public void onError(Throwable t) {
                                            if (!isAdded()) return;
                                            Toast.makeText(requireContext(), "Error updating car: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                                        }
                                    });
                                }
                            }

                            @Override
                            public void onError(Throwable t) {
                                if (!isAdded()) return;
                                Toast.makeText(requireContext(), "Error checking registration: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                            }
                        });
            });
        });

        dialog.show();
    }

    @Override
    public void onDelete(CarWithOwner item) {
        Car car = item.getCar();
        String msg = getString(R.string.delete_car_message, car.getCarName());
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.delete_car_title)
                .setMessage(msg)
                .setPositiveButton(R.string.action_delete, (dialog, which) -> {
                    viewModel.deleteCar(car, new Callback<Boolean>() {
                        @Override
                        public void onResult(Boolean success) {
                            if (!isAdded()) return;
                            if (Boolean.TRUE.equals(success)) {
                                Toast.makeText(requireContext(), R.string.msg_record_deleted, Toast.LENGTH_SHORT).show();
                            } else {
                                Toast.makeText(requireContext(), "Failed to delete car.", Toast.LENGTH_SHORT).show();
                            }
                        }

                        @Override
                        public void onError(Throwable t) {
                            if (!isAdded()) return;
                            Toast.makeText(requireContext(), "Error deleting car: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    });
                })
                .setNegativeButton(R.string.action_cancel, null)
                .show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
