package com.duenasworld.leafuno.domain.rules;

import com.duenasworld.leafuno.domain.model.AssessmentReason;
import com.duenasworld.leafuno.domain.model.AssessmentResult;
import com.duenasworld.leafuno.domain.model.LightLevel;
import com.duenasworld.leafuno.domain.model.Suitability;

/**
 * Compares a plant species' light requirement with the selected light level
 * at its location.
 *
 * @author Patricia Lüthi
 */
public class LightAssessment {

    /**
     * Assesses the difference between the required and actual light levels.
     *
     * @param lightRequirement the preferred light level of the species
     * @param locationLight the selected light level of the location
     * @return the suitability status and a language-neutral reason code
     */
    public AssessmentResult assess(
            LightLevel lightRequirement,
            LightLevel locationLight
    ) {
        if (lightRequirement == null) {
            return new AssessmentResult(
                    Suitability.NOT_ASSESSED,
                    AssessmentReason.NO_LIGHT_REQUIREMENT
            );
        }

        if (locationLight == null) {
            return new AssessmentResult(
                    Suitability.NOT_ASSESSED,
                    AssessmentReason.NO_LOCATION_LIGHT_REQUIREMENT
            );
        }

        int requirementRank = rank(lightRequirement);
        int locationRank = rank(locationLight);
        int difference = Math.abs(requirementRank - locationRank);

        if (difference == 0) {
            return new AssessmentResult(
                    Suitability.SUITABLE,
                    AssessmentReason.LIGHT_LEVEL_MATCH
            );
        }

        Suitability suitability = difference == 1
                ? Suitability.PARTIALLY_SUITABLE
                : Suitability.NOT_SUITABLE;

        AssessmentReason reason;

        if (difference == 1) {
            reason = locationRank > requirementRank
                    ? AssessmentReason.LIGHT_ONE_LEVEL_TOO_BRIGHT
                    : AssessmentReason.LIGHT_ONE_LEVEL_TOO_DARK;
        } else {
            reason = locationRank > requirementRank
                    ? AssessmentReason.LIGHT_LEVEL_TOO_BRIGHT
                    : AssessmentReason.LIGHT_LEVEL_TOO_DARK;
        }

        return new AssessmentResult(suitability, reason);
    }

    /**
     * Assigns each light level an ordered rank for comparing differences.
     *
     * @param level the light level to rank
     * @return the rank of the light level, from shade to direct sunlight
     */
    private int rank(LightLevel level) {
        return switch (level) {
            case SHADE -> 0;
            case PARTIAL_SHADE -> 1;
            case BRIGHT -> 2;
            case DIRECT_SUN -> 3;
        };
    }
}
