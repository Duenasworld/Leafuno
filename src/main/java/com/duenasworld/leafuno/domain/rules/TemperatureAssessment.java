package com.duenasworld.leafuno.domain.rules;

import com.duenasworld.leafuno.domain.model.AssessmentReason;
import com.duenasworld.leafuno.domain.model.AssessmentResult;
import com.duenasworld.leafuno.domain.model.Suitability;
import com.duenasworld.leafuno.domain.model.TemperatureLevel;

/**
 * Compares a plant species' temperature requirement with the selected
 * temperature level at its location.
 *
 * @author Patricia Lüthi
 * @implNote Requirement traceability: FA-09, NFA-07.
 */
public class TemperatureAssessment {

    /**
     * Assesses the difference between the required and actual temperature levels.
     *
     * @param temperatureRequirement the preferred temperature level of the species
     * @param locationTemperature the selected temperature level of the location
     * @return the suitability status and a language-neutral reason code
     * @implNote Requirement traceability: FA-09, NFA-07.
     */
    public AssessmentResult assess(
            TemperatureLevel temperatureRequirement,
            TemperatureLevel locationTemperature
    ) {
        if (temperatureRequirement == null) {
            return new AssessmentResult(
                    Suitability.NOT_ASSESSED,
                    AssessmentReason.NO_TEMPERATURE_REQUIREMENT
            );
        }

        if (locationTemperature == null) {
            return new AssessmentResult(
                    Suitability.NOT_ASSESSED,
                    AssessmentReason.NO_LOCATION_TEMPERATURE_LEVEL
            );
        }

        int requirementRank = rank(temperatureRequirement);
        int locationRank = rank(locationTemperature);
        int difference = Math.abs(requirementRank - locationRank);

        if (difference == 0) {
            return new AssessmentResult(
                    Suitability.SUITABLE,
                    AssessmentReason.TEMPERATURE_LEVEL_MATCH
            );
        }

        Suitability suitability = difference == 1
                ? Suitability.PARTIALLY_SUITABLE
                : Suitability.NOT_SUITABLE;

        AssessmentReason reason;

        if (difference == 1) {
            reason = locationRank > requirementRank
                    ? AssessmentReason.TEMPERATURE_ONE_LEVEL_TOO_WARM
                    : AssessmentReason.TEMPERATURE_ONE_LEVEL_TOO_COLD;
        } else {
            reason = locationRank > requirementRank
                    ? AssessmentReason.TEMPERATURE_LEVEL_TOO_WARM
                    : AssessmentReason.TEMPERATURE_LEVEL_TOO_COLD;
        }

        return new AssessmentResult(suitability, reason);
    }

    /**
     * Represents the temperature level and its effect on the care interval.
     *
     * <table>
     *   <caption>Temperature levels and interval factors</caption>
     *   <tr><th>Temperature Level</th><th>Reference Range</th><th>Factor</th><th>Effect</th></tr>
     *   <tr><td>cool ({@code COOL})</td><td>below 18 °C</td><td>1.15</td><td>Extend interval</td></tr>
     *   <tr><td>normal ({@code NORMAL})</td><td>18–22 °C</td><td>1.0</td><td>Unchanged</td></tr>
     *   <tr><td>warm ({@code WARM})</td><td>above 22 °C</td><td>0.9</td><td>Shorten interval</td></tr>
     * </table>
     * @param level Temperature Level
     * @return rank for calculation
     */
    private int rank(TemperatureLevel level) {
        return switch (level) {
            case COOL -> 0;
            case NORMAL -> 1;
            case WARM -> 2;
        };
    }
}
