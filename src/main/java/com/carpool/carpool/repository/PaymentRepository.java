
package com.carpool.carpool.repository;

import com.carpool.carpool.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

}
