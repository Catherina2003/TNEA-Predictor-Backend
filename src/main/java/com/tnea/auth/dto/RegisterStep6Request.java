package com.tnea.auth.dto;

/** Step 6 — Optional TNEA rank (entered after rank list release, typically June) */
public record RegisterStep6Request(

        /** Nullable — student may skip this and update later via PUT /api/user/profile */
        Integer tneaRank
) {}