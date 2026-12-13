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
 * @implNote Requirement traceability: FA-08, NFA-07.
 */
public class LightAssessment {

    /**
     * Assesses the difference between the required and actual light levels.
     *
     * @param lightRequirement the preferred light level of the species
     * @param locationLight the selected light level of the location
     * @return the suitability status and a language-neutral reason code
     * @implNote Requirement traceability: FA-08, NFA-07.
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
     * Represents the light level of a location and its effect on the care interval.
     *
     * <table>
     *   <caption>Light levels and interval factors</caption>
     *   <tr><th>Light Level</th><th>Level</th><th>Factor</th><th>Effect</th></tr>
     *   <tr><td>shade ({@code SHADE})</td><td>{@code 1}</td><td>{@code 1.2}</td><td>Extend interval</td></tr>
     *   <tr><td>partial shade ({@code PARTIAL_SHADE})</td><td>{@code 2}</td><td>{@code 1.0}</td><td>Base interval</td></tr>
     *   <tr><td>bright ({@code BRIGHT})</td><td>{@code 3}</td><td>{@code 0.9}</td><td>Shorten interval</td></tr>
     *   <tr><td>direct sun ({@code DIRECT_SUN})</td><td>{@code 4}</td><td>{@code 0.8}</td><td>Shorten more strongly</td></tr>
     * </table>
     * @param level Light Level
     * @return rank for multiplication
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
