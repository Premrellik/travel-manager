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
import androidx.recyclerview.widget.LinearLayoutManager;
import com.example.R;
import com.example.data.entity.Car;
import com.example.data.entity.Owner;
import com.example.data.repository.Callback;
import com.example.data.repository.TravelRepository;
import com.example.databinding.FragmentOwnerCarsRegistrationBinding;
import com.example.model.CarFormItem;
import com.example.ui.adapter.CarFormAdapter;
import com.example.util.WhatsAppHelper;
import com.example.validation.ValidationResult;
import com.example.validation.ValidationUtils;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class OwnerCarsRegistrationFragment extends Fragment implements CarFormAdapter.OnCarFormRemoveListener {

    private static final String ARG_EDIT_MODE = "arg_edit_mode";
    private static final String ARG_OWNER_ID = "arg_owner_id";

    private FragmentOwnerCarsRegistrationBinding binding;
    private TravelRepository repository;
    private CarFormAdapter carFormAdapter;

    private boolean isEditMode = false;
    private long ownerId = -1;
    private long ownerCreatedAt = System.currentTimeMillis();

    private final List<Long> removedCarIds = new ArrayList<>();
    private boolean isSaving = false;
    private boolean isFormDirty = false;

    public static OwnerCarsRegistrationFragment newInstance() {
        return new OwnerCarsRegistrationFragment();
    }

    public static OwnerCarsRegistrationFragment newInstanceForEdit(long ownerId) {
        OwnerCarsRegistrationFragment fragment = new OwnerCarsRegistrationFragment();
        Bundle args = new Bundle();
        args.putBoolean(ARG_EDIT_MODE, true);
        args.putLong(ARG_OWNER_ID, ownerId);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentOwnerCarsRegistrationBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        repository = new TravelRepository(requireActivity().getApplication());

        setupRecyclerView();
        setupFormTextWatchers();

        Bundle args = getArguments();
        if (args != null && args.getBoolean(ARG_EDIT_MODE, false)) {
            isEditMode = true;
            ownerId = args.getLong(ARG_OWNER_ID, -1);
            binding.tvFormTitle.setText(R.string.owner_cars_edit_title);
            binding.btnSaveOwnerAndCars.setText(R.string.action_update);
            loadExistingOwnerData();
        } else {
            // New Registration: Start with 1 empty car form
            carFormAdapter.addCarForm(new CarFormItem());
        }

        binding.btnAddCar.setOnClickListener(v -> handleAddCar());
        binding.btnSaveOwnerAndCars.setOnClickListener(v -> handleSave());
        binding.btnCancelOwnerCars.setOnClickListener(v -> handleCancel());

        setupBackPressHandler();
    }

    private void setupRecyclerView() {
        carFormAdapter = new CarFormAdapter(this);
        binding.rvCarForms.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvCarForms.setAdapter(carFormAdapter);
    }

    private void setupFormTextWatchers() {
        TextWatcher dirtyWatcher = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                isFormDirty = true;
            }
            @Override public void afterTextChanged(Editable s) {}
        };

        binding.etOwnerName.addTextChangedListener(dirtyWatcher);
        binding.etOwnerPhone.addTextChangedListener(dirtyWatcher);
        binding.etOwnerAge.addTextChangedListener(dirtyWatcher);
        binding.etOwnerLocation.addTextChangedListener(dirtyWatcher);
    }

    private void loadExistingOwnerData() {
        if (ownerId <= 0) return;

        repository.getOwnerById(ownerId, new Callback<Owner>() {
            @Override
            public void onResult(Owner owner) {
                if (!isAdded() || owner == null) return;
                ownerCreatedAt = owner.getCreatedAt();
                binding.etOwnerName.setText(owner.getOwnerName());
                binding.etOwnerPhone.setText(owner.getPhoneNumber());
                if (owner.getAge() != null) {
                    binding.etOwnerAge.setText(String.valueOf(owner.getAge()));
                }
                binding.etOwnerLocation.setText(owner.getLocation());

                // Fetch associated cars
                repository.getCarsByOwnerIdSync(ownerId, new Callback<List<Car>>() {
                    @Override
                    public void onResult(List<Car> cars) {
                        if (!isAdded()) return;
                        List<CarFormItem> formItems = new ArrayList<>();
                        if (cars != null && !cars.isEmpty()) {
                            for (Car car : cars) {
                                formItems.add(new CarFormItem(
                                        car.getCarId(),
                                        car.getVehicleRegistrationNumber(),
                                        car.getCarName(),
                                        String.valueOf(car.getModelYear()),
                                        car.getLocation()
                                ));
                            }
                        } else {
                            formItems.add(new CarFormItem());
                        }
                        carFormAdapter.setItems(formItems);
                        isFormDirty = false;
                    }

                    @Override
                    public void onError(Throwable t) {
                        if (!isAdded()) return;
                        carFormAdapter.addCarForm(new CarFormItem());
                    }
                });
            }

            @Override
            public void onError(Throwable t) {
                if (!isAdded()) return;
                Toast.makeText(requireContext(), "Failed to load owner details.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void handleAddCar() {
        isFormDirty = true;
        CarFormItem newItem = new CarFormItem();
        carFormAdapter.addCarForm(newItem);

        int newIndex = carFormAdapter.getItemCount() - 1;
        binding.rvCarForms.postDelayed(() -> {
            if (binding != null && binding.rvCarForms != null && binding.carFormsNestedScroll != null) {
                binding.rvCarForms.smoothScrollToPosition(newIndex);
                binding.carFormsNestedScroll.post(() -> binding.carFormsNestedScroll.fullScroll(View.FOCUS_DOWN));
            }
        }, 100);
    }

    @Override
    public void onRemoveCarForm(int position, CarFormItem item) {
        isFormDirty = true;
        if (item.getCarId() > 0) {
            removedCarIds.add(item.getCarId());
        }
        carFormAdapter.removeCarForm(position);
    }

    private void handleCancel() {
        if (isFormDirty) {
            showDiscardDialog();
        } else {
            navigateBackToOwnerRecords();
        }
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

    private void showDiscardDialog() {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.unsaved_changes_title)
                .setMessage(R.string.unsaved_changes_message)
                .setPositiveButton(R.string.action_discard, (dialog, which) -> {
                    isFormDirty = false;
                    navigateBackToOwnerRecords();
                })
                .setNegativeButton(R.string.action_keep_editing, null)
                .show();
    }

    private void handleSave() {
        if (isSaving) return;

        // Clear owner field errors
        binding.tilOwnerName.setError(null);
        binding.tilOwnerPhone.setError(null);
        binding.tilOwnerAge.setError(null);
        binding.tilOwnerLocation.setError(null);

        // Clear car form item errors
        List<CarFormItem> formItems = carFormAdapter.getItems();
        for (CarFormItem item : formItems) {
            item.clearErrors();
        }
        carFormAdapter.notifyDataSetChanged();

        String ownerName = ValidationUtils.trim(binding.etOwnerName.getText() != null ? binding.etOwnerName.getText().toString() : "");
        String ownerPhone = ValidationUtils.trim(binding.etOwnerPhone.getText() != null ? binding.etOwnerPhone.getText().toString() : "");
        String ownerAgeStr = ValidationUtils.trim(binding.etOwnerAge.getText() != null ? binding.etOwnerAge.getText().toString() : "");
        String ownerLoc = ValidationUtils.trim(binding.etOwnerLocation.getText() != null ? binding.etOwnerLocation.getText().toString() : "");

        boolean hasError = false;

        // Validate Owner
        ValidationResult nameRes = ValidationUtils.validateRequired(ownerName, "Owner Name");
        if (!nameRes.isValid()) {
            binding.tilOwnerName.setError(nameRes.getErrorMessage());
            hasError = true;
        }

        ValidationResult phoneRes = ValidationUtils.validatePhone(ownerPhone);
        if (!phoneRes.isValid()) {
            binding.tilOwnerPhone.setError(phoneRes.getErrorMessage());
            hasError = true;
        }

        ValidationResult ageRes = ValidationUtils.validateOwnerAge(ownerAgeStr);
        if (!ageRes.isValid()) {
            binding.tilOwnerAge.setError(ageRes.getErrorMessage());
            hasError = true;
        }

        ValidationResult locRes = ValidationUtils.validateRequired(ownerLoc, "Owner Location");
        if (!locRes.isValid()) {
            binding.tilOwnerLocation.setError(locRes.getErrorMessage());
            hasError = true;
        }

        // Validate Car Forms
        Set<String> screenRegNumbers = new HashSet<>();
        for (int i = 0; i < formItems.size(); i++) {
            CarFormItem item = formItems.get(i);

            ValidationResult regRes = ValidationUtils.validateVehicleRegistrationNumber(item.getVehicleRegistrationNumber());
            if (!regRes.isValid()) {
                item.setRegNumError(regRes.getErrorMessage());
                hasError = true;
            } else {
                String normalized = ValidationUtils.normalizeRegistrationNumber(item.getVehicleRegistrationNumber());
                if (screenRegNumbers.contains(normalized)) {
                    item.setRegNumError("Duplicate registration number on this screen.");
                    hasError = true;
                } else {
                    screenRegNumbers.add(normalized);
                }
            }

            ValidationResult cNameRes = ValidationUtils.validateRequired(item.getCarName(), "Car Name");
            if (!cNameRes.isValid()) {
                item.setCarNameError(cNameRes.getErrorMessage());
                hasError = true;
            }

            ValidationResult cYearRes = ValidationUtils.validateModelYear(item.getModelYearStr());
            if (!cYearRes.isValid()) {
                item.setModelYearError(cYearRes.getErrorMessage());
                hasError = true;
            }

            ValidationResult cLocRes = ValidationUtils.validateRequired(item.getLocation(), "Vehicle Location");
            if (!cLocRes.isValid()) {
                item.setLocationError(cLocRes.getErrorMessage());
                hasError = true;
            }
        }

        if (hasError) {
            carFormAdapter.notifyDataSetChanged();
            Toast.makeText(requireContext(), R.string.error_fill_required_fields, Toast.LENGTH_SHORT).show();
            return;
        }

        // Check duplicate registration numbers in DB
        checkDbRegistrationNumbersAndExecuteSave(ownerName, ownerPhone, ownerAgeStr, ownerLoc, formItems, 0);
    }

    private void checkDbRegistrationNumbersAndExecuteSave(
            String ownerName, String ownerPhone, String ownerAgeStr, String ownerLoc,
            List<CarFormItem> items, int index) {

        if (index >= items.size()) {
            showConfirmationDialog(ownerName, ownerPhone, ownerAgeStr, ownerLoc, items);
            return;
        }

        CarFormItem currentItem = items.get(index);
        String normRegNum = ValidationUtils.normalizeRegistrationNumber(currentItem.getVehicleRegistrationNumber());

        repository.checkVehicleRegistrationNumberDuplicate(normRegNum, currentItem.getCarId(), new Callback<Car>() {
            @Override
            public void onResult(Car duplicate) {
                if (!isAdded()) return;
                if (duplicate != null) {
                    currentItem.setRegNumError("Registration number " + normRegNum + " is already in use by another car.");
                    carFormAdapter.notifyDataSetChanged();
                    Toast.makeText(requireContext(), "Duplicate registration number found.", Toast.LENGTH_SHORT).show();
                } else {
                    checkDbRegistrationNumbersAndExecuteSave(ownerName, ownerPhone, ownerAgeStr, ownerLoc, items, index + 1);
                }
            }

            @Override
            public void onError(Throwable t) {
                if (!isAdded()) return;
                checkDbRegistrationNumbersAndExecuteSave(ownerName, ownerPhone, ownerAgeStr, ownerLoc, items, index + 1);
            }
        });
    }

    private void showConfirmationDialog(
            String ownerName, String ownerPhone, String ownerAgeStr, String ownerLoc,
            List<CarFormItem> items) {

        com.example.databinding.DialogConfirmSubmissionBinding confirmBinding =
                com.example.databinding.DialogConfirmSubmissionBinding.inflate(getLayoutInflater());

        String ageText = ownerAgeStr.isEmpty() ? "Not specified" : ownerAgeStr + " years";
        String ownerSummary = "• Name: " + ownerName + "\n" +
                "• Phone: " + ownerPhone + "\n" +
                "• Age: " + ageText + "\n" +
                "• Location: " + ownerLoc;
        confirmBinding.tvOwnerSummary.setText(ownerSummary);

        confirmBinding.tvCarsSummaryHeader.setText("Car Details (" + items.size() + (items.size() == 1 ? " Car)" : " Cars)"));

        StringBuilder carSb = new StringBuilder();
        if (items.isEmpty()) {
            carSb.append("No cars added.");
        } else {
            for (int i = 0; i < items.size(); i++) {
                CarFormItem item = items.get(i);
                String normReg = ValidationUtils.normalizeRegistrationNumber(item.getVehicleRegistrationNumber());
                carSb.append("• Car ").append(i + 1).append(": ")
                     .append(normReg).append(" - ")
                     .append(item.getCarName()).append(" (")
                     .append(item.getModelYearStr()).append(") - ")
                     .append(item.getLocation());
                if (i < items.size() - 1) {
                    carSb.append("\n\n");
                }
            }
        }
        confirmBinding.tvCarsSummary.setText(carSb.toString());

        new MaterialAlertDialogBuilder(requireContext())
                .setView(confirmBinding.getRoot())
                .setPositiveButton("Confirm & Save", (dialog, which) -> {
                    executeFinalTransactionSave(ownerName, ownerPhone, ownerAgeStr, ownerLoc, items);
                })
                .setNegativeButton("Edit / Review", null)
                .show();
    }

    private void executeFinalTransactionSave(
            String ownerName, String ownerPhone, String ownerAgeStr, String ownerLoc,
            List<CarFormItem> items) {

        isSaving = true;
        binding.btnSaveOwnerAndCars.setEnabled(false);

        Integer age = ownerAgeStr.isEmpty() ? null : Integer.parseInt(ownerAgeStr);
        long now = System.currentTimeMillis();

        Owner owner = new Owner(ownerName, ownerPhone, age, ownerLoc, isEditMode ? ownerCreatedAt : now, now);
        if (isEditMode) {
            owner.setOwnerId(ownerId);
        }

        List<Car> cars = new ArrayList<>();
        for (CarFormItem formItem : items) {
            String normRegNum = ValidationUtils.normalizeRegistrationNumber(formItem.getVehicleRegistrationNumber());
            int year = Integer.parseInt(formItem.getModelYearStr());

            Car car = new Car(normRegNum, formItem.getCarName(), year, formItem.getLocation(), isEditMode ? ownerId : null, now, now);
            if (formItem.getCarId() > 0) {
                car.setCarId(formItem.getCarId());
            }
            cars.add(car);
        }

        repository.saveOwnerAndCars(owner, cars, removedCarIds, new Callback<Long>() {
            @Override
            public void onResult(Long savedOwnerId) {
                if (!isAdded()) return;
                isSaving = false;
                binding.btnSaveOwnerAndCars.setEnabled(true);
                if (savedOwnerId != null && savedOwnerId > 0) {
                    isFormDirty = false;
                    Toast.makeText(requireContext(), R.string.msg_owner_cars_saved, Toast.LENGTH_SHORT).show();
                    String whatsappMsg = "Hello " + ownerName + ",\n\nYour owner & car registration with Travel Manager is complete!\n" +
                            "• Owner Name: " + ownerName + "\n" +
                            "• Location: " + ownerLoc + "\n" +
                            "• Registered Vehicles: " + cars.size() + "\n\n" +
                            "Thank you for managing your fleet with Aarush Tours and Travels!";
                    if (isEditMode) {
                        navigateBackToOwnerRecords();
                    } else {
                        clearForm();
                    }
                    WhatsAppHelper.promptAndSendWhatsApp(requireContext(), ownerName, ownerPhone, whatsappMsg);
                } else {
                    Toast.makeText(requireContext(), "Failed to save owner and car details.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onError(Throwable t) {
                if (!isAdded()) return;
                isSaving = false;
                binding.btnSaveOwnerAndCars.setEnabled(true);
                Toast.makeText(requireContext(), "Error saving details: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void clearForm() {
        binding.etOwnerName.setText("");
        binding.etOwnerPhone.setText("");
        binding.etOwnerAge.setText("");
        binding.etOwnerLocation.setText("");

        binding.tilOwnerName.setError(null);
        binding.tilOwnerPhone.setError(null);
        binding.tilOwnerAge.setError(null);
        binding.tilOwnerLocation.setError(null);

        removedCarIds.clear();
        List<CarFormItem> freshItems = new ArrayList<>();
        freshItems.add(new CarFormItem());
        carFormAdapter.setItems(freshItems);

        binding.scrollView.post(() -> binding.scrollView.smoothScrollTo(0, 0));
        binding.etOwnerName.requestFocus();
        isFormDirty = false;
    }

    private void navigateBackToOwnerRecords() {
        getParentFragmentManager().popBackStack();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
