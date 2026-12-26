package com.example.ui.fragment;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import com.example.R;
import com.example.data.entity.Driver;
import com.example.data.repository.Callback;
import com.example.databinding.FragmentDriverRegistrationBinding;
import com.example.util.WhatsAppHelper;
import com.example.validation.ValidationResult;
import com.example.validation.ValidationUtils;
import com.example.viewmodel.DriverViewModel;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

public class DriverRegistrationFragment extends Fragment {

    private static final String ARG_EDIT_MODE = "arg_edit_mode";
    private static final String ARG_DRIVER_ID = "arg_driver_id";
    private static final String ARG_NAME = "arg_name";
    private static final String ARG_AGE = "arg_age";
    private static final String ARG_EXP = "arg_exp";
    private static final String ARG_LOC = "arg_loc";
    private static final String ARG_PHONE = "arg_phone";

    private FragmentDriverRegistrationBinding binding;
    private DriverViewModel viewModel;

    private boolean isEditMode = false;
    private long editingDriverId = -1;
    private boolean isSaving = false;
    private boolean isFormDirty = false;

    public static DriverRegistrationFragment newInstance() {
        return new DriverRegistrationFragment();
    }

    public static DriverRegistrationFragment newInstanceForEdit(Driver driver) {
        DriverRegistrationFragment fragment = new DriverRegistrationFragment();
        Bundle args = new Bundle();
        args.putBoolean(ARG_EDIT_MODE, true);
        args.putLong(ARG_DRIVER_ID, driver.getDriverId());
        args.putString(ARG_NAME, driver.getName());
        args.putInt(ARG_AGE, driver.getAge());
        args.putInt(ARG_EXP, driver.getExperience());
        args.putString(ARG_LOC, driver.getLocation());
        args.putString(ARG_PHONE, driver.getPhoneNumber());
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentDriverRegistrationBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(DriverViewModel.class);

        Bundle args = getArguments();
        if (args != null && args.getBoolean(ARG_EDIT_MODE, false)) {
            isEditMode = true;
            editingDriverId = args.getLong(ARG_DRIVER_ID);
            setupEditMode(args);
        }

        setupTextWatchers();
        setupButtons();
        setupBackPressHandler();
    }

    private void setupEditMode(Bundle args) {
        binding.tvFormTitle.setText(R.string.driver_edit_title);
        binding.btnSaveDriver.setText(R.string.action_update);
        binding.btnCancelDriver.setVisibility(View.VISIBLE);

        binding.etDriverName.setText(args.getString(ARG_NAME, ""));
        binding.etDriverAge.setText(String.valueOf(args.getInt(ARG_AGE, 0)));
        binding.etDriverExperience.setText(String.valueOf(args.getInt(ARG_EXP, 0)));
        binding.etDriverLocation.setText(args.getString(ARG_LOC, ""));
        binding.etDriverPhone.setText(args.getString(ARG_PHONE, ""));

        isFormDirty = false;
    }

    private void setupTextWatchers() {
        TextWatcher dirtyWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                isFormDirty = true;
            }

