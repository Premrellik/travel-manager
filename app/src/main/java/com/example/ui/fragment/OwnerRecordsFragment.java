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
import android.widget.ArrayAdapter;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.example.R;
import com.example.data.entity.Car;
import com.example.data.entity.Owner;
import com.example.data.repository.Callback;
import com.example.databinding.DialogEditOwnerBinding;
import com.example.databinding.DialogReassignOwnerBinding;
import com.example.databinding.DialogRecordDetailsBinding;
import com.example.databinding.FragmentRecordsListBinding;
import com.example.model.OwnerWithCarCount;
import com.example.ui.adapter.OwnerAdapter;
import com.example.util.OwnerExcelExporter;
import com.example.validation.ValidationResult;
import com.example.validation.ValidationUtils;
import com.example.viewmodel.OwnerViewModel;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class OwnerRecordsFragment extends Fragment implements OwnerAdapter.OnOwnerActionListener {

    private FragmentRecordsListBinding binding;
    private OwnerViewModel viewModel;
    private OwnerAdapter adapter;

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

    public static OwnerRecordsFragment newInstance() {
        return new OwnerRecordsFragment();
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
        viewModel = new ViewModelProvider(this).get(OwnerViewModel.class);

        setupRecyclerView();
        setupSearch();
        setupExcelExport();
        observeOwners();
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
                .setTitle("Export Owner Records")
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
        String fileName = "Owner_Records_" + timeStamp + ".xlsx";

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

        Callback<List<OwnerWithCarCount>> queryCallback = new Callback<List<OwnerWithCarCount>>() {
            @Override
            public void onResult(List<OwnerWithCarCount> owners) {
                if (!isAdded()) return;
                if (owners == null || owners.isEmpty()) {
                    Toast.makeText(requireContext(), "No owner records found to export.", Toast.LENGTH_SHORT).show();
                    return;
                }

                OwnerExcelExporter.exportOwnersToUri(requireContext().getApplicationContext(), uri, owners, new Callback<Integer>() {
                    @Override
                    public void onResult(Integer rowCount) {
                        if (!isAdded()) return;
                        String msg = "Owner records exported successfully (" + (rowCount != null ? rowCount : 0) + " rows).";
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
            viewModel.searchOwnersWithCarCountSync(currentQuery, queryCallback);
        } else {
            viewModel.getAllOwnersWithCarCountSync(queryCallback);
        }
    }

    private void setupRecyclerView() {
        adapter = new OwnerAdapter(this);
        binding.rvRecords.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvRecords.setAdapter(adapter);
    }

    private void setupSearch() {
        binding.etSearch.setHint("Search owners by name, phone, age, location...");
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

    private int totalOwnerCount = 0;

    private void observeOwners() {
        binding.progressBar.setVisibility(View.VISIBLE);

        viewModel.getTotalOwnerCount().observe(getViewLifecycleOwner(), total -> {
            totalOwnerCount = total != null ? total : 0;
            updateCountSummary(binding.etSearch.getText() != null ? binding.etSearch.getText().toString().trim() : "", adapter.getItemCount());
        });

        viewModel.getOwnerList().observe(getViewLifecycleOwner(), owners -> {
            binding.progressBar.setVisibility(View.GONE);
            adapter.setItems(owners);

            int filteredCount = owners != null ? owners.size() : 0;
            String currentQuery = binding.etSearch.getText() != null ? binding.etSearch.getText().toString().trim() : "";
            updateCountSummary(currentQuery, filteredCount);

            if (owners == null || owners.isEmpty()) {
                binding.layoutEmptyState.setVisibility(View.VISIBLE);
                if (!currentQuery.isEmpty()) {
                    binding.tvEmptyTitle.setText(R.string.no_matching_records);
                    binding.tvEmptySubtitle.setText("Try searching with different keywords or clear the search query.");
                } else {
                    binding.tvEmptyTitle.setText(R.string.no_records_registered);
                    binding.tvEmptySubtitle.setText("Register car owner details in the Car Registration screen.");
                }
            } else {
                binding.layoutEmptyState.setVisibility(View.GONE);
            }
        });
    }

    private void updateCountSummary(String query, int filteredCount) {
        if (query.isEmpty()) {
            binding.tvRecordCountSummary.setText(getString(R.string.summary_total_owners, totalOwnerCount));
        } else {
            binding.tvRecordCountSummary.setText(getString(R.string.summary_showing_owners, filteredCount, totalOwnerCount));
        }
    }

    @Override
    public void onView(OwnerWithCarCount item) {
        Owner owner = item.getOwner();
        DialogRecordDetailsBinding detailsBinding = DialogRecordDetailsBinding.inflate(getLayoutInflater());
        detailsBinding.imgDetailsIcon.setImageResource(R.drawable.ic_owner);
        detailsBinding.tvDetailsTitle.setText(owner.getOwnerName());

        SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault());
        String created = sdf.format(new Date(owner.getCreatedAt()));

        String ageStr = owner.getAge() != null ? owner.getAge() + " years" : "Not specified";
        String carsCountStr = item.getCarCount() == 1 ? "1 Car" : item.getCarCount() + " Cars";

        String content = "• Owner ID: " + owner.getOwnerId() + "\n" +
                "• Full Name: " + owner.getOwnerName() + "\n" +
                "• Phone Number: " + owner.getPhoneNumber() + "\n" +
                "• Age: " + ageStr + "\n" +
                "• Location: " + owner.getLocation() + "\n" +
                "• Associated Cars: " + carsCountStr + "\n" +
                "• Registered: " + created;

        detailsBinding.tvDetailsContent.setText(content);

        AlertDialog dialog = new MaterialAlertDialogBuilder(requireContext())
                .setView(detailsBinding.getRoot())
                .create();

        detailsBinding.btnCloseDetails.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    @Override
    public void onEdit(OwnerWithCarCount item) {
        Owner owner = item.getOwner();
        OwnerCarsRegistrationFragment editFragment = OwnerCarsRegistrationFragment.newInstanceForEdit(owner.getOwnerId());
        getParentFragmentManager().beginTransaction()
                .replace(R.id.fragment_container, editFragment)
                .addToBackStack(null)
                .commit();
    }

    @Override
    public void onDelete(OwnerWithCarCount item) {
        Owner owner = item.getOwner();
        int carCount = item.getCarCount();

        if (carCount == 0) {
            // No cars associated: simple safe deletion
            String msg = getString(R.string.delete_owner_no_cars_message, owner.getOwnerName());
            new MaterialAlertDialogBuilder(requireContext())
                    .setTitle(R.string.delete_owner_title)
                    .setMessage(msg)
                    .setPositiveButton(R.string.action_delete, (dialog, which) -> {
                        viewModel.deleteOwnerDirect(owner.getOwnerId(), new Callback<Boolean>() {
                            @Override
                            public void onResult(Boolean success) {
                                if (!isAdded()) return;
                                if (Boolean.TRUE.equals(success)) {
                                    Toast.makeText(requireContext(), R.string.msg_record_deleted, Toast.LENGTH_SHORT).show();
                                } else {
                                    Toast.makeText(requireContext(), "Failed to delete owner.", Toast.LENGTH_SHORT).show();
                                }
                            }
                        });
                    })
                    .setNegativeButton(R.string.action_cancel, null)
                    .show();
        } else {
            // Has associated cars: show safe options dialog
            String msg = getString(R.string.delete_owner_with_cars_message, owner.getOwnerName(), carCount);
            new MaterialAlertDialogBuilder(requireContext())
                    .setTitle(R.string.delete_owner_with_cars_title)
                    .setMessage(msg)
                    .setPositiveButton(R.string.btn_unlink_and_delete, (dialog, which) -> {
                        // Unlink cars (set ownerId = null) and delete owner
                        viewModel.unlinkCarsAndDeleteOwner(owner.getOwnerId(), new Callback<Boolean>() {
                            @Override
                            public void onResult(Boolean success) {
                                if (!isAdded()) return;
                                if (Boolean.TRUE.equals(success)) {
                                    Toast.makeText(requireContext(), R.string.msg_record_deleted, Toast.LENGTH_SHORT).show();
                                } else {
                                    Toast.makeText(requireContext(), "Failed to delete owner.", Toast.LENGTH_SHORT).show();
                                }
                            }
                        });
                    })
                    .setNeutralButton(R.string.btn_reassign_cars, (dialog, which) -> {
                        // Show reassign dialog
                        showReassignDialog(owner);
                    })
                    .setNegativeButton(R.string.action_cancel, null)
                    .show();
        }
    }

    private void showReassignDialog(Owner currentOwner) {
        viewModel.loadOtherOwners(new Callback<List<Owner>>() {
            @Override
            public void onResult(List<Owner> allOwners) {
                if (!isAdded()) return;

                List<Owner> candidates = new ArrayList<>();
                List<String> names = new ArrayList<>();
                for (Owner o : allOwners) {
                    if (o.getOwnerId() != currentOwner.getOwnerId()) {
                        candidates.add(o);
                        names.add(o.getOwnerName() + " (" + o.getPhoneNumber() + ")");
                    }
                }

                if (candidates.isEmpty()) {
                    Toast.makeText(requireContext(), "No other owner registered to reassign cars to. Please unlink or create another owner first.", Toast.LENGTH_LONG).show();
                    return;
                }

                DialogReassignOwnerBinding reassignBinding = DialogReassignOwnerBinding.inflate(getLayoutInflater());
                ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(),
                        android.R.layout.simple_dropdown_item_1line, names);
                reassignBinding.actvTargetOwner.setAdapter(adapter);

                final Owner[] selectedTarget = new Owner[1];
                reassignBinding.actvTargetOwner.setOnItemClickListener((parent, view, position, id) -> {
                    if (position >= 0 && position < candidates.size()) {
                        selectedTarget[0] = candidates.get(position);
                        reassignBinding.tilTargetOwner.setError(null);
                    }
                });

                AlertDialog dialog = new MaterialAlertDialogBuilder(requireContext())
                        .setView(reassignBinding.getRoot())
                        .setPositiveButton("Reassign & Delete", null)
                        .setNegativeButton(R.string.action_cancel, null)
                        .create();

                dialog.setOnShowListener(d -> {
                    dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
                        if (selectedTarget[0] == null) {
                            reassignBinding.tilTargetOwner.setError("Please select a target owner.");
                            return;
                        }

                        viewModel.reassignCarsAndDeleteOwner(currentOwner.getOwnerId(), selectedTarget[0].getOwnerId(), new Callback<Boolean>() {
                            @Override
                            public void onResult(Boolean success) {
                                if (!isAdded()) return;
                                if (Boolean.TRUE.equals(success)) {
                                    Toast.makeText(requireContext(), R.string.msg_record_deleted, Toast.LENGTH_SHORT).show();
                                    dialog.dismiss();
                                } else {
                                    Toast.makeText(requireContext(), "Failed to reassign and delete owner.", Toast.LENGTH_SHORT).show();
                                }
                            }
                        });
                    });
                });

                dialog.show();
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
