package com.example.data.repository;

import android.app.Application;
import android.os.Handler;
import android.os.Looper;
import androidx.lifecycle.LiveData;
import com.example.data.dao.CarDao;
import com.example.data.dao.DriverDao;
import com.example.data.dao.OwnerDao;
import com.example.data.database.AppDatabase;
import com.example.data.entity.Car;
import com.example.data.entity.Driver;
import com.example.data.entity.Owner;
import com.example.model.CarWithOwner;
import com.example.model.OwnerWithCarCount;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class TravelRepository {

    private final DriverDao driverDao;
    private final OwnerDao ownerDao;
    private final CarDao carDao;
    private final AppDatabase database;
    private final ExecutorService executorService;
    private final Handler mainHandler;

    public TravelRepository(Application application) {
        this.database = AppDatabase.getInstance(application);
        this.driverDao = database.driverDao();
        this.ownerDao = database.ownerDao();
        this.carDao = database.carDao();
        this.executorService = Executors.newFixedThreadPool(4);
        this.mainHandler = new Handler(Looper.getMainLooper());
    }

    private <T> void postResult(Callback<T> callback, T result) {
        if (callback != null) {
            mainHandler.post(() -> callback.onResult(result));
        }
    }

    private <T> void postError(Callback<T> callback, Throwable t) {
        if (callback != null) {
            mainHandler.post(() -> callback.onError(t));
        }
    }

    // ==========================================
    // Counts
    // ==========================================

    public LiveData<Integer> getTotalDriverCount() {
        return driverDao.getDriverCount();
    }

    public LiveData<Integer> getTotalCarCount() {
        return carDao.getCarCount();
    }

    public LiveData<Integer> getTotalOwnerCount() {
        return ownerDao.getOwnerCount();
    }

    // ==========================================
    // Drivers
    // ==========================================

    public LiveData<List<Driver>> getAllDrivers() {
        return driverDao.getAllDrivers();
    }

    public LiveData<List<Driver>> searchDrivers(String query) {
        return driverDao.searchDrivers(query);
    }

    public void getAllDriversSync(Callback<List<Driver>> callback) {
        executorService.execute(() -> {
            try {
                List<Driver> drivers = driverDao.getAllDriversSync();
                postResult(callback, drivers);
            } catch (Throwable t) {
                postError(callback, t);
            }
        });
    }

    public void searchDriversSync(String query, Callback<List<Driver>> callback) {
        executorService.execute(() -> {
            try {
                List<Driver> drivers = driverDao.searchDriversSync(query);
                postResult(callback, drivers);
            } catch (Throwable t) {
                postError(callback, t);
            }
        });
    }

    public void insertDriver(Driver driver, Callback<Long> callback) {
        executorService.execute(() -> {
            try {
                long id = driverDao.insert(driver);
                postResult(callback, id);
            } catch (Throwable t) {
                postError(callback, t);
            }
        });
    }

    public void updateDriver(Driver driver, Callback<Boolean> callback) {
        executorService.execute(() -> {
            try {
                int count = driverDao.update(driver);
                postResult(callback, count > 0);
            } catch (Throwable t) {
                postError(callback, t);
            }
        });
    }

    public void deleteDriver(Driver driver, Callback<Boolean> callback) {
        executorService.execute(() -> {
            try {
                int count = driverDao.delete(driver);
                postResult(callback, count > 0);
            } catch (Throwable t) {
                postError(callback, t);
            }
        });
    }

    public void checkDriverDuplicatePhone(String phone, Callback<Driver> callback) {
        executorService.execute(() -> {
            try {
                Driver duplicate = driverDao.findByPhone(phone);
                postResult(callback, duplicate);
            } catch (Throwable t) {
                postError(callback, t);
            }
        });
    }

    // ==========================================
    // Cars
    // ==========================================

    public LiveData<List<CarWithOwner>> getAllCarsWithOwner() {
        return carDao.getAllCarsWithOwner();
    }

    public LiveData<List<CarWithOwner>> searchCarsWithOwner(String query) {
        return carDao.searchCarsWithOwner(query);
    }

    public void getAllCarsWithOwnerSync(Callback<List<CarWithOwner>> callback) {
        executorService.execute(() -> {
            try {
                List<CarWithOwner> cars = carDao.getAllCarsWithOwnerSync();
                postResult(callback, cars);
            } catch (Throwable t) {
                postError(callback, t);
            }
        });
    }

    public void searchCarsWithOwnerSync(String query, Callback<List<CarWithOwner>> callback) {
        executorService.execute(() -> {
            try {
                List<CarWithOwner> cars = carDao.searchCarsWithOwnerSync(query);
                postResult(callback, cars);
            } catch (Throwable t) {
                postError(callback, t);
            }
        });
    }

    public void insertCar(Car car, Callback<Long> callback) {
        executorService.execute(() -> {
            try {
                long id = carDao.insert(car);
                postResult(callback, id);
            } catch (Throwable t) {
                postError(callback, t);
            }
        });
    }

    public void insertCarWithNewOwner(Car car, Owner owner, Callback<Long> callback) {
        executorService.execute(() -> {
            try {
                long carId = database.insertCarWithNewOwner(car, owner);
                postResult(callback, carId);
            } catch (Throwable t) {
                postError(callback, t);
            }
        });
    }

    public void updateCar(Car car, Callback<Boolean> callback) {
        executorService.execute(() -> {
            try {
                int count = carDao.update(car);
                postResult(callback, count > 0);
            } catch (Throwable t) {
                postError(callback, t);
            }
        });
    }

    public void deleteCar(Car car, Callback<Boolean> callback) {
        executorService.execute(() -> {
            try {
                int count = carDao.delete(car);
                postResult(callback, count > 0);
            } catch (Throwable t) {
                postError(callback, t);
            }
        });
    }

    public void checkCarDuplicate(String carName, int modelYear, String location, Callback<Car> callback) {
        executorService.execute(() -> {
            try {
                Car duplicate = carDao.findDuplicateCar(carName, modelYear, location);
                postResult(callback, duplicate);
            } catch (Throwable t) {
                postError(callback, t);
            }
        });
    }

    // ==========================================
    // Owners
    // ==========================================

    public LiveData<List<OwnerWithCarCount>> getAllOwnersWithCarCount() {
        return ownerDao.getAllOwnersWithCarCount();
    }

    public LiveData<List<OwnerWithCarCount>> searchOwnersWithCarCount(String query) {
        return ownerDao.searchOwnersWithCarCount(query);
    }

    public void getAllOwnersWithCarCountSync(Callback<List<OwnerWithCarCount>> callback) {
        executorService.execute(() -> {
            try {
                List<OwnerWithCarCount> owners = ownerDao.getAllOwnersWithCarCountSync();
                postResult(callback, owners);
            } catch (Throwable t) {
                postError(callback, t);
            }
        });
    }

    public void searchOwnersWithCarCountSync(String query, Callback<List<OwnerWithCarCount>> callback) {
        executorService.execute(() -> {
            try {
                List<OwnerWithCarCount> owners = ownerDao.searchOwnersWithCarCountSync(query);
                postResult(callback, owners);
            } catch (Throwable t) {
                postError(callback, t);
            }
        });
    }

    public void getAllOwnersSync(Callback<List<Owner>> callback) {
        executorService.execute(() -> {
            try {
                List<Owner> owners = ownerDao.getAllOwnersSync();
                postResult(callback, owners);
            } catch (Throwable t) {
                postError(callback, t);
            }
        });
    }

    public void insertOwner(Owner owner, Callback<Long> callback) {
        executorService.execute(() -> {
            try {
                long id = ownerDao.insert(owner);
                postResult(callback, id);
            } catch (Throwable t) {
                postError(callback, t);
            }
        });
    }

    public void updateOwner(Owner owner, Callback<Boolean> callback) {
        executorService.execute(() -> {
            try {
                int count = ownerDao.update(owner);
                postResult(callback, count > 0);
            } catch (Throwable t) {
                postError(callback, t);
            }
        });
    }

    public void deleteOwnerDirect(long ownerId, Callback<Boolean> callback) {
        executorService.execute(() -> {
            try {
                int count = ownerDao.deleteById(ownerId);
                postResult(callback, count > 0);
            } catch (Throwable t) {
                postError(callback, t);
            }
        });
    }

    public void unlinkCarsAndDeleteOwner(long ownerId, Callback<Boolean> callback) {
        executorService.execute(() -> {
            try {
                database.unlinkCarsAndDeleteOwner(ownerId);
                postResult(callback, true);
            } catch (Throwable t) {
                postError(callback, t);
            }
        });
    }

    public void reassignCarsAndDeleteOwner(long oldOwnerId, long newOwnerId, Callback<Boolean> callback) {
        executorService.execute(() -> {
            try {
                database.reassignCarsAndDeleteOwner(oldOwnerId, newOwnerId);
                postResult(callback, true);
            } catch (Throwable t) {
                postError(callback, t);
            }
        });
    }

    public void checkOwnerDuplicatePhone(String phone, Callback<Owner> callback) {
        executorService.execute(() -> {
            try {
                Owner duplicate = ownerDao.findByPhone(phone);
                postResult(callback, duplicate);
            } catch (Throwable t) {
                postError(callback, t);
            }
        });
    }

    public void getCarsForOwner(long ownerId, Callback<List<Car>> callback) {
        executorService.execute(() -> {
            try {
                List<Car> cars = ownerDao.getCarsForOwner(ownerId);
                postResult(callback, cars);
            } catch (Throwable t) {
                postError(callback, t);
            }
        });
    }

    // ==========================================
    // Admin Actions
    // ==========================================

    public void forceResetAllData(Callback<Boolean> callback) {
        executorService.execute(() -> {
            try {
                database.forceResetAllData();
                postResult(callback, true);
            } catch (Throwable t) {
                postError(callback, t);
            }
        });
    }

    public void forceDeleteAllDrivers(Callback<Boolean> callback) {
        executorService.execute(() -> {
            try {
                database.forceDeleteAllDrivers();
                postResult(callback, true);
            } catch (Throwable t) {
                postError(callback, t);
            }
        });
    }

    public void forceDeleteAllCars(Callback<Boolean> callback) {
        executorService.execute(() -> {
            try {
                database.forceDeleteAllCars();
                postResult(callback, true);
            } catch (Throwable t) {
                postError(callback, t);
            }
        });
    }

    public void forceDeleteAllOwnersAndCars(Callback<Boolean> callback) {
        executorService.execute(() -> {
            try {
                database.forceDeleteAllOwnersAndCars();
                postResult(callback, true);
            } catch (Throwable t) {
                postError(callback, t);
            }
        });
    }

    public void saveOwnerAndCars(Owner owner, List<Car> cars, List<Long> removedCarIds, Callback<Long> callback) {
        executorService.execute(() -> {
            try {
                long ownerId = database.saveOwnerAndCars(owner, cars, removedCarIds);
                postResult(callback, ownerId);
            } catch (Throwable t) {
                postError(callback, t);
            }
        });
    }

    public void getCarsByOwnerIdSync(long ownerId, Callback<List<Car>> callback) {
        executorService.execute(() -> {
            try {
                List<Car> cars = carDao.getCarsByOwnerIdSync(ownerId);
                postResult(callback, cars);
            } catch (Throwable t) {
                postError(callback, t);
            }
        });
    }

    public void getOwnerById(long ownerId, Callback<Owner> callback) {
        executorService.execute(() -> {
            try {
                Owner owner = ownerDao.getOwnerById(ownerId);
                postResult(callback, owner);
            } catch (Throwable t) {
                postError(callback, t);
            }
        });
    }

    public void checkVehicleRegistrationNumberDuplicate(String regNum, long excludeCarId, Callback<Car> callback) {
        executorService.execute(() -> {
            try {
                Car duplicate;
                if (excludeCarId > 0) {
                    duplicate = carDao.findByVehicleRegistrationNumberExcludingCarId(regNum, excludeCarId);
                } else {
                    duplicate = carDao.findByVehicleRegistrationNumber(regNum);
                }
                postResult(callback, duplicate);
            } catch (Throwable t) {
                postError(callback, t);
            }
        });
    }
}
