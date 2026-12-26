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
import com.example.data.entity.Driver;
import com.example.data.repository.Callback;
import com.example.databinding.DialogRecordDetailsBinding;
import com.example.databinding.FragmentRecordsListBinding;
import com.example.ui.adapter.DriverAdapter;
import com.example.util.DriverExcelExporter;
import com.example.viewmodel.DriverViewModel;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class DriverRecordsFragment extends Fragment implements DriverAdapter.OnDriverActionListener {

    private FragmentRecordsListBinding binding;
    private DriverViewModel viewModel;
    private DriverAdapter adapter;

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

    public static DriverRecordsFragment newInstance() {
        return new DriverRecordsFragment();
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
        viewModel = new ViewModelProvider(this).get(DriverViewModel.class);

        setupRecyclerView();
        setupSearch();
        setupExcelExport();
        observeDrivers();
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
                .setTitle(R.string.export_dialog_title)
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
        String fileName = "Driver_Records_" + timeStamp + ".xlsx";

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

        Callback<List<Driver>> queryCallback = new Callback<List<Driver>>() {
            @Override
            public void onResult(List<Driver> drivers) {
                if (!isAdded()) return;
                if (drivers == null || drivers.isEmpty()) {
                    Toast.makeText(requireContext(), R.string.msg_export_empty, Toast.LENGTH_SHORT).show();
                    return;
                }

                DriverExcelExporter.exportDriversToUri(requireContext().getApplicationContext(), uri, drivers, new Callback<Integer>() {
                    @Override
                    public void onResult(Integer rowCount) {
                        if (!isAdded()) return;
                        String msg = getString(R.string.msg_export_success, rowCount != null ? rowCount : 0);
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
            viewModel.searchDriversSync(currentQuery, queryCallback);
        } else {
            viewModel.getAllDriversSync(queryCallback);
        }
    }

    private void setupRecyclerView() {
        adapter = new DriverAdapter(this);
        binding.rvRecords.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvRecords.setAdapter(adapter);
    }

    private void setupSearch() {
        binding.etSearch.setHint("Search drivers by name, phone, age, exp, location...");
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

    private int totalDriverCount = 0;

    private void observeDrivers() {
        binding.progressBar.setVisibility(View.VISIBLE);

        viewModel.getTotalDriverCount().observe(getViewLifecycleOwner(), total -> {
            totalDriverCount = total != null ? total : 0;
            updateCountSummary(binding.etSearch.getText() != null ? binding.etSearch.getText().toString().trim() : "", adapter.getItemCount());
        });

        viewModel.getDriverList().observe(getViewLifecycleOwner(), drivers -> {
            binding.progressBar.setVisibility(View.GONE);
            adapter.setItems(drivers);

            int filteredCount = drivers != null ? drivers.size() : 0;
            String currentQuery = binding.etSearch.getText() != null ? binding.etSearch.getText().toString().trim() : "";
            updateCountSummary(currentQuery, filteredCount);

            if (drivers == null || drivers.isEmpty()) {
                binding.layoutEmptyState.setVisibility(View.VISIBLE);
                if (!currentQuery.isEmpty()) {
                    binding.tvEmptyTitle.setText(R.string.no_matching_records);
                    binding.tvEmptySubtitle.setText("Try searching with different keywords or clear the search query.");
                } else {
                    binding.tvEmptyTitle.setText(R.string.no_records_registered);
                    binding.tvEmptySubtitle.setText("Go to Driver Registration to add your first driver.");
                }
            } else {
                binding.layoutEmptyState.setVisibility(View.GONE);
            }
        });
    }

    private void updateCountSummary(String query, int filteredCount) {
        if (query.isEmpty()) {
            binding.tvRecordCountSummary.setText(getString(R.string.summary_total_drivers, totalDriverCount));
        } else {
            binding.tvRecordCountSummary.setText(getString(R.string.summary_showing_drivers, filteredCount, totalDriverCount));
        }
    }

    @Override
    public void onView(Driver driver) {
        DialogRecordDetailsBinding detailsBinding = DialogRecordDetailsBinding.inflate(getLayoutInflater());
        detailsBinding.imgDetailsIcon.setImageResource(R.drawable.ic_driver);
        detailsBinding.tvDetailsTitle.setText(driver.getName());

        SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault());
        String created = sdf.format(new Date(driver.getCreatedAt()));

        String content = "• Driver ID: " + driver.getDriverId() + "\n" +
                "• Age: " + driver.getAge() + " years\n" +
                "• Driving Experience: " + driver.getExperience() + " years\n" +
                "• Operating Location: " + driver.getLocation() + "\n" +
                "• Phone Number: " + driver.getPhoneNumber() + "\n" +
                "• Registered: " + created;

        detailsBinding.tvDetailsContent.setText(content);

        androidx.appcompat.app.AlertDialog dialog = new MaterialAlertDialogBuilder(requireContext())
                .setView(detailsBinding.getRoot())
                .create();

        detailsBinding.btnCloseDetails.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    @Override
    public void onEdit(Driver driver) {
        DriverRegistrationFragment editFragment = DriverRegistrationFragment.newInstanceForEdit(driver);
        getParentFragmentManager().beginTransaction()
                .replace(R.id.fragment_container, editFragment)
                .addToBackStack(null)
                .commit();
    }

    @Override
    public void onDelete(Driver driver) {
        String msg = getString(R.string.delete_driver_message, driver.getName());
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.delete_driver_title)
                .setMessage(msg)
                .setPositiveButton(R.string.action_delete, (dialog, which) -> {
                    viewModel.deleteDriver(driver, new Callback<Boolean>() {
                        @Override
                        public void onResult(Boolean success) {
                            if (!isAdded()) return;
                            if (Boolean.TRUE.equals(success)) {
                                Toast.makeText(requireContext(), R.string.msg_record_deleted, Toast.LENGTH_SHORT).show();
                            } else {
                                Toast.makeText(requireContext(), "Failed to delete driver.", Toast.LENGTH_SHORT).show();
                            }
                        }

                        @Override
                        public void onError(Throwable t) {
                            if (!isAdded()) return;
                            Toast.makeText(requireContext(), "Error deleting driver: " + t.getMessage(), Toast.LENGTH_SHORT).show();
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
