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
 */
public class TemperatureAssessment {

    /**
     * Assesses the difference between the required and actual temperature levels.
     *
     * @param temperatureRequirement the preferred temperature level of the species
     * @param locationTemperature the selected temperature level of the location
     * @return the suitability status and a language-neutral reason code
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
     * Assigns each temperature level an ordered rank for comparing differences.
     *
     * @param level the temperature level to rank
     * @return the rank of the temperature level, from cool to warm
     */
    private int rank(TemperatureLevel level) {
        return switch (level) {
            case COOL -> 0;
            case NORMAL -> 1;
            case WARM -> 2;
        };
    }
}
