package com.muiyurocodes.SecurityApplication.SecurityApplications.repositories;

import com.muiyurocodes.SecurityApplication.SecurityApplications.dto.SignUpDto;
import com.muiyurocodes.SecurityApplication.SecurityApplications.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;

import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

}
