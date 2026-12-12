package com.carpool.carpool.dto.vehicle;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class VehicleRequest {

    @NotBlank(message = "Registration number is required")
    @Pattern(regexp = "^$|^[A-Za-z0-9][A-Za-z0-9 -]{3,19}$",
             message = "Enter a valid registration number (4-20 letters, numbers, spaces or hyphens)")
    private String vehicleNumber;

    @NotBlank(message = "Vehicle model is required")
    @Size(max = 100, message = "Model must be at most 100 characters")
    private String vehicleModel;

    @NotBlank(message = "Select a vehicle type")
    @Pattern(regexp = "^$|^(Sedan|Hatchback|SUV|MUV|Other)$", message = "Select a valid vehicle type")
    private String vehicleType;

    @NotNull(message = "Seating capacity is required")
    @Min(value = 1, message = "Seating capacity must be at least 1")
    @Max(value = 20, message = "Seating capacity must be at most 20")
    private Integer seatingCapacity;

    public String getVehicleNumber() { return vehicleNumber; }
    public void setVehicleNumber(String vehicleNumber) { this.vehicleNumber = vehicleNumber; }
    public String getVehicleModel() { return vehicleModel; }
    public void setVehicleModel(String vehicleModel) { this.vehicleModel = vehicleModel; }
    public String getVehicleType() { return vehicleType; }
    public void setVehicleType(String vehicleType) { this.vehicleType = vehicleType; }
    public Integer getSeatingCapacity() { return seatingCapacity; }
    public void setSeatingCapacity(Integer seatingCapacity) { this.seatingCapacity = seatingCapacity; }
}