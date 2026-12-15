package com.duenasworld.leafuno.domain.rules;

import com.duenasworld.leafuno.domain.model.*;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Verifies due-state boundaries calculated from a plant's last watering date. */
class WateringStateAssessmentTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 13);
    private static final Clock TEST_CLOCK = Clock.fixed(
            TODAY.atStartOfDay(ZoneOffset.UTC).toInstant(), ZoneOffset.UTC);


    private static final int BASE_INTERVAL_DAYS = 7;
    private final WateringStateAssessment assessment = new WateringStateAssessment(TEST_CLOCK);

    @Test
    void marksPlantOverdueWhenNextWateringDateWasYesterday() {
        LocalDate expectedNextDate = TODAY.minusDays(1);

        WateringStateResult result = assessForNextDate(expectedNextDate);

        assertEquals(WateringStateReason.OVERDUE, result.reason());
        assertEquals(expectedNextDate, result.nextWateringDate());
    }

    @Test
    void marksPlantDueTodayWhenNextWateringDateIsToday() {
        LocalDate expectedNextDate = TODAY;

        WateringStateResult result = assessForNextDate(expectedNextDate);

        assertEquals(WateringStateReason.DUE_TODAY, result.reason());
        assertEquals(expectedNextDate, result.nextWateringDate());
    }

    @Test
    void marksPlantDueSoonWhenNextWateringDateIsTomorrow() {
        LocalDate expectedNextDate = TODAY.plusDays(1);

        WateringStateResult result = assessForNextDate(expectedNextDate);

        assertEquals(WateringStateReason.DUE_SOON, result.reason());
        assertEquals(expectedNextDate, result.nextWateringDate());
    }

    @Test
    void includesDayAfterTomorrowInDueSoonWindow() {
        LocalDate expectedNextDate = TODAY.plusDays(2);

        WateringStateResult result = assessForNextDate(expectedNextDate);

        assertEquals(WateringStateReason.DUE_SOON, result.reason());
        assertEquals(expectedNextDate, result.nextWateringDate());
    }

    @Test
    void marksPlantNotDueWhenNextWateringDateIsOutsideDueSoonWindow() {
        LocalDate expectedNextDate = TODAY.plusDays(3);

        WateringStateResult result = assessForNextDate(expectedNextDate);

        assertEquals(WateringStateReason.NOT_DUE, result.reason());
        assertEquals(expectedNextDate, result.nextWateringDate());
    }

    @Test
    void usesTheConfiguredFactorForEveryLightLevel() {
        assertNextDate(LightLevel.SHADE, TemperatureLevel.NORMAL, 12);
        assertNextDate(LightLevel.PARTIAL_SHADE, TemperatureLevel.NORMAL, 10);
        assertNextDate(LightLevel.BRIGHT, TemperatureLevel.NORMAL, 9);
        assertNextDate(LightLevel.DIRECT_SUN, TemperatureLevel.NORMAL, 8);
    }

    @Test
    void usesTheConfiguredFactorForEveryTemperatureLevel() {
        assertNextDate(LightLevel.PARTIAL_SHADE, TemperatureLevel.COOL, 12);
        assertNextDate(LightLevel.PARTIAL_SHADE, TemperatureLevel.NORMAL, 10);
        assertNextDate(LightLevel.PARTIAL_SHADE, TemperatureLevel.WARM, 9);
    }

    private void assertNextDate(LightLevel light, TemperatureLevel temperature, int intervalDays) {
        Plant plant = new Plant();
        plant.setLastWateredDate(TODAY);

        WateringStateResult result = assessment.assess(plant, 10, light, temperature);

        assertEquals(TODAY.plusDays(intervalDays), result.nextWateringDate());
    }
    private WateringStateResult assessForNextDate(LocalDate nextWateringDate) {
        Plant plant = new Plant();
        plant.setLastWateredDate(nextWateringDate.minusDays(BASE_INTERVAL_DAYS));
        return assessment.assess(
                plant,
                BASE_INTERVAL_DAYS,
                LightLevel.PARTIAL_SHADE,
                TemperatureLevel.NORMAL
        );
    }
}

