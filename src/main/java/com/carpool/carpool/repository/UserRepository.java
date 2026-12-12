package com.carpool.carpool.repository;

import com.carpool.carpool.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    boolean existsByPhone(String phone);

    // "Is this phone used by anyone OTHER than this user?" Used when editing a profile,
    // so saving your own unchanged number isn't reported as a duplicate.
    boolean existsByPhoneAndUserIdNot(String phone, Long userId);
}