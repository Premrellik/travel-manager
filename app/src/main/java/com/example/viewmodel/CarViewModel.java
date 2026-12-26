package com.example.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;
import com.example.data.entity.Car;
import com.example.data.entity.Owner;
import com.example.data.repository.Callback;
import com.example.data.repository.TravelRepository;
import com.example.model.CarWithOwner;
import java.util.List;

public class CarViewModel extends AndroidViewModel {

    private final TravelRepository repository;
    private final MutableLiveData<String> searchQuery = new MutableLiveData<>("");
    private final LiveData<List<CarWithOwner>> carList;

    public CarViewModel(@NonNull Application application) {
        super(application);
        this.repository = new TravelRepository(application);

        carList = Transformations.switchMap(searchQuery, query -> {
            if (query == null || query.trim().isEmpty()) {
                return repository.getAllCarsWithOwner();
            } else {
                return repository.searchCarsWithOwner(query.trim());
            }
        });
    }

    public LiveData<List<CarWithOwner>> getCarList() {
        return carList;
    }

    public LiveData<Integer> getTotalCarCount() {
        return repository.getTotalCarCount();
    }

    public void setSearchQuery(String query) {
        searchQuery.setValue(query);
    }

    public LiveData<String> getSearchQuery() {
        return searchQuery;
    }

    public void getAllCarsWithOwnerSync(Callback<List<CarWithOwner>> callback) {
        repository.getAllCarsWithOwnerSync(callback);
    }

    public void searchCarsWithOwnerSync(String query, Callback<List<CarWithOwner>> callback) {
        repository.searchCarsWithOwnerSync(query, callback);
    }

    public void loadExistingOwners(Callback<List<Owner>> callback) {
        repository.getAllOwnersSync(callback);
    }

    public void checkDuplicateCar(String name, int year, String location, Callback<Car> callback) {
        repository.checkCarDuplicate(name, year, location, callback);
    }

    public void checkDuplicateOwnerPhone(String phone, Callback<Owner> callback) {
        repository.checkOwnerDuplicatePhone(phone, callback);
    }

    public void saveCarOnly(Car car, Callback<Long> callback) {
        repository.insertCar(car, callback);
    }

    public void saveCarWithNewOwner(Car car, Owner owner, Callback<Long> callback) {
        repository.insertCarWithNewOwner(car, owner, callback);
    }

    public void updateCar(Car car, Callback<Boolean> callback) {
        repository.updateCar(car, callback);
    }

    public void deleteCar(Car car, Callback<Boolean> callback) {
        repository.deleteCar(car, callback);
    }
}
