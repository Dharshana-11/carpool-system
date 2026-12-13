package com.carpool.carpool.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.carpool.carpool.entity.Payment;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    Optional<Payment> findByBookingBookingId(Long bookingId);

    List<Payment> findByBookingPassengerUserIdOrderByPaymentIdDesc(Long passengerId);
}