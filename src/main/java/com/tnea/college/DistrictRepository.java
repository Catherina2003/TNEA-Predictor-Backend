package com.tnea.college;

import com.tnea.entity.District;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DistrictRepository extends JpaRepository<District, Integer> {

    List<District> findAllByOrderByNameAsc();

    /** Used during registration step 5 — student submits name, we resolve to ID */
    Optional<District> findByNameIgnoreCase(String name);

    /** Batch lookup — resolves list of names to district entities */
    List<District> findByNameIgnoreCaseIn(List<String> names);
}