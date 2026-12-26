package com.example.model;

import androidx.annotation.Nullable;
import androidx.room.Embedded;
import com.example.data.entity.Car;

public class CarWithOwner {
    @Embedded
    private Car car;

    @Nullable
    private String ownerName;

    public Car getCar() {
        return car;
    }

    public void setCar(Car car) {
        this.car = car;
    }

    @Nullable
    public String getOwnerName() {
        return ownerName;
    }

    public void setOwnerName(@Nullable String ownerName) {
        this.ownerName = ownerName;
    }
}
