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
import com.example.model.OwnerWithCarCount;
import java.util.List;

public class OwnerViewModel extends AndroidViewModel {

    private final TravelRepository repository;
    private final MutableLiveData<String> searchQuery = new MutableLiveData<>("");
    private final LiveData<List<OwnerWithCarCount>> ownerList;

    public OwnerViewModel(@NonNull Application application) {
        super(application);
        this.repository = new TravelRepository(application);

        ownerList = Transformations.switchMap(searchQuery, query -> {
            if (query == null || query.trim().isEmpty()) {
                return repository.getAllOwnersWithCarCount();
            } else {
                return repository.searchOwnersWithCarCount(query.trim());
            }
        });
    }

    public LiveData<List<OwnerWithCarCount>> getOwnerList() {
        return ownerList;
    }

    public LiveData<Integer> getTotalOwnerCount() {
        return repository.getTotalOwnerCount();
    }

    public void setSearchQuery(String query) {
        searchQuery.setValue(query);
    }

    public LiveData<String> getSearchQuery() {
        return searchQuery;
    }

    public void getAllOwnersWithCarCountSync(Callback<List<OwnerWithCarCount>> callback) {
        repository.getAllOwnersWithCarCountSync(callback);
    }

    public void searchOwnersWithCarCountSync(String query, Callback<List<OwnerWithCarCount>> callback) {
        repository.searchOwnersWithCarCountSync(query, callback);
    }

    public void loadOtherOwners(Callback<List<Owner>> callback) {
        repository.getAllOwnersSync(callback);
    }

    public void checkCarsForOwner(long ownerId, Callback<List<Car>> callback) {
        repository.getCarsForOwner(ownerId, callback);
    }

    public void checkDuplicateOwnerPhone(String phone, Callback<Owner> callback) {
        repository.checkOwnerDuplicatePhone(phone, callback);
    }

    public void updateOwner(Owner owner, Callback<Boolean> callback) {
        repository.updateOwner(owner, callback);
    }

    public void deleteOwnerDirect(long ownerId, Callback<Boolean> callback) {
        repository.deleteOwnerDirect(ownerId, callback);
    }

    public void unlinkCarsAndDeleteOwner(long ownerId, Callback<Boolean> callback) {
        repository.unlinkCarsAndDeleteOwner(ownerId, callback);
    }

    public void reassignCarsAndDeleteOwner(long oldOwnerId, long newOwnerId, Callback<Boolean> callback) {
        repository.reassignCarsAndDeleteOwner(oldOwnerId, newOwnerId, callback);
    }
}
