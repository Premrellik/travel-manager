package com.example;

import android.graphics.Color;
import android.os.Bundle;
import android.text.InputType;
import android.view.MenuItem;
import android.widget.LinearLayout;
import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.view.GravityCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import com.example.databinding.ActivityMainBinding;
import com.example.ui.fragment.AdminFragment;
import com.example.ui.fragment.CarRecordsFragment;
import com.example.ui.fragment.CarRegistrationFragment;
import com.example.ui.fragment.DriverRecordsFragment;
import com.example.ui.fragment.DriverRegistrationFragment;
import com.example.ui.fragment.OwnerCarsRegistrationFragment;
import com.example.ui.fragment.OwnerRecordsFragment;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.navigation.NavigationView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class MainActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {

    private ActivityMainBinding binding;
    private ActionBarDrawerToggle drawerToggle;

    private boolean isRegistrationExpanded = true;
    private boolean isRecordsExpanded = true;
    private int currentSelectedItemId = R.id.nav_driver_registration;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);

        drawerToggle = new ActionBarDrawerToggle(
                this,
                binding.drawerLayout,
                binding.toolbar,
                R.string.navigation_drawer_open,
                R.string.navigation_drawer_close
        );
        drawerToggle.getDrawerArrowDrawable().setColor(Color.WHITE);
        binding.drawerLayout.addDrawerListener(drawerToggle);
        drawerToggle.syncState();

        binding.navView.setNavigationItemSelectedListener(this);

        if (savedInstanceState == null) {
            navigateToDestination(R.id.nav_driver_registration, false);
        }

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (binding.drawerLayout.isDrawerOpen(GravityCompat.START)) {
                    binding.drawerLayout.closeDrawer(GravityCompat.START);
                } else if (getSupportFragmentManager().getBackStackEntryCount() > 0) {
                    getSupportFragmentManager().popBackStack();
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });

        getSupportFragmentManager().addOnBackStackChangedListener(() -> {
            updateToolbarTitleForCurrentFragment();
        });
    }

    private void updateToolbarTitleForCurrentFragment() {
        Fragment current = getSupportFragmentManager().findFragmentById(R.id.fragment_container);
        if (current instanceof DriverRegistrationFragment) {
            binding.toolbar.setTitle(R.string.nav_driver_registration);
            binding.navView.setCheckedItem(R.id.nav_driver_registration);
        } else if (current instanceof OwnerCarsRegistrationFragment) {
            binding.toolbar.setTitle(R.string.nav_owner_car_registration);
            binding.navView.setCheckedItem(R.id.nav_owner_car_registration);
        } else if (current instanceof DriverRecordsFragment) {
            binding.toolbar.setTitle(R.string.nav_driver_records);
            binding.navView.setCheckedItem(R.id.nav_driver_records);
        } else if (current instanceof CarRecordsFragment) {
            binding.toolbar.setTitle(R.string.nav_car_records);
            binding.navView.setCheckedItem(R.id.nav_car_records);
        } else if (current instanceof OwnerRecordsFragment) {
            binding.toolbar.setTitle(R.string.nav_owner_records);
            binding.navView.setCheckedItem(R.id.nav_owner_records);
        } else if (current instanceof AdminFragment) {
            binding.toolbar.setTitle(R.string.nav_admin_console);
            binding.navView.setCheckedItem(R.id.nav_admin);
        }
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.nav_header_registration) {
            // Toggle registration group items
            isRegistrationExpanded = !isRegistrationExpanded;
            binding.navView.getMenu().findItem(R.id.nav_driver_registration).setVisible(isRegistrationExpanded);
            MenuItem ownerCarItem = binding.navView.getMenu().findItem(R.id.nav_owner_car_registration);
            if (ownerCarItem != null) ownerCarItem.setVisible(isRegistrationExpanded);
            item.setTitle(isRegistrationExpanded ? "REGISTRATION ▼" : "REGISTRATION ▶");
            return true;
        } else if (id == R.id.nav_header_records) {
            // Toggle records group items
            isRecordsExpanded = !isRecordsExpanded;
            binding.navView.getMenu().findItem(R.id.nav_driver_records).setVisible(isRecordsExpanded);
            binding.navView.getMenu().findItem(R.id.nav_car_records).setVisible(isRecordsExpanded);
            binding.navView.getMenu().findItem(R.id.nav_owner_records).setVisible(isRecordsExpanded);
            item.setTitle(isRecordsExpanded ? "RECORDS ▼" : "RECORDS ▶");
            return true;
        } else if (id == R.id.nav_admin) {
            binding.drawerLayout.closeDrawer(GravityCompat.START);
            showAdminPasswordDialog();
            return true;
        }

        navigateToDestination(id, true);
        binding.drawerLayout.closeDrawer(GravityCompat.START);
        return true;
    }

    private void showAdminPasswordDialog() {
        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        int padding = (int) (20 * getResources().getDisplayMetrics().density);
        container.setPadding(padding, padding / 2, padding, 0);

        TextInputLayout til = new TextInputLayout(this, null, com.google.android.material.R.style.Widget_Material3_TextInputLayout_OutlinedBox);
        til.setHint("Admin Password");
        til.setErrorEnabled(true);

        TextInputEditText et = new TextInputEditText(til.getContext());
        et.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        et.setMaxLines(1);
        til.addView(et);
        container.addView(til);

        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.admin_password_title)
                .setMessage(R.string.admin_password_prompt)
                .setView(container)
                .setPositiveButton(R.string.action_confirm, null)
                .setNegativeButton(R.string.action_cancel, (d, which) -> updateToolbarTitleForCurrentFragment())
                .create();

        dialog.setOnShowListener(d -> {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
                String input = et.getText() != null ? et.getText().toString().trim() : "";
                if ("1998".equals(input)) {
                    til.setError(null);
                    dialog.dismiss();
                    navigateToAdminFragment();
                } else {
                    til.setError(getString(R.string.admin_password_incorrect));
                }
            });
        });

        dialog.show();
    }

    private void navigateToAdminFragment() {
        currentSelectedItemId = R.id.nav_admin;
        binding.toolbar.setTitle(R.string.nav_admin_console);
        binding.navView.setCheckedItem(R.id.nav_admin);

        FragmentManager fm = getSupportFragmentManager();
        fm.popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE);

        fm.beginTransaction()
                .replace(R.id.fragment_container, AdminFragment.newInstance())
                .commit();
    }

    private void navigateToDestination(int itemId, boolean addToBackStack) {
        Fragment targetFragment = null;
        String title = getString(R.string.app_name);

        if (itemId == R.id.nav_driver_registration) {
            targetFragment = DriverRegistrationFragment.newInstance();
            title = getString(R.string.nav_driver_registration);
        } else if (itemId == R.id.nav_owner_car_registration) {
            targetFragment = OwnerCarsRegistrationFragment.newInstance();
            title = getString(R.string.nav_owner_car_registration);
        } else if (itemId == R.id.nav_driver_records) {
            targetFragment = DriverRecordsFragment.newInstance();
            title = getString(R.string.nav_driver_records);
        } else if (itemId == R.id.nav_car_records) {
            targetFragment = CarRecordsFragment.newInstance();
            title = getString(R.string.nav_car_records);
        } else if (itemId == R.id.nav_owner_records) {
            targetFragment = OwnerRecordsFragment.newInstance();
            title = getString(R.string.nav_owner_records);
        } else if (itemId == R.id.nav_admin) {
            showAdminPasswordDialog();
            return;
        }

        if (targetFragment != null) {
            currentSelectedItemId = itemId;
            binding.toolbar.setTitle(title);
            binding.navView.setCheckedItem(itemId);

            FragmentManager fm = getSupportFragmentManager();
            // Clear backstack when navigating via primary drawer menu
            fm.popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE);

            fm.beginTransaction()
                    .replace(R.id.fragment_container, targetFragment)
                    .commit();
        }
    }
}
