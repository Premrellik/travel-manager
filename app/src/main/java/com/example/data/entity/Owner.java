package com.example.data.entity;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
    tableName = "Owner",
    indices = {@Index(value = {"phoneNumber"})}
)
public class Owner {
    @PrimaryKey(autoGenerate = true)
    private long ownerId;

    @NonNull
    private String ownerName;

    @NonNull
    private String phoneNumber;

    @Nullable
    private Integer age;

    @NonNull
    private String location;

    private long createdAt;

    private long updatedAt;

    public Owner(@NonNull String ownerName, @NonNull String phoneNumber, @Nullable Integer age, @NonNull String location, long createdAt, long updatedAt) {
        this.ownerName = ownerName;
        this.phoneNumber = phoneNumber;
        this.age = age;
        this.location = location;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(long ownerId) {
        this.ownerId = ownerId;
    }

    @NonNull
    public String getOwnerName() {
        return ownerName;
    }

    public void setOwnerName(@NonNull String ownerName) {
        this.ownerName = ownerName;
    }

    @NonNull
    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(@NonNull String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    @Nullable
    public Integer getAge() {
        return age;
    }

    public void setAge(@Nullable Integer age) {
        this.age = age;
    }

    @NonNull
    public String getLocation() {
        return location;
    }

    public void setLocation(@NonNull String location) {
        this.location = location;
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
