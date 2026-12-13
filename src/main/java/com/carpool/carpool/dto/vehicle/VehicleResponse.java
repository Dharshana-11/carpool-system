package com.carpool.carpool.dto.vehicle;

public class VehicleResponse {

    private final Long vehicleId;
    private final String vehicleNumber;
    private final String vehicleModel;
    private final String vehicleType;
    private final Integer seatingCapacity;

    public VehicleResponse(Long vehicleId, String vehicleNumber, String vehicleModel,
                           String vehicleType, Integer seatingCapacity) {
        this.vehicleId = vehicleId;
        this.vehicleNumber = vehicleNumber;
        this.vehicleModel = vehicleModel;
        this.vehicleType = vehicleType;
        this.seatingCapacity = seatingCapacity;
    }

    public Long getVehicleId() { return vehicleId; }
    public String getVehicleNumber() { return vehicleNumber; }
    public String getVehicleModel() { return vehicleModel; }
    public String getVehicleType() { return vehicleType; }
    public Integer getSeatingCapacity() { return seatingCapacity; }
}