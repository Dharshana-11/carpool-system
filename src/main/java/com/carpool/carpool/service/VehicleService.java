package com.carpool.carpool.service;

import com.carpool.carpool.dto.vehicle.VehicleRequest;
import com.carpool.carpool.dto.vehicle.VehicleResponse;
import com.carpool.carpool.entity.User;
import com.carpool.carpool.entity.Vehicle;
import com.carpool.carpool.exception.BusinessRuleException;
import com.carpool.carpool.exception.DuplicateResourceException;
import com.carpool.carpool.exception.ResourceNotFoundException;
import com.carpool.carpool.repository.RideRepository;
import com.carpool.carpool.repository.UserRepository;
import com.carpool.carpool.repository.VehicleRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
public class VehicleService {

    public static final List<String> VEHICLE_TYPES = List.of("Sedan", "Hatchback", "SUV", "MUV", "Other");

    private final VehicleRepository vehicleRepository;
    private final UserRepository userRepository;
    private final RideRepository rideRepository;

    public VehicleService(VehicleRepository vehicleRepository, UserRepository userRepository,
                          RideRepository rideRepository) {
        this.vehicleRepository = vehicleRepository;
        this.userRepository = userRepository;
        this.rideRepository = rideRepository;
    }

    @Transactional
    public VehicleResponse addVehicle(Long ownerId, VehicleRequest request) {
        User owner = userRepository.findById(ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        String number = normalizeNumber(request.getVehicleNumber());

        if (vehicleRepository.existsByVehicleNumber(number)) {
            throw new DuplicateResourceException("vehicleNumber", "This registration number is already registered");
        }

        Vehicle vehicle = new Vehicle();
        vehicle.setOwner(owner);   // owner comes from the session, never from the form
        copyFields(vehicle, request, number);

        try {
            return toResponse(vehicleRepository.saveAndFlush(vehicle));
        } catch (DataIntegrityViolationException ex) {
            throw new DuplicateResourceException("vehicleNumber", "This registration number is already registered");
        }
    }

    @Transactional(readOnly = true)
    public List<VehicleResponse> getVehiclesByOwner(Long ownerId) {
        return vehicleRepository.findByOwnerUserIdOrderByVehicleIdDesc(ownerId)
                .stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public VehicleRequest getVehicleForEdit(Long vehicleId, Long ownerId) {
        Vehicle v = findOwned(vehicleId, ownerId);
        VehicleRequest form = new VehicleRequest();
        form.setVehicleNumber(v.getVehicleNumber());
        form.setVehicleModel(v.getVehicleModel());
        form.setVehicleType(v.getVehicleType());
        form.setSeatingCapacity(v.getSeatingCapacity());
        return form;
    }

    @Transactional
    public void updateVehicle(Long vehicleId, Long ownerId, VehicleRequest request) {
        Vehicle vehicle = findOwned(vehicleId, ownerId);
        String number = normalizeNumber(request.getVehicleNumber());

        if (vehicleRepository.existsByVehicleNumberAndVehicleIdNot(number, vehicleId)) {
            throw new DuplicateResourceException("vehicleNumber", "This registration number is already registered");
        }
        if (rideRepository.existsByVehicleVehicleIdAndStatusAndTotalSeatsGreaterThan(
                vehicleId, "ACTIVE", request.getSeatingCapacity())) {
            throw new BusinessRuleException("seatingCapacity",
                    "An active ride uses more seats than this. Edit or cancel that ride first.");
        }

        copyFields(vehicle, request, number);
        try {
            vehicleRepository.saveAndFlush(vehicle);
        } catch (DataIntegrityViolationException ex) {
            throw new DuplicateResourceException("vehicleNumber", "This registration number is already registered");
        }
    }

    @Transactional
    public void deleteVehicle(Long vehicleId, Long ownerId) {
        Vehicle vehicle = findOwned(vehicleId, ownerId);
        if (rideRepository.existsByVehicleVehicleId(vehicleId)) {
            throw new BusinessRuleException(null,
                    "This vehicle is used by one or more rides and cannot be deleted.");
        }
        vehicleRepository.delete(vehicle);
    }

    // ---- helpers ----

    private Vehicle findOwned(Long vehicleId, Long ownerId) {
        return vehicleRepository.findByVehicleIdAndOwnerUserId(vehicleId, ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found"));
    }

    private void copyFields(Vehicle vehicle, VehicleRequest request, String number) {
        vehicle.setVehicleNumber(number);
        vehicle.setVehicleModel(request.getVehicleModel().trim());
        vehicle.setVehicleType(request.getVehicleType());
        vehicle.setSeatingCapacity(request.getSeatingCapacity());
    }

    private String normalizeNumber(String raw) {
        return raw.trim().replaceAll("\\s+", " ").toUpperCase(Locale.ROOT);
    }

    private VehicleResponse toResponse(Vehicle v) {
        return new VehicleResponse(v.getVehicleId(), v.getVehicleNumber(), v.getVehicleModel(),
                v.getVehicleType(), v.getSeatingCapacity());
    }
}