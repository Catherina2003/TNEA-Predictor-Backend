package com.tnea.college;

import com.tnea.entity.District;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Public endpoint — no auth required.
 * Used by the registration wizard Step 5 to populate the district multi-select.
 */
@RestController
@RequestMapping("/api/districts")
public class DistrictController {

    private final DistrictRepository repo;

    public DistrictController(DistrictRepository repo) {
        this.repo = repo;
    }

    @GetMapping
    public ResponseEntity<List<District>> getAll() {
        return ResponseEntity.ok(repo.findAllByOrderByNameAsc());
    }
}