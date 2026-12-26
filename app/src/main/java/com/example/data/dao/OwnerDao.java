package com.example.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import com.example.data.entity.Car;
import com.example.data.entity.Owner;
import com.example.model.OwnerWithCarCount;
import java.util.List;

@Dao
public interface OwnerDao {
    @Insert
    long insert(Owner owner);

    @Update
    int update(Owner owner);

    @Delete
    int delete(Owner owner);

    @Query("DELETE FROM Owner WHERE ownerId = :ownerId")
    int deleteById(long ownerId);

    @Query("DELETE FROM Owner")
    int deleteAllOwners();

    @Query("SELECT COUNT(*) FROM Owner")
    LiveData<Integer> getOwnerCount();

    @Query("SELECT Owner.*, COUNT(Car.carId) AS carCount " +
           "FROM Owner " +
           "LEFT JOIN Car ON Owner.ownerId = Car.ownerId " +
           "GROUP BY Owner.ownerId " +
           "ORDER BY Owner.updatedAt DESC")
    LiveData<List<OwnerWithCarCount>> getAllOwnersWithCarCount();

    @Query("SELECT * FROM Owner ORDER BY ownerName ASC")
    List<Owner> getAllOwnersSync();

    @Query("SELECT Owner.*, COUNT(Car.carId) AS carCount " +
           "FROM Owner " +
           "LEFT JOIN Car ON Owner.ownerId = Car.ownerId " +
           "WHERE Owner.ownerName LIKE '%' || :query || '%' OR " +
           "Owner.phoneNumber LIKE '%' || :query || '%' OR " +
           "Owner.location LIKE '%' || :query || '%' OR " +
           "(Owner.age IS NOT NULL AND CAST(Owner.age AS TEXT) LIKE '%' || :query || '%') " +
           "GROUP BY Owner.ownerId " +
           "ORDER BY Owner.updatedAt DESC")
    LiveData<List<OwnerWithCarCount>> searchOwnersWithCarCount(String query);

    @Query("SELECT Owner.*, COUNT(Car.carId) AS carCount " +
           "FROM Owner " +
           "LEFT JOIN Car ON Owner.ownerId = Car.ownerId " +
           "GROUP BY Owner.ownerId " +
           "ORDER BY Owner.updatedAt DESC")
    List<OwnerWithCarCount> getAllOwnersWithCarCountSync();

    @Query("SELECT Owner.*, COUNT(Car.carId) AS carCount " +
           "FROM Owner " +
           "LEFT JOIN Car ON Owner.ownerId = Car.ownerId " +
           "WHERE Owner.ownerName LIKE '%' || :query || '%' OR " +
           "Owner.phoneNumber LIKE '%' || :query || '%' OR " +
           "Owner.location LIKE '%' || :query || '%' OR " +
           "(Owner.age IS NOT NULL AND CAST(Owner.age AS TEXT) LIKE '%' || :query || '%') " +
           "GROUP BY Owner.ownerId " +
           "ORDER BY Owner.updatedAt DESC")
    List<OwnerWithCarCount> searchOwnersWithCarCountSync(String query);

    @Query("SELECT * FROM Owner WHERE phoneNumber = :phone LIMIT 1")
    Owner findByPhone(String phone);

    @Query("SELECT * FROM Owner WHERE ownerId = :id LIMIT 1")
    Owner getOwnerById(long id);

    @Query("SELECT * FROM Car WHERE ownerId = :ownerId")
    List<Car> getCarsForOwner(long ownerId);
}
