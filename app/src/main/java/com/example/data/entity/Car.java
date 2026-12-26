package com.example.data.entity;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
    tableName = "Car",
    foreignKeys = @ForeignKey(
        entity = Owner.class,
        parentColumns = "ownerId",
        childColumns = "ownerId",
        onDelete = ForeignKey.CASCADE
    ),
    indices = {
        @Index(value = {"ownerId"}),
        @Index(value = {"vehicleRegistrationNumber"}, unique = true)
    }
)
public class Car {
    @PrimaryKey(autoGenerate = true)
    private long carId;

    @NonNull
    private String vehicleRegistrationNumber;

    @NonNull
    private String carName;

    private int modelYear;

    @NonNull
    private String location;

    @Nullable
    private Long ownerId;

    private long createdAt;

    private long updatedAt;

    public Car(@NonNull String vehicleRegistrationNumber, @NonNull String carName, int modelYear, @NonNull String location, @Nullable Long ownerId, long createdAt, long updatedAt) {
        this.vehicleRegistrationNumber = vehicleRegistrationNumber;
        this.carName = carName;
        this.modelYear = modelYear;
        this.location = location;
        this.ownerId = ownerId;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public long getCarId() {
        return carId;
    }

    public void setCarId(long carId) {
        this.carId = carId;
    }

    @NonNull
    public String getVehicleRegistrationNumber() {
        return vehicleRegistrationNumber;
    }

    public void setVehicleRegistrationNumber(@NonNull String vehicleRegistrationNumber) {
        this.vehicleRegistrationNumber = vehicleRegistrationNumber;
    }

    @NonNull
    public String getCarName() {
        return carName;
    }

    public void setCarName(@NonNull String carName) {
        this.carName = carName;
    }

    public int getModelYear() {
        return modelYear;
    }

    public void setModelYear(int modelYear) {
        this.modelYear = modelYear;
    }

    @NonNull
    public String getLocation() {
        return location;
    }

    public void setLocation(@NonNull String location) {
        this.location = location;
    }

    @Nullable
    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(@Nullable Long ownerId) {
        this.ownerId = ownerId;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }

    public long getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(long updatedAt) {
        this.updatedAt = updatedAt;
    }
}
