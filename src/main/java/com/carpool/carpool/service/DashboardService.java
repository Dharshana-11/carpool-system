package com.carpool.carpool.service;

import com.carpool.carpool.dto.ride.DashboardResponse;
import com.carpool.carpool.dto.ride.RideResponse;
import com.carpool.carpool.entity.User;
import com.carpool.carpool.exception.ResourceNotFoundException;
import com.carpool.carpool.repository.RideRepository;
import com.carpool.carpool.repository.UserRepository;
import com.carpool.carpool.repository.VehicleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DashboardService {

    private final UserRepository userRepository;
    private final VehicleRepository vehicleRepository;
    private final RideRepository rideRepository;
    private final RideService rideService;

    public DashboardService(UserRepository userRepository, VehicleRepository vehicleRepository,
                            RideRepository rideRepository, RideService rideService) {
        this.userRepository = userRepository;
        this.vehicleRepository = vehicleRepository;
        this.rideRepository = rideRepository;
        this.rideService = rideService;
    }

    @Transactional(readOnly = true)
    public DashboardResponse getDashboard(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        List<RideResponse> upcoming = rideService.getUpcomingRidesByDriver(userId);

        return new DashboardResponse(
                user.getFullName(),
                vehicleRepository.countByOwnerUserId(userId),
                rideRepository.countByDriverUserId(userId),
                rideRepository.countByDriverUserIdAndStatus(userId, "ACTIVE"),
                upcoming.size(),
                upcoming.stream().limit(5).toList());
    }
}