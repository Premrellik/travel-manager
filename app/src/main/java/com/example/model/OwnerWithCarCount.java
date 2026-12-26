package com.example.model;

import androidx.room.Embedded;
import com.example.data.entity.Owner;

public class OwnerWithCarCount {
    @Embedded
    private Owner owner;

    private int carCount;

    public Owner getOwner() {
        return owner;
    }

    public void setOwner(Owner owner) {
        this.owner = owner;
    }

    public int getCarCount() {
        return carCount;
    }

    public void setCarCount(int carCount) {
        this.carCount = carCount;
    }
}
