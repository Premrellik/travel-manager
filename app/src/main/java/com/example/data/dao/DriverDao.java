package com.example.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import com.example.data.entity.Driver;
import java.util.List;

@Dao
public interface DriverDao {
    @Insert
    long insert(Driver driver);

    @Update
    int update(Driver driver);

    @Delete
    int delete(Driver driver);

    @Query("DELETE FROM Driver WHERE driverId = :driverId")
    int deleteById(long driverId);

    @Query("DELETE FROM Driver")
    int deleteAllDrivers();

    @Query("SELECT COUNT(*) FROM Driver")
    LiveData<Integer> getDriverCount();

    @Query("SELECT * FROM Driver ORDER BY updatedAt DESC")
    LiveData<List<Driver>> getAllDrivers();

    @Query("SELECT * FROM Driver WHERE " +
           "name LIKE '%' || :query || '%' OR " +
           "location LIKE '%' || :query || '%' OR " +
           "phoneNumber LIKE '%' || :query || '%' OR " +
           "CAST(age AS TEXT) LIKE '%' || :query || '%' OR " +
           "CAST(experience AS TEXT) LIKE '%' || :query || '%' " +
           "ORDER BY updatedAt DESC")
    LiveData<List<Driver>> searchDrivers(String query);

    @Query("SELECT * FROM Driver ORDER BY updatedAt DESC")
    List<Driver> getAllDriversSync();

    @Query("SELECT * FROM Driver WHERE " +
           "name LIKE '%' || :query || '%' OR " +
           "location LIKE '%' || :query || '%' OR " +
           "phoneNumber LIKE '%' || :query || '%' OR " +
           "CAST(age AS TEXT) LIKE '%' || :query || '%' OR " +
           "CAST(experience AS TEXT) LIKE '%' || :query || '%' " +
           "ORDER BY updatedAt DESC")
    List<Driver> searchDriversSync(String query);

    @Query("SELECT * FROM Driver WHERE phoneNumber = :phone LIMIT 1")
    Driver findByPhone(String phone);

    @Query("SELECT * FROM Driver WHERE driverId = :id LIMIT 1")
    Driver getDriverById(long id);
}
