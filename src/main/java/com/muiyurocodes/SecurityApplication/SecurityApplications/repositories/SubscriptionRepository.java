package com.muiyurocodes.SecurityApplication.SecurityApplications.repositories;

import com.muiyurocodes.SecurityApplication.SecurityApplications.entities.SubscriptionEntity;
import com.muiyurocodes.SecurityApplication.SecurityApplications.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SubscriptionRepository extends JpaRepository<SubscriptionEntity, Long> {
    Optional<SubscriptionEntity> findByUser(User user);
}
