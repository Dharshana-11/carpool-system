
package com.carpool.carpool.repository;

import com.carpool.carpool.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {

}
