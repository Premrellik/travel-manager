package com.example.model;

public class CarFormItem {

    private long carId; // 0 if new, >0 if existing
    private String vehicleRegistrationNumber;
    private String carName;
    private String modelYearStr;
    private String location;

    // Error messages
    private String regNumError;
    private String carNameError;
    private String modelYearError;
    private String locationError;

    public CarFormItem() {
        this.carId = 0;
        this.vehicleRegistrationNumber = "";
        this.carName = "";
        this.modelYearStr = "";
        this.location = "";
    }

    public CarFormItem(long carId, String vehicleRegistrationNumber, String carName, String modelYearStr, String location) {
        this.carId = carId;
        this.vehicleRegistrationNumber = vehicleRegistrationNumber != null ? vehicleRegistrationNumber : "";
        this.carName = carName != null ? carName : "";
        this.modelYearStr = modelYearStr != null ? modelYearStr : "";
        this.location = location != null ? location : "";
    }

    public long getCarId() {
        return carId;
    }

    public void setCarId(long carId) {
        this.carId = carId;
    }

    public String getVehicleRegistrationNumber() {
        return vehicleRegistrationNumber;
    }

    public void setVehicleRegistrationNumber(String vehicleRegistrationNumber) {
        this.vehicleRegistrationNumber = vehicleRegistrationNumber != null ? vehicleRegistrationNumber : "";
    }

    public String getCarName() {
        return carName;
    }

    public void setCarName(String carName) {
        this.carName = carName != null ? carName : "";
    }

    public String getModelYearStr() {
        return modelYearStr;
    }

    public void setModelYearStr(String modelYearStr) {
        this.modelYearStr = modelYearStr != null ? modelYearStr : "";
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location != null ? location : "";
    }

    public String getRegNumError() {
        return regNumError;
    }

    public void setRegNumError(String regNumError) {
        this.regNumError = regNumError;
    }

    public String getCarNameError() {
        return carNameError;
    }

    public void setCarNameError(String carNameError) {
        this.carNameError = carNameError;
    }

    public String getModelYearError() {
        return modelYearError;
    }

    public void setModelYearError(String modelYearError) {
        this.modelYearError = modelYearError;
    }

    public String getLocationError() {
        return locationError;
    }

    public void setLocationError(String locationError) {
        this.locationError = locationError;
    }

    public void clearErrors() {
        this.regNumError = null;
        this.carNameError = null;
        this.modelYearError = null;
        this.locationError = null;
    }
}
