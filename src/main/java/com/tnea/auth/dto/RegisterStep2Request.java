package com.tnea.auth.dto;

import com.tnea.cmnenum.*;
import jakarta.validation.constraints.NotNull;

/**
 * Step 2 — Academic profile.
 * vocationalGroupName accepts the group name (e.g. "Computer Science") — resolved to entity in service.
 * Required only when stream = VOCATIONAL.
 */
public record RegisterStep2Request(

        @NotNull(message = "Community is required")
        CommunityEnum community,

        @NotNull(message = "School board is required")
        SchoolBoardEnum schoolBoard,

        @NotNull(message = "Stream is required")
        StreamEnum stream,

        /**
         * Name of vocational group — e.g. "Computer Science", "Agriculture".
         * Required only when stream = VOCATIONAL.
         * Must match a name in the vocational_groups table.
         * Frontend populates this from GET /api/vocational-groups.
         */
        String vocationalGroupName,

        @NotNull(message = "School type is required")
        SchoolTypeEnum schoolType,

        /** Required only when schoolType = Govt */
        GovtSchoolTypeEnum govtSchoolType,

        /** Required only when schoolType = Govt — self-declared */
        Boolean studiedClass6To12
) {}