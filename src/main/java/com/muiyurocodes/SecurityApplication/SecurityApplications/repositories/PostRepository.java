package com.muiyurocodes.SecurityApplication.SecurityApplications.repositories;

import com.muiyurocodes.SecurityApplication.SecurityApplications.entities.PostEntity;
import org.hibernate.type.descriptor.converter.spi.JpaAttributeConverter;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PostRepository extends JpaRepository<PostEntity, Long> {

}
