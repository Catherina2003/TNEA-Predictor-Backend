package com.tnea.auth.dto;

import com.tnea.cmnenum.DaTypeEnum;

/** Step 3 — Special categories (all optional/conditional) */
public record RegisterStep3Request(

        Boolean isFirstGenGraduate,

        Boolean isDifferentlyAbled,

        /** Required if isDifferentlyAbled = true */
        DaTypeEnum daType,

        Boolean isExServicemenWard,

        Boolean isEminentSports,

        /** Required if isEminentSports = true */
        String sportsAchievement
) {}