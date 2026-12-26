package com.example.data.database;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.Transaction;
import com.example.data.dao.CarDao;
import com.example.data.dao.DriverDao;
import com.example.data.dao.OwnerDao;
import com.example.data.entity.Car;
import com.example.data.entity.Driver;
import com.example.data.entity.Owner;

@Database(entities = {Driver.class, Owner.class, Car.class}, version = 3, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    private static final String DATABASE_NAME = "travel_business_db";
    private static volatile AppDatabase INSTANCE;

    public abstract DriverDao driverDao();
    public abstract OwnerDao ownerDao();
    public abstract CarDao carDao();

    public static AppDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                            context.getApplicationContext(),
                            AppDatabase.class,
                            DATABASE_NAME
                    )
                    .fallbackToDestructiveMigration()
                    .build();
                }
            }
        }
        return INSTANCE;
    }

    /**
     * Atomically saves an Owner and all associated Cars in one database transaction.
     */
    @Transaction
    public long saveOwnerAndCars(Owner owner, java.util.List<Car> cars, java.util.List<Long> removedCarIds) {
        long ownerId;
        if (owner.getOwnerId() > 0) {
            ownerDao().update(owner);
            ownerId = owner.getOwnerId();
        } else {
            ownerId = ownerDao().insert(owner);
            owner.setOwnerId(ownerId);
        }

        if (removedCarIds != null && !removedCarIds.isEmpty()) {
            carDao().deleteCarsByIds(removedCarIds);
        }

        if (cars != null) {
            for (Car car : cars) {
                car.setOwnerId(ownerId);
                if (car.getCarId() > 0) {
                    carDao().update(car);
                } else {
                    long carId = carDao().insert(car);
                    car.setCarId(carId);
                }
            }
        }
        return ownerId;
    }

    /**
     * Atomically inserts a new owner and links the newly created car.
     */
    @Transaction
    public long insertCarWithNewOwner(Car car, Owner owner) {
        long ownerId = ownerDao().insert(owner);
        car.setOwnerId(ownerId);
        return carDao().insert(car);
    }

    /**
     * Atomically unlinks all cars referencing an owner and then deletes the owner.
     */
    @Transaction
    public void unlinkCarsAndDeleteOwner(long ownerId) {
        carDao().unlinkCarsFromOwner(ownerId, System.currentTimeMillis());
        ownerDao().deleteById(ownerId);
    }

    /**
     * Atomically reassigns all cars from an old owner to a new owner and then deletes the old owner.
     */
    @Transaction
    public void reassignCarsAndDeleteOwner(long oldOwnerId, long newOwnerId) {
        carDao().reassignCarsToOwner(oldOwnerId, newOwnerId, System.currentTimeMillis());
        ownerDao().deleteById(oldOwnerId);
    }

    /**
     * Atomically force deletes all records across all tables (Car, Driver, Owner)
     * and resets the sqlite_sequence primary key auto-increment counter back to default (1).
     */
    @Transaction
    public void forceResetAllData() {
        carDao().deleteAllCars();
        driverDao().deleteAllDrivers();
        ownerDao().deleteAllOwners();
        getOpenHelper().getWritableDatabase().execSQL("DELETE FROM sqlite_sequence;");
    }

    /**
     * Atomically force deletes all driver records and resets driver primary key sequence.
     */
    @Transaction
    public void forceDeleteAllDrivers() {
        driverDao().deleteAllDrivers();
        getOpenHelper().getWritableDatabase().execSQL("DELETE FROM sqlite_sequence WHERE name = 'Driver';");
    }

    /**
     * Atomically force deletes all car records and resets car primary key sequence.
     */
    @Transaction
    public void forceDeleteAllCars() {
        carDao().deleteAllCars();
        getOpenHelper().getWritableDatabase().execSQL("DELETE FROM sqlite_sequence WHERE name = 'Car';");
    }

    /**
     * Atomically force deletes all owner records and linked cars, resetting their sequence counters.
     */
    @Transaction
    public void forceDeleteAllOwnersAndCars() {
        carDao().deleteAllCars();
        ownerDao().deleteAllOwners();
        getOpenHelper().getWritableDatabase().execSQL("DELETE FROM sqlite_sequence WHERE name IN ('Car', 'Owner');");
    }
}
