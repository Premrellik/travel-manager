package com.example.ui.fragment;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Toast;
import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import com.example.R;
import com.example.data.entity.Car;
import com.example.data.entity.Owner;
import com.example.data.repository.Callback;
import com.example.databinding.FragmentCarRegistrationBinding;
import com.example.model.CarWithOwner;
import com.example.util.WhatsAppHelper;
import com.example.validation.ValidationResult;
import com.example.validation.ValidationUtils;
import com.example.viewmodel.CarViewModel;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import java.util.ArrayList;
import java.util.List;

public class CarRegistrationFragment extends Fragment {

    private static final String ARG_EDIT_MODE = "arg_edit_mode";
    private static final String ARG_CAR_ID = "arg_car_id";
    private static final String ARG_CAR_NAME = "arg_car_name";
    private static final String ARG_CAR_YEAR = "arg_car_year";
    private static final String ARG_CAR_LOC = "arg_car_loc";
    private static final String ARG_OWNER_ID = "arg_owner_id";
    private static final String ARG_OWNER_NAME = "arg_owner_name";

    private FragmentCarRegistrationBinding binding;
    private CarViewModel viewModel;

    private boolean isEditMode = false;
    private long editingCarId = -1;
    private Long initialOwnerId = null;

    private final List<Owner> existingOwners = new ArrayList<>();
    private Owner selectedExistingOwner = null;

    private boolean isSaving = false;
    private boolean isFormDirty = false;

    public static CarRegistrationFragment newInstance() {
        return new CarRegistrationFragment();
    }

    public static CarRegistrationFragment newInstanceForEdit(CarWithOwner item) {
        CarRegistrationFragment fragment = new CarRegistrationFragment();
        Bundle args = new Bundle();
        args.putBoolean(ARG_EDIT_MODE, true);
        args.putLong(ARG_CAR_ID, item.getCar().getCarId());
        args.putString(ARG_CAR_NAME, item.getCar().getCarName());
        args.putInt(ARG_CAR_YEAR, item.getCar().getModelYear());
        args.putString(ARG_CAR_LOC, item.getCar().getLocation());
        if (item.getCar().getOwnerId() != null) {
            args.putLong(ARG_OWNER_ID, item.getCar().getOwnerId());
        }
        if (item.getOwnerName() != null) {
            args.putString(ARG_OWNER_NAME, item.getOwnerName());
        }
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentCarRegistrationBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(CarViewModel.class);

        setupOwnerSubform(false);
        loadOwnersList();

        Bundle args = getArguments();
        if (args != null && args.getBoolean(ARG_EDIT_MODE, false)) {
            isEditMode = true;
            editingCarId = args.getLong(ARG_CAR_ID);
            if (args.containsKey(ARG_OWNER_ID)) {
                initialOwnerId = args.getLong(ARG_OWNER_ID);
            }
            setupEditMode(args);
        }

        setupListeners();
        setupBackPressHandler();
    }

    private void setupEditMode(Bundle args) {
        binding.tvCarFormTitle.setText(R.string.car_edit_title);
        binding.btnSaveCar.setText(R.string.action_update);
        binding.btnCancelCar.setVisibility(View.VISIBLE);

        binding.etCarName.setText(args.getString(ARG_CAR_NAME, ""));
        binding.etCarYear.setText(String.valueOf(args.getInt(ARG_CAR_YEAR, 0)));
        binding.etCarLocation.setText(args.getString(ARG_CAR_LOC, ""));

        if (initialOwnerId != null) {
            binding.cbRegisterOwner.setChecked(true);
            setupOwnerSubform(true);
            binding.rbExistingOwner.setChecked(true);
            binding.layoutExistingOwner.setVisibility(View.VISIBLE);
            binding.layoutNewOwnerFields.setVisibility(View.GONE);
        }

        isFormDirty = false;
    }

