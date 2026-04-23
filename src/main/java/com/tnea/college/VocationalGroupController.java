package com.tnea.college;

import com.tnea.entity.VocationalGroup;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Public endpoint — no auth required.
 * Used by the registration wizard Step 2 to populate the vocational group dropdown
 * and fetch subject1_name / subject2_name for dynamic mark field labels in Step 4.
 */
@RestController
@RequestMapping("/api/vocational-groups")
public class VocationalGroupController {

    private final VocationalGroupRepository repo;

    public VocationalGroupController(VocationalGroupRepository repo) {
        this.repo = repo;
    }

    /** Returns all vocational groups ordered by name — for the dropdown. */
    @GetMapping
    public ResponseEntity<List<VocationalGroup>> getAll() {
        return ResponseEntity.ok(repo.findAllByOrderByNameAsc());
    }

    /** Returns a single group by ID — called when student selects a group to get subject labels. */
    @GetMapping("/{id}")
    public ResponseEntity<VocationalGroup> getById(@PathVariable Integer id) {
        return repo.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}