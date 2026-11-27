package com.ipnet.vibes.repository;

import com.ipnet.vibes.entity.BaseEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.NoRepositoryBean;

import java.util.Optional;
import java.util.UUID;

@NoRepositoryBean
public interface IdentifieRepository<T extends BaseEntity> extends JpaRepository<T, Long> {

    Optional<T> findByPublicId(UUID publicId);

    boolean existsByPublicId(UUID publicId);

    void deleteByPublicId(UUID publicId);
}
