package com.tnea.auth.dto;

import java.util.List;

/** Step 5 — Preferred districts (optional multi-select; up to 38 TN districts) */
public record RegisterStep5Request(

        /** List of district IDs — may be empty if student has no preference */
        List<String> preferredDistrictNames
) {}