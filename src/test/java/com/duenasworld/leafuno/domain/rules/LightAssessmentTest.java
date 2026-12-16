package com.duenasworld.leafuno.domain.rules;

import com.duenasworld.leafuno.domain.model.AssessmentReason;
import com.duenasworld.leafuno.domain.model.AssessmentResult;
import com.duenasworld.leafuno.domain.model.LightLevel;
import com.duenasworld.leafuno.domain.model.Suitability;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Verifies light matching, mismatch distance, and missing-data outcomes. */
class LightAssessmentTest {

    private final LightAssessment assessment = new LightAssessment();

    @Test
    void matchingLevelsAreSuitable() {
        assertEquals(new AssessmentResult(Suitability.SUITABLE, AssessmentReason.LIGHT_LEVEL_MATCH),
                assessment.assess(LightLevel.BRIGHT, LightLevel.BRIGHT));
    }

    @Test
    void oneLevelDifferenceIsPartiallySuitableAndExplainsDirection() {
        assertEquals(new AssessmentResult(Suitability.PARTIALLY_SUITABLE,
                        AssessmentReason.LIGHT_ONE_LEVEL_TOO_DARK),
                assessment.assess(LightLevel.BRIGHT, LightLevel.PARTIAL_SHADE));
    }

    @Test
    void reportsBrightDirectionForOneLevelAndDarkDirectionForTwoLevels() {
        assertEquals(new AssessmentResult(Suitability.PARTIALLY_SUITABLE,
                        AssessmentReason.LIGHT_ONE_LEVEL_TOO_BRIGHT),
                assessment.assess(LightLevel.PARTIAL_SHADE, LightLevel.BRIGHT));
        assertEquals(new AssessmentResult(Suitability.NOT_SUITABLE,
                        AssessmentReason.LIGHT_LEVEL_TOO_DARK),
                assessment.assess(LightLevel.DIRECT_SUN, LightLevel.SHADE));
    }

    @Test
    void assessesDirectSunAgainstBrightRequirement() {
        assertEquals(new AssessmentResult(Suitability.PARTIALLY_SUITABLE,
                        AssessmentReason.LIGHT_ONE_LEVEL_TOO_BRIGHT),
                assessment.assess(LightLevel.BRIGHT, LightLevel.DIRECT_SUN));
    }
    @Test
    void twoLevelDifferenceIsNotSuitable() {
        assertEquals(new AssessmentResult(Suitability.NOT_SUITABLE,
                        AssessmentReason.LIGHT_LEVEL_TOO_BRIGHT),
                assessment.assess(LightLevel.SHADE, LightLevel.BRIGHT));
    }

    @Test
    void missingRequirementOrLocationIsNotAssessed() {
        assertEquals(new AssessmentResult(Suitability.NOT_ASSESSED, AssessmentReason.NO_LIGHT_REQUIREMENT),
                assessment.assess(null, LightLevel.BRIGHT));
        assertEquals(new AssessmentResult(Suitability.NOT_ASSESSED,
                        AssessmentReason.NO_LOCATION_LIGHT_REQUIREMENT),
                assessment.assess(LightLevel.BRIGHT, null));
    }
}

