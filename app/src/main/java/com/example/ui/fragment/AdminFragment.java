package com.example.ui.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.example.R;
import com.example.data.repository.Callback;
import com.example.data.repository.TravelRepository;
import com.example.databinding.FragmentAdminConsoleBinding;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

public class AdminFragment extends Fragment {

    private FragmentAdminConsoleBinding binding;
    private TravelRepository repository;

    public static AdminFragment newInstance() {
        return new AdminFragment();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentAdminConsoleBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        repository = new TravelRepository(requireActivity().getApplication());

        binding.btnForceDeleteDrivers.setOnClickListener(v -> confirmAndExecute(
                "Force Delete Drivers",
                "Are you sure you want to force delete all drivers? Driver primary keys will reset to 1.",
                () -> repository.forceDeleteAllDrivers(new Callback<Boolean>() {
                    @Override
                    public void onResult(Boolean result) {
                        Toast.makeText(requireContext(), "All driver records deleted and primary key reset to 1.", Toast.LENGTH_SHORT).show();
                    }

                    @Override
                    public void onError(Throwable throwable) {
                        Toast.makeText(requireContext(), "Failed to delete drivers: " + throwable.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                })
        ));

        binding.btnForceDeleteCars.setOnClickListener(v -> confirmAndExecute(
                "Force Delete Cars",
                "Are you sure you want to force delete all cars? Car primary keys will reset to 1.",
                () -> repository.forceDeleteAllCars(new Callback<Boolean>() {
                    @Override
                    public void onResult(Boolean result) {
                        Toast.makeText(requireContext(), "All car records deleted and primary key reset to 1.", Toast.LENGTH_SHORT).show();
                    }

                    @Override
                    public void onError(Throwable throwable) {
                        Toast.makeText(requireContext(), "Failed to delete cars: " + throwable.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                })
        ));

        binding.btnForceDeleteOwners.setOnClickListener(v -> confirmAndExecute(
                "Force Delete Owners & Cars",
                "Are you sure you want to force delete all owners and associated cars? Primary keys will reset to 1.",
                () -> repository.forceDeleteAllOwnersAndCars(new Callback<Boolean>() {
                    @Override
                    public void onResult(Boolean result) {
                        Toast.makeText(requireContext(), "All owner and car records deleted and primary keys reset to 1.", Toast.LENGTH_SHORT).show();
                    }

                    @Override
                    public void onError(Throwable throwable) {
                        Toast.makeText(requireContext(), "Failed to delete owners: " + throwable.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                })
        ));

        binding.btnMasterForceReset.setOnClickListener(v -> confirmAndExecute(
                getString(R.string.admin_reset_confirm_title),
                getString(R.string.admin_reset_confirm_msg),
                () -> repository.forceResetAllData(new Callback<Boolean>() {
                    @Override
                    public void onResult(Boolean result) {
                        Toast.makeText(requireContext(), R.string.admin_reset_success, Toast.LENGTH_LONG).show();
                    }

                    @Override
                    public void onError(Throwable throwable) {
                        Toast.makeText(requireContext(), "Failed to reset database: " + throwable.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                })
        ));
    }

    private void confirmAndExecute(String title, String message, Runnable action) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton(R.string.action_confirm, (dialog, which) -> action.run())
                .setNegativeButton(R.string.action_cancel, null)
                .show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
