package com.example.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;
import com.example.data.entity.Driver;
import com.example.data.repository.Callback;
import com.example.data.repository.TravelRepository;
import java.util.List;

public class DriverViewModel extends AndroidViewModel {

    private final TravelRepository repository;
    private final MutableLiveData<String> searchQuery = new MutableLiveData<>("");
    private final LiveData<List<Driver>> driverList;

    public DriverViewModel(@NonNull Application application) {
        super(application);
        this.repository = new TravelRepository(application);

        driverList = Transformations.switchMap(searchQuery, query -> {
            if (query == null || query.trim().isEmpty()) {
                return repository.getAllDrivers();
            } else {
                return repository.searchDrivers(query.trim());
            }
        });
    }

    public LiveData<List<Driver>> getDriverList() {
        return driverList;
    }

    public LiveData<Integer> getTotalDriverCount() {
        return repository.getTotalDriverCount();
    }

    public void setSearchQuery(String query) {
        searchQuery.setValue(query);
    }

    public LiveData<String> getSearchQuery() {
        return searchQuery;
    }

    public void checkDuplicatePhone(String phone, Callback<Driver> callback) {
        repository.checkDriverDuplicatePhone(phone, callback);
    }

    public void saveDriver(Driver driver, Callback<Long> callback) {
        repository.insertDriver(driver, callback);
    }

    public void updateDriver(Driver driver, Callback<Boolean> callback) {
        repository.updateDriver(driver, callback);
    }

    public void deleteDriver(Driver driver, Callback<Boolean> callback) {
        repository.deleteDriver(driver, callback);
    }

    public void getAllDriversSync(Callback<List<Driver>> callback) {
        repository.getAllDriversSync(callback);
    }

    public void searchDriversSync(String query, Callback<List<Driver>> callback) {
        repository.searchDriversSync(query, callback);
    }
}
