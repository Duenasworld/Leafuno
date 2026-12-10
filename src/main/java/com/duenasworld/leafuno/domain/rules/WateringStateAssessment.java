package com.duenasworld.leafuno.domain.rules;

import com.duenasworld.leafuno.domain.model.Plant;
import com.duenasworld.leafuno.domain.model.WateringStateReason;
import com.duenasworld.leafuno.domain.model.WateringStateResult;

import java.time.LocalDate;

public class WateringStateAssessment {


    public WateringStateResult assess(
            Plant plant,
            Integer baseIntervall
    ) {
        WateringStateReason state;
        LocalDate today = LocalDate.now();
        LocalDate lastWatered = plant.getLastWateredDate();
        LocalDate nextWateringDate = lastWatered.plusDays(baseIntervall);

        if (nextWateringDate.isBefore(today)) {
            state = WateringStateReason.OVERDUE;
        } else if (nextWateringDate.isAfter(today)) {
            state = WateringStateReason.NOT_DUE;
        } else if (!nextWateringDate.isAfter(today.plusDays(2))) { // including the day after tomorrow
            state = WateringStateReason.DUE_SOON;
        } else {
            state = WateringStateReason.DUE_TODAY;
        }

        return new WateringStateResult(plant, state, nextWateringDate);

    }
}
