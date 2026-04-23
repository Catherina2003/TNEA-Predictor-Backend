package com.tnea.college;

import com.tnea.entity.VocationalGroup;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface VocationalGroupRepository extends JpaRepository<VocationalGroup, Integer> {

    List<VocationalGroup> findAllByOrderByNameAsc();

    Optional<VocationalGroup> findByCode(String code);

    /** Used during registration step 2 — student submits name, we resolve to entity */
    Optional<VocationalGroup> findByNameIgnoreCase(String name);
}