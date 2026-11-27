package com.ipnet.vibes.repository;

import com.ipnet.vibes.entity.Story;

import java.time.Instant;
import java.util.List;

public interface StoryRepository extends IdentifieRepository<Story> {

    List<Story> findByExpireLeAfterOrderByExpireLeAsc(Instant instant);
}