    private void setupListeners() {
        binding.cbRegisterOwner.setOnCheckedChangeListener((buttonView, isChecked) -> {
            isFormDirty = true;
            setupOwnerSubform(isChecked);
        });

        binding.rgOwnerOption.setOnCheckedChangeListener((group, checkedId) -> {
            isFormDirty = true;
            if (checkedId == R.id.rb_new_owner) {
                binding.layoutNewOwnerFields.setVisibility(View.VISIBLE);
                binding.layoutExistingOwner.setVisibility(View.GONE);
            } else {
                binding.layoutNewOwnerFields.setVisibility(View.GONE);
                binding.layoutExistingOwner.setVisibility(View.VISIBLE);
            }
        });

        binding.btnSaveCar.setOnClickListener(v -> attemptSaveCar());
        binding.btnCancelCar.setOnClickListener(v -> handleCancel());

        TextWatcher watcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                isFormDirty = true;
            }
            @Override
            public void afterTextChanged(Editable s) {}
        };

        binding.etCarName.addTextChangedListener(watcher);
        binding.etCarYear.addTextChangedListener(watcher);
        binding.etCarLocation.addTextChangedListener(watcher);
        binding.etOwnerName.addTextChangedListener(watcher);
        binding.etOwnerPhone.addTextChangedListener(watcher);
        binding.etOwnerAge.addTextChangedListener(watcher);
        binding.etOwnerLocation.addTextChangedListener(watcher);
    }

    private void setupOwnerSubform(boolean enabled) {
        binding.cardOwnerSubform.setAlpha(enabled ? 1.0f : 0.45f);

        binding.rgOwnerOption.setEnabled(enabled);
        binding.rbNewOwner.setEnabled(enabled);
        binding.rbExistingOwner.setEnabled(enabled);

        binding.tilOwnerName.setEnabled(enabled);
        binding.etOwnerName.setEnabled(enabled);

        binding.tilOwnerPhone.setEnabled(enabled);
        binding.etOwnerPhone.setEnabled(enabled);

        binding.tilOwnerAge.setEnabled(enabled);
        binding.etOwnerAge.setEnabled(enabled);

        binding.tilOwnerLocation.setEnabled(enabled);
        binding.etOwnerLocation.setEnabled(enabled);

        binding.tilSelectOwner.setEnabled(enabled);
        binding.actvSelectOwner.setEnabled(enabled);

        if (!enabled) {
            // Clear any error states on disabled owner fields
            binding.tilOwnerName.setError(null);
            binding.tilOwnerPhone.setError(null);
            binding.tilOwnerAge.setError(null);
            binding.tilOwnerLocation.setError(null);
            binding.tilSelectOwner.setError(null);
        }
    }

    private void loadOwnersList() {
        viewModel.loadExistingOwners(new Callback<List<Owner>>() {
            @Override
            public void onResult(List<Owner> owners) {
                if (!isAdded()) return;
                existingOwners.clear();
                if (owners != null) {
                    existingOwners.addAll(owners);
                }

                List<String> displayNames = new ArrayList<>();
                int initialSelectPos = -1;
                for (int i = 0; i < existingOwners.size(); i++) {
                    Owner o = existingOwners.get(i);
                    displayNames.add(o.getOwnerName() + " (" + o.getPhoneNumber() + " - " + o.getLocation() + ")");
                    if (initialOwnerId != null && o.getOwnerId() == initialOwnerId) {
                        initialSelectPos = i;
                    }
                }

                ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(),
                        android.R.layout.simple_dropdown_item_1line, displayNames);
                binding.actvSelectOwner.setAdapter(adapter);

                if (initialSelectPos >= 0) {
                    selectedExistingOwner = existingOwners.get(initialSelectPos);
                    binding.actvSelectOwner.setText(displayNames.get(initialSelectPos), false);
                }

                binding.actvSelectOwner.setOnItemClickListener((parent, view, position, id) -> {
                    isFormDirty = true;
                    if (position >= 0 && position < existingOwners.size()) {
                        selectedExistingOwner = existingOwners.get(position);
                        binding.tilSelectOwner.setError(null);
                    }
                });
            }
        });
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
                        clearCarForm();
                    }
                })
                .setNegativeButton(R.string.action_keep_editing, null)
                .show();
    }

    private void attemptSaveCar() {
        if (isSaving) return;

        binding.tilCarName.setError(null);
        binding.tilCarYear.setError(null);
        binding.tilCarLocation.setError(null);
        binding.tilOwnerName.setError(null);
        binding.tilOwnerPhone.setError(null);
        binding.tilOwnerAge.setError(null);
        binding.tilOwnerLocation.setError(null);
        binding.tilSelectOwner.setError(null);

        String carName = ValidationUtils.trim(binding.etCarName.getText() != null ? binding.etCarName.getText().toString() : "");
        String yearStr = ValidationUtils.trim(binding.etCarYear.getText() != null ? binding.etCarYear.getText().toString() : "");
        String carLoc = ValidationUtils.trim(binding.etCarLocation.getText() != null ? binding.etCarLocation.getText().toString() : "");

        boolean hasError = false;

        ValidationResult nameRes = ValidationUtils.validateRequired(carName, "Car Name");
        if (!nameRes.isValid()) {
            binding.tilCarName.setError(nameRes.getErrorMessage());
            hasError = true;
        }

        ValidationResult yearRes = ValidationUtils.validateModelYear(yearStr);
        if (!yearRes.isValid()) {
            binding.tilCarYear.setError(yearRes.getErrorMessage());
            hasError = true;
        }

        ValidationResult locRes = ValidationUtils.validateRequired(carLoc, "Car Location");
        if (!locRes.isValid()) {
            binding.tilCarLocation.setError(locRes.getErrorMessage());
            hasError = true;
        }

        boolean registerOwner = binding.cbRegisterOwner.isChecked();
        boolean isNewOwner = binding.rbNewOwner.isChecked();

        String ownerName = "";
        String ownerPhone = "";
        String ownerAgeStr = "";
        String ownerLoc = "";
        Integer ownerAge = null;

        if (registerOwner) {
            if (isNewOwner) {
                ownerName = ValidationUtils.trim(binding.etOwnerName.getText() != null ? binding.etOwnerName.getText().toString() : "");
                ownerPhone = ValidationUtils.trim(binding.etOwnerPhone.getText() != null ? binding.etOwnerPhone.getText().toString() : "");
                ownerAgeStr = ValidationUtils.trim(binding.etOwnerAge.getText() != null ? binding.etOwnerAge.getText().toString() : "");
                ownerLoc = ValidationUtils.trim(binding.etOwnerLocation.getText() != null ? binding.etOwnerLocation.getText().toString() : "");

                ValidationResult oNameRes = ValidationUtils.validateRequired(ownerName, "Owner Name");
                if (!oNameRes.isValid()) {
                    binding.tilOwnerName.setError(oNameRes.getErrorMessage());
                    hasError = true;
                }

                ValidationResult oPhoneRes = ValidationUtils.validatePhone(ownerPhone);
                if (!oPhoneRes.isValid()) {
                    binding.tilOwnerPhone.setError(oPhoneRes.getErrorMessage());
                    hasError = true;
                }

                ValidationResult oAgeRes = ValidationUtils.validateOwnerAge(ownerAgeStr);
                if (!oAgeRes.isValid()) {
                    binding.tilOwnerAge.setError(oAgeRes.getErrorMessage());
                    hasError = true;
                } else if (!ownerAgeStr.isEmpty()) {
                    ownerAge = Integer.parseInt(ownerAgeStr);
                }

                ValidationResult oLocRes = ValidationUtils.validateRequired(ownerLoc, "Owner Location");
                if (!oLocRes.isValid()) {
                    binding.tilOwnerLocation.setError(oLocRes.getErrorMessage());
                    hasError = true;
                }
            } else {
                // Select existing owner
                if (selectedExistingOwner == null) {
                    binding.tilSelectOwner.setError(getString(R.string.error_owner_not_selected));
                    hasError = true;
                }
            }
        }

        if (hasError) {
            Toast.makeText(requireContext(), R.string.error_fill_required_fields, Toast.LENGTH_SHORT).show();
            return;
        }

        int modelYear = Integer.parseInt(yearStr);

        // Check duplicate car details
        isSaving = true;
        binding.btnSaveCar.setEnabled(false);

        final String finalOwnerName = ownerName;
        final String finalOwnerPhone = ownerPhone;
        final Integer finalOwnerAge = ownerAge;
        final String finalOwnerLoc = ownerLoc;

        viewModel.checkDuplicateCar(carName, modelYear, carLoc, new Callback<Car>() {
            @Override
            public void onResult(Car duplicateCar) {
                if (!isAdded()) return;

                if (duplicateCar != null && (!isEditMode || duplicateCar.getCarId() != editingCarId)) {
                    String msg = getString(R.string.duplicate_car_warning, carName, modelYear, carLoc);
                    new MaterialAlertDialogBuilder(requireContext())
                            .setTitle(R.string.duplicate_warning_title)
                            .setMessage(msg)
                            .setPositiveButton(R.string.action_proceed_anyway, (dialog, which) -> {
                                checkOwnerDuplicateAndSave(carName, modelYear, carLoc, registerOwner, isNewOwner,
                                        finalOwnerName, finalOwnerPhone, finalOwnerAge, finalOwnerLoc);
                            })
                            .setNegativeButton(R.string.action_cancel, (dialog, which) -> {
                                isSaving = false;
                                binding.btnSaveCar.setEnabled(true);
                            })
                            .setCancelable(false)
                            .show();
                } else {
                    checkOwnerDuplicateAndSave(carName, modelYear, carLoc, registerOwner, isNewOwner,
                            finalOwnerName, finalOwnerPhone, finalOwnerAge, finalOwnerLoc);
                }
            }

            @Override
            public void onError(Throwable t) {
                if (!isAdded()) return;
                checkOwnerDuplicateAndSave(carName, modelYear, carLoc, registerOwner, isNewOwner,
                        finalOwnerName, finalOwnerPhone, finalOwnerAge, finalOwnerLoc);
            }
        });
    }

    private void checkOwnerDuplicateAndSave(String carName, int modelYear, String carLoc,
                                            boolean registerOwner, boolean isNewOwner,
                                            String ownerName, String ownerPhone, Integer ownerAge, String ownerLoc) {
        if (registerOwner && isNewOwner) {
            viewModel.checkDuplicateOwnerPhone(ownerPhone, new Callback<Owner>() {
                @Override
                public void onResult(Owner duplicateOwner) {
                    if (!isAdded()) return;
                    if (duplicateOwner != null) {
                        String msg = getString(R.string.duplicate_owner_phone_warning, ownerPhone, duplicateOwner.getOwnerName());
                        new MaterialAlertDialogBuilder(requireContext())
                                .setTitle(R.string.duplicate_warning_title)
                                .setMessage(msg)
                                .setPositiveButton(R.string.action_proceed_anyway, (dialog, which) -> {
                                    executeCarSave(carName, modelYear, carLoc, registerOwner, isNewOwner,
                                            ownerName, ownerPhone, ownerAge, ownerLoc);
                                })
                                .setNegativeButton(R.string.action_cancel, (dialog, which) -> {
                                    isSaving = false;
                                    binding.btnSaveCar.setEnabled(true);
                                })
                                .setCancelable(false)
                                .show();
                    } else {
                        executeCarSave(carName, modelYear, carLoc, registerOwner, isNewOwner,
                                ownerName, ownerPhone, ownerAge, ownerLoc);
                    }
                }

                @Override
                public void onError(Throwable t) {
                    if (!isAdded()) return;
                    executeCarSave(carName, modelYear, carLoc, registerOwner, isNewOwner,
                            ownerName, ownerPhone, ownerAge, ownerLoc);
                }
            });
        } else {
            executeCarSave(carName, modelYear, carLoc, registerOwner, isNewOwner,
                    ownerName, ownerPhone, ownerAge, ownerLoc);
        }
    }

    private void executeCarSave(String carName, int modelYear, String carLoc,
                                boolean registerOwner, boolean isNewOwner,
                                String ownerName, String ownerPhone, Integer ownerAge, String ownerLoc) {
        long now = System.currentTimeMillis();

        if (isEditMode) {
            Long targetOwnerId = null;
            if (registerOwner) {
                if (isNewOwner) {
                    // Create new owner and link to car
                    Owner newOwner = new Owner(ownerName, ownerPhone, ownerAge, ownerLoc, now, now);
                    viewModel.saveCarWithNewOwner(new Car("REG-" + now, carName, modelYear, carLoc, null, now, now), newOwner, new Callback<Long>() {
                        @Override
                        public void onResult(Long result) {
                        }
                    });
                } else if (selectedExistingOwner != null) {
                    targetOwnerId = selectedExistingOwner.getOwnerId();
                }
            }

            Car car = new Car("REG-" + now, carName, modelYear, carLoc, targetOwnerId, now, now);
            car.setCarId(editingCarId);

            viewModel.updateCar(car, new Callback<Boolean>() {
                @Override
                public void onResult(Boolean success) {
                    if (!isAdded()) return;
                    isSaving = false;
                    binding.btnSaveCar.setEnabled(true);
                    if (Boolean.TRUE.equals(success)) {
                        isFormDirty = false;
                        Toast.makeText(requireContext(), R.string.msg_car_updated, Toast.LENGTH_SHORT).show();
                        getParentFragmentManager().popBackStack();
                    } else {
                        Toast.makeText(requireContext(), "Failed to update car record.", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onError(Throwable t) {
                    if (!isAdded()) return;
                    isSaving = false;
                    binding.btnSaveCar.setEnabled(true);
                    Toast.makeText(requireContext(), "Error updating car: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });

        } else {
            // New Registration
            if (!registerOwner) {
                // OFF: Save car only, ownerId is NULL
                Car car = new Car("REG-" + now, carName, modelYear, carLoc, null, now, now);
                viewModel.saveCarOnly(car, new Callback<Long>() {
                    @Override
                    public void onResult(Long carId) {
                        if (!isAdded()) return;
                        isSaving = false;
                        binding.btnSaveCar.setEnabled(true);
                        if (carId != null && carId > 0) {
                            isFormDirty = false;
                            Toast.makeText(requireContext(), R.string.msg_car_saved, Toast.LENGTH_SHORT).show();
                            clearCarForm();
                        } else {
                            Toast.makeText(requireContext(), "Failed to save car record.", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onError(Throwable t) {
                        if (!isAdded()) return;
                        isSaving = false;
                        binding.btnSaveCar.setEnabled(true);
                        Toast.makeText(requireContext(), "Error saving car: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
            } else if (isNewOwner) {
                // ON & New Owner: Transactional save car + owner
                Car car = new Car("REG-" + now, carName, modelYear, carLoc, null, now, now);
                Owner owner = new Owner(ownerName, ownerPhone, ownerAge, ownerLoc, now, now);
                viewModel.saveCarWithNewOwner(car, owner, new Callback<Long>() {
                    @Override
                    public void onResult(Long carId) {
                        if (!isAdded()) return;
                        isSaving = false;
                        binding.btnSaveCar.setEnabled(true);
                        if (carId != null && carId > 0) {
                            isFormDirty = false;
                            Toast.makeText(requireContext(), R.string.msg_car_owner_saved, Toast.LENGTH_SHORT).show();
                            String whatsappMsg = "Hello " + ownerName + ",\n\nYour car & owner registration with Travel Manager is complete!\n" +
                                    "• Car Name: " + carName + " (" + modelYear + ")\n" +
                                    "• Location: " + carLoc + "\n" +
                                    "• Owner Name: " + ownerName + "\n\n" +
                                    "Thank you for managing your vehicle with Aarush Tours and Travels!";
                            clearCarForm();
                            loadOwnersList();
                            WhatsAppHelper.promptAndSendWhatsApp(requireContext(), ownerName, ownerPhone, whatsappMsg);
                        } else {
                            Toast.makeText(requireContext(), "Failed to save car and owner.", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onError(Throwable t) {
                        if (!isAdded()) return;
                        isSaving = false;
                        binding.btnSaveCar.setEnabled(true);
                        Toast.makeText(requireContext(), "Error saving car and owner: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
            } else {
                // ON & Existing Owner: Link to selected ownerId
                Long ownerId = selectedExistingOwner != null ? selectedExistingOwner.getOwnerId() : null;
                Car car = new Car("REG-" + now, carName, modelYear, carLoc, ownerId, now, now);
                viewModel.saveCarOnly(car, new Callback<Long>() {
                    @Override
                    public void onResult(Long carId) {
                        if (!isAdded()) return;
                        isSaving = false;
                        binding.btnSaveCar.setEnabled(true);
                        if (carId != null && carId > 0) {
                            isFormDirty = false;
                            Toast.makeText(requireContext(), R.string.msg_car_owner_linked, Toast.LENGTH_SHORT).show();
                            clearCarForm();
                        } else {
                            Toast.makeText(requireContext(), "Failed to save car record.", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onError(Throwable t) {
                        if (!isAdded()) return;
                        isSaving = false;
                        binding.btnSaveCar.setEnabled(true);
                        Toast.makeText(requireContext(), "Error saving car: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
            }
        }
    }

    private void clearCarForm() {
        binding.etCarName.setText("");
        binding.etCarYear.setText("");
        binding.etCarLocation.setText("");

        binding.cbRegisterOwner.setChecked(false);
        setupOwnerSubform(false);

        binding.rbNewOwner.setChecked(true);
        binding.layoutNewOwnerFields.setVisibility(View.VISIBLE);
        binding.layoutExistingOwner.setVisibility(View.GONE);

        binding.etOwnerName.setText("");
        binding.etOwnerPhone.setText("");
        binding.etOwnerAge.setText("");
        binding.etOwnerLocation.setText("");

        binding.actvSelectOwner.setText("", false);
        selectedExistingOwner = null;

        binding.tilCarName.setError(null);
        binding.tilCarYear.setError(null);
        binding.tilCarLocation.setError(null);

        binding.etCarName.requestFocus();
        isFormDirty = false;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
