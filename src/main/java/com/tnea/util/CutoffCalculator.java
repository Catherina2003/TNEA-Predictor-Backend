package com.tnea.util;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Implements the TNEA cutoff formula (identical for Academic and Vocational):
 *
 *   Cutoff = Maths + (Subject1 / 2) + (Subject2 / 2)
 *   Max = 200
 *
 * For Academic stream: Subject1 = Physics, Subject2 = Chemistry
 * For Vocational stream: Subject1/Subject2 names come from vocational_groups table,
 *   but the formula is the same — this class doesn't need to know the names.
 */
@Component
public class CutoffCalculator {

    /**
     * Calculates the TNEA cutoff score.
     *
     * @param maths    Maths marks (max 100)
     * @param subject1 Physics or Vocational Subject 1 (max 100)
     * @param subject2 Chemistry or Vocational Subject 2 (max 100)
     * @return cutoff score rounded to 2 decimal places (max 200)
     */
    public BigDecimal calculate(BigDecimal maths, BigDecimal subject1, BigDecimal subject2) {
        if (maths == null || subject1 == null || subject2 == null) {
            throw new IllegalArgumentException("All three subject marks are required to calculate cutoff");
        }

        BigDecimal two = new BigDecimal("2");

        BigDecimal cutoff = maths
                .add(subject1.divide(two, 2, RoundingMode.HALF_UP))
                .add(subject2.divide(two, 2, RoundingMode.HALF_UP));

        return cutoff.setScale(2, RoundingMode.HALF_UP);
    }
}