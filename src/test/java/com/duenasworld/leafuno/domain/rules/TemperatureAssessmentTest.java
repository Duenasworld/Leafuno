package com.duenasworld.leafuno.domain.rules;

import com.duenasworld.leafuno.domain.model.AssessmentReason;
import com.duenasworld.leafuno.domain.model.AssessmentResult;
import com.duenasworld.leafuno.domain.model.Suitability;
import com.duenasworld.leafuno.domain.model.TemperatureLevel;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Verifies temperature matching, mismatch distance, and missing-data outcomes. */
class TemperatureAssessmentTest {

    private final TemperatureAssessment assessment = new TemperatureAssessment();

    @Test
    void matchingLevelsAreSuitable() {
        assertEquals(new AssessmentResult(Suitability.SUITABLE, AssessmentReason.TEMPERATURE_LEVEL_MATCH),
                assessment.assess(TemperatureLevel.NORMAL, TemperatureLevel.NORMAL));
    }

    @Test
    void oneLevelDifferenceIsPartiallySuitableAndExplainsDirection() {
        assertEquals(new AssessmentResult(Suitability.PARTIALLY_SUITABLE,
                        AssessmentReason.TEMPERATURE_ONE_LEVEL_TOO_WARM),
                assessment.assess(TemperatureLevel.COOL, TemperatureLevel.NORMAL));
    }

    @Test
    void reportsColdDirectionForOneLevelAndWarmDirectionForTwoLevels() {
        assertEquals(new AssessmentResult(Suitability.PARTIALLY_SUITABLE,
                        AssessmentReason.TEMPERATURE_ONE_LEVEL_TOO_COLD),
                assessment.assess(TemperatureLevel.NORMAL, TemperatureLevel.COOL));
        assertEquals(new AssessmentResult(Suitability.NOT_SUITABLE,
                        AssessmentReason.TEMPERATURE_LEVEL_TOO_WARM),
                assessment.assess(TemperatureLevel.COOL, TemperatureLevel.WARM));
    }
    @Test
    void twoLevelDifferenceIsNotSuitable() {
        assertEquals(new AssessmentResult(Suitability.NOT_SUITABLE,
                        AssessmentReason.TEMPERATURE_LEVEL_TOO_COLD),
                assessment.assess(TemperatureLevel.WARM, TemperatureLevel.COOL));
    }

    @Test
    void missingRequirementOrLocationIsNotAssessed() {
        assertEquals(new AssessmentResult(Suitability.NOT_ASSESSED,
                        AssessmentReason.NO_TEMPERATURE_REQUIREMENT),
                assessment.assess(null, TemperatureLevel.NORMAL));
        assertEquals(new AssessmentResult(Suitability.NOT_ASSESSED,
                        AssessmentReason.NO_LOCATION_TEMPERATURE_LEVEL),
                assessment.assess(TemperatureLevel.NORMAL, null));
    }
}