            @Override
            public void afterTextChanged(Editable s) {}
        };

        binding.etDriverName.addTextChangedListener(dirtyWatcher);
        binding.etDriverAge.addTextChangedListener(dirtyWatcher);
        binding.etDriverExperience.addTextChangedListener(dirtyWatcher);
        binding.etDriverLocation.addTextChangedListener(dirtyWatcher);
        binding.etDriverPhone.addTextChangedListener(dirtyWatcher);
    }

    private void setupButtons() {
        binding.btnSaveDriver.setOnClickListener(v -> attemptSave());

        binding.btnCancelDriver.setOnClickListener(v -> handleCancel());
    }

    private void setupBackPressHandler() {
        requireActivity().getOnBackPressedDispatcher().addCallback(getViewLifecycleOwner(), new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (isFormDirty) {
                    showDiscardDialog();
                } else {
                    setEnabled(false);
                    requireActivity().getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });
    }

    private void handleCancel() {
        if (isFormDirty) {
            showDiscardDialog();
        } else {
            getParentFragmentManager().popBackStack();
        }
    }

    private void showDiscardDialog() {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.unsaved_changes_title)
                .setMessage(R.string.unsaved_changes_message)
                .setPositiveButton(R.string.action_discard, (dialog, which) -> {
                    isFormDirty = false;
                    if (isEditMode) {
                        getParentFragmentManager().popBackStack();
                    } else {
                        clearForm();
                    }
                })
                .setNegativeButton(R.string.action_keep_editing, null)
                .show();
    }

    private void attemptSave() {
        if (isSaving) return;

        // Clear errors
        binding.tilDriverName.setError(null);
        binding.tilDriverAge.setError(null);
        binding.tilDriverExperience.setError(null);
        binding.tilDriverLocation.setError(null);
        binding.tilDriverPhone.setError(null);

        String name = ValidationUtils.trim(binding.etDriverName.getText() != null ? binding.etDriverName.getText().toString() : "");
        String ageStr = ValidationUtils.trim(binding.etDriverAge.getText() != null ? binding.etDriverAge.getText().toString() : "");
        String expStr = ValidationUtils.trim(binding.etDriverExperience.getText() != null ? binding.etDriverExperience.getText().toString() : "");
        String loc = ValidationUtils.trim(binding.etDriverLocation.getText() != null ? binding.etDriverLocation.getText().toString() : "");
        String phone = ValidationUtils.trim(binding.etDriverPhone.getText() != null ? binding.etDriverPhone.getText().toString() : "");

        boolean hasError = false;

        ValidationResult nameRes = ValidationUtils.validateRequired(name, "Driver Name");
        if (!nameRes.isValid()) {
            binding.tilDriverName.setError(nameRes.getErrorMessage());
            hasError = true;
        }

        ValidationResult ageRes = ValidationUtils.validateDriverAge(ageStr);
        if (!ageRes.isValid()) {
            binding.tilDriverAge.setError(ageRes.getErrorMessage());
            hasError = true;
        }

        ValidationResult expRes = ValidationUtils.validateExperience(expStr, ageStr);
        if (!expRes.isValid()) {
            binding.tilDriverExperience.setError(expRes.getErrorMessage());
            hasError = true;
        }

        ValidationResult locRes = ValidationUtils.validateRequired(loc, "Location");
        if (!locRes.isValid()) {
            binding.tilDriverLocation.setError(locRes.getErrorMessage());
            hasError = true;
        }

        ValidationResult phoneRes = ValidationUtils.validatePhone(phone);
        if (!phoneRes.isValid()) {
            binding.tilDriverPhone.setError(phoneRes.getErrorMessage());
            hasError = true;
        }

        if (hasError) {
            Toast.makeText(requireContext(), R.string.error_fill_required_fields, Toast.LENGTH_SHORT).show();
            return;
        }

        int age = Integer.parseInt(ageStr);
        int exp = Integer.parseInt(expStr);

        // Check duplicate phone warning
        isSaving = true;
        binding.btnSaveDriver.setEnabled(false);

        viewModel.checkDuplicatePhone(phone, new Callback<Driver>() {
            @Override
            public void onResult(Driver duplicate) {
                if (!isAdded()) return;

                if (duplicate != null && (!isEditMode || duplicate.getDriverId() != editingDriverId)) {
                    // Show warning dialog
                    String msg = getString(R.string.duplicate_driver_phone_warning, phone, duplicate.getName());
                    new MaterialAlertDialogBuilder(requireContext())
                            .setTitle(R.string.duplicate_warning_title)
                            .setMessage(msg)
                            .setPositiveButton(R.string.action_proceed_anyway, (dialog, which) -> {
                                showDriverConfirmationDialog(name, age, exp, loc, phone);
                            })
                            .setNegativeButton(R.string.action_cancel, (dialog, which) -> {
                                isSaving = false;
                                binding.btnSaveDriver.setEnabled(true);
                            })
                            .setCancelable(false)
                            .show();
                } else {
                    showDriverConfirmationDialog(name, age, exp, loc, phone);
                }
            }

            @Override
            public void onError(Throwable t) {
                if (!isAdded()) return;
                showDriverConfirmationDialog(name, age, exp, loc, phone);
            }
        });
    }

    private void showDriverConfirmationDialog(String name, int age, int exp, String loc, String phone) {
        String summary = "• Name: " + name + "\n" +
                "• Age: " + age + " years\n" +
                "• Experience: " + exp + " years\n" +
                "• Phone Number: " + phone + "\n" +
                "• Location: " + loc;

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.confirm_driver_title)
                .setMessage(getString(R.string.confirm_driver_subtitle) + "\n\n" + summary)
                .setPositiveButton("Confirm & Save", (dialog, which) -> {
                    executeSave(name, age, exp, loc, phone);
                })
                .setNegativeButton("Edit / Review", (dialog, which) -> {
                    isSaving = false;
                    binding.btnSaveDriver.setEnabled(true);
                })
                .setCancelable(false)
                .show();
    }

    private void executeSave(String name, int age, int exp, String loc, String phone) {
        long now = System.currentTimeMillis();
        if (isEditMode) {
            Driver driver = new Driver(name, age, exp, loc, phone, now, now);
            driver.setDriverId(editingDriverId);
            viewModel.updateDriver(driver, new Callback<Boolean>() {
                @Override
                public void onResult(Boolean success) {
                    if (!isAdded()) return;
                    isSaving = false;
                    binding.btnSaveDriver.setEnabled(true);
                    if (Boolean.TRUE.equals(success)) {
                        isFormDirty = false;
                        Toast.makeText(requireContext(), R.string.msg_driver_updated, Toast.LENGTH_SHORT).show();
                        getParentFragmentManager().popBackStack();
                    } else {
                        Toast.makeText(requireContext(), "Failed to update driver record.", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onError(Throwable t) {
                    if (!isAdded()) return;
                    isSaving = false;
                    binding.btnSaveDriver.setEnabled(true);
                    Toast.makeText(requireContext(), "Error updating driver: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        } else {
            Driver driver = new Driver(name, age, exp, loc, phone, now, now);
            viewModel.saveDriver(driver, new Callback<Long>() {
                @Override
                public void onResult(Long newId) {
                    if (!isAdded()) return;
                    isSaving = false;
                    binding.btnSaveDriver.setEnabled(true);
                    if (newId != null && newId > 0) {
                        isFormDirty = false;
                        Toast.makeText(requireContext(), R.string.msg_driver_saved, Toast.LENGTH_SHORT).show();
                        String whatsappMsg = "Hello " + name + ",\n\nYour driver registration with Travel Manager is complete!\n" +
                                "• Driver ID: " + newId + "\n" +
                                "• Location: " + loc + "\n" +
                                "• Driving Experience: " + exp + " years\n\n" +
                                "Thank you for Registering with Aarush Tours and Travels!";
                        clearForm();
                        WhatsAppHelper.promptAndSendWhatsApp(requireContext(), name, phone, whatsappMsg);
                    } else {
                        Toast.makeText(requireContext(), "Failed to save driver record.", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onError(Throwable t) {
                    if (!isAdded()) return;
                    isSaving = false;
                    binding.btnSaveDriver.setEnabled(true);
                    Toast.makeText(requireContext(), "Error saving driver: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    private void clearForm() {
        binding.etDriverName.setText("");
        binding.etDriverAge.setText("");
        binding.etDriverExperience.setText("");
        binding.etDriverLocation.setText("");
        binding.etDriverPhone.setText("");

        binding.tilDriverName.setError(null);
        binding.tilDriverAge.setError(null);
        binding.tilDriverExperience.setError(null);
        binding.tilDriverLocation.setError(null);
        binding.tilDriverPhone.setError(null);

        binding.etDriverName.requestFocus();
        isFormDirty = false;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
