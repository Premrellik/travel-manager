package com.example.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import com.example.data.entity.Car;
import com.example.model.CarWithOwner;
import java.util.List;

@Dao
public interface CarDao {
    @Insert
    long insert(Car car);

    @Update
    int update(Car car);

    @Delete
    int delete(Car car);

    @Query("DELETE FROM Car WHERE carId = :carId")
    int deleteById(long carId);

    @Query("DELETE FROM Car WHERE carId IN (:carIds)")
    int deleteCarsByIds(List<Long> carIds);

    @Query("DELETE FROM Car")
    int deleteAllCars();

    @Query("SELECT * FROM Car WHERE UPPER(TRIM(vehicleRegistrationNumber)) = UPPER(TRIM(:regNum)) LIMIT 1")
    Car findByVehicleRegistrationNumber(String regNum);

    @Query("SELECT * FROM Car WHERE UPPER(TRIM(vehicleRegistrationNumber)) = UPPER(TRIM(:regNum)) AND carId != :excludeCarId LIMIT 1")
    Car findByVehicleRegistrationNumberExcludingCarId(String regNum, long excludeCarId);

    @Query("SELECT * FROM Car WHERE ownerId = :ownerId ORDER BY carId ASC")
    List<Car> getCarsByOwnerIdSync(long ownerId);

    @Query("SELECT COUNT(*) FROM Car")
    LiveData<Integer> getCarCount();

    @Query("SELECT Car.*, Owner.ownerName AS ownerName " +
           "FROM Car " +
           "LEFT JOIN Owner ON Car.ownerId = Owner.ownerId " +
           "ORDER BY Car.updatedAt DESC")
    LiveData<List<CarWithOwner>> getAllCarsWithOwner();

    @Query("SELECT Car.*, Owner.ownerName AS ownerName " +
           "FROM Car " +
           "LEFT JOIN Owner ON Car.ownerId = Owner.ownerId " +
           "WHERE Car.carName LIKE '%' || :query || '%' OR " +
           "Car.location LIKE '%' || :query || '%' OR " +
           "CAST(Car.modelYear AS TEXT) LIKE '%' || :query || '%' OR " +
           "(Owner.ownerName IS NOT NULL AND Owner.ownerName LIKE '%' || :query || '%') " +
           "ORDER BY Car.updatedAt DESC")
    LiveData<List<CarWithOwner>> searchCarsWithOwner(String query);

    @Query("SELECT Car.*, Owner.ownerName AS ownerName " +
           "FROM Car " +
           "LEFT JOIN Owner ON Car.ownerId = Owner.ownerId " +
           "ORDER BY Car.updatedAt DESC")
    List<CarWithOwner> getAllCarsWithOwnerSync();

    @Query("SELECT Car.*, Owner.ownerName AS ownerName " +
           "FROM Car " +
           "LEFT JOIN Owner ON Car.ownerId = Owner.ownerId " +
           "WHERE Car.carName LIKE '%' || :query || '%' OR " +
           "Car.location LIKE '%' || :query || '%' OR " +
           "CAST(Car.modelYear AS TEXT) LIKE '%' || :query || '%' OR " +
           "(Owner.ownerName IS NOT NULL AND Owner.ownerName LIKE '%' || :query || '%') " +
           "ORDER BY Car.updatedAt DESC")
    List<CarWithOwner> searchCarsWithOwnerSync(String query);

    @Query("SELECT * FROM Car WHERE carName = :carName AND modelYear = :modelYear AND location = :location LIMIT 1")
    Car findDuplicateCar(String carName, int modelYear, String location);

    @Query("SELECT * FROM Car WHERE carId = :id LIMIT 1")
    Car getCarById(long id);

    @Query("UPDATE Car SET ownerId = NULL, updatedAt = :updatedAt WHERE ownerId = :ownerId")
    int unlinkCarsFromOwner(long ownerId, long updatedAt);

    @Query("UPDATE Car SET ownerId = :newOwnerId, updatedAt = :updatedAt WHERE ownerId = :oldOwnerId")
    int reassignCarsToOwner(long oldOwnerId, long newOwnerId, long updatedAt);
}
