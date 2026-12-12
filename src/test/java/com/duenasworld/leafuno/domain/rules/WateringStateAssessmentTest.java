package com.duenasworld.leafuno.domain.rules;

import com.duenasworld.leafuno.domain.model.Plant;
import com.duenasworld.leafuno.domain.model.WateringStateReason;
import com.duenasworld.leafuno.domain.model.WateringStateResult;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Verifies due-state boundaries calculated from a plant's last watering date. */
class WateringStateAssessmentTest {

    private static final int BASE_INTERVAL_DAYS = 7;
    private final WateringStateAssessment assessment = new WateringStateAssessment();

    @Test
    void marksPlantOverdueWhenNextWateringDateWasYesterday() {
        LocalDate expectedNextDate = LocalDate.now().minusDays(1);

        WateringStateResult result = assessForNextDate(expectedNextDate);

        assertEquals(WateringStateReason.OVERDUE, result.reason());
        assertEquals(expectedNextDate, result.nextWateringDate());
    }

    @Test
    void marksPlantDueTodayWhenNextWateringDateIsToday() {
        LocalDate expectedNextDate = LocalDate.now();

        WateringStateResult result = assessForNextDate(expectedNextDate);

        assertEquals(WateringStateReason.DUE_TODAY, result.reason());
        assertEquals(expectedNextDate, result.nextWateringDate());
    }

    @Test
    void marksPlantDueSoonWhenNextWateringDateIsTomorrow() {
        LocalDate expectedNextDate = LocalDate.now().plusDays(1);

        WateringStateResult result = assessForNextDate(expectedNextDate);

        assertEquals(WateringStateReason.DUE_SOON, result.reason());
        assertEquals(expectedNextDate, result.nextWateringDate());
    }

    @Test
    void includesDayAfterTomorrowInDueSoonWindow() {
        LocalDate expectedNextDate = LocalDate.now().plusDays(2);

        WateringStateResult result = assessForNextDate(expectedNextDate);

        assertEquals(WateringStateReason.DUE_SOON, result.reason());
        assertEquals(expectedNextDate, result.nextWateringDate());
    }

    @Test
    void marksPlantNotDueWhenNextWateringDateIsOutsideDueSoonWindow() {
        LocalDate expectedNextDate = LocalDate.now().plusDays(3);

        WateringStateResult result = assessForNextDate(expectedNextDate);

        assertEquals(WateringStateReason.NOT_DUE, result.reason());
        assertEquals(expectedNextDate, result.nextWateringDate());
    }

    private WateringStateResult assessForNextDate(LocalDate nextWateringDate) {
        Plant plant = new Plant();
        plant.setLastWateredDate(nextWateringDate.minusDays(BASE_INTERVAL_DAYS));
        return assessment.assess(plant, BASE_INTERVAL_DAYS);
    }
}
