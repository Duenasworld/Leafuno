package com.duenasworld.leafuno.domain.rules;

import com.duenasworld.leafuno.domain.model.*;

import java.time.Clock;
import java.time.LocalDate;

/**
 * Calculates next watering dates and classifies their current due state.
 * @implNote Requirement traceability: FA-10, FA-12, NFA-07.
 */
public class WateringStateAssessment {

    private final Clock clock;

    public WateringStateAssessment(Clock clock) {
        this.clock = clock;
    }

    /** calculate the days till the next watering date based upon the following basic formula:
     * daysTillNextWatering = baseIntervall × lightFactor × temperatureFactor
     * next Watering Date = lastWateringDate + daysTillNextWatering
     *
     * @param plant  the plant to be assessed
     * @param baseIntervall  interval defined for the plant species
     * @param lightLevel  actual light level recorded for the plant's location
     * @param temperatureLevel actual temperature level recorded for the plant's location
     * @return  returns the plant, the state of watering, and the next watering date
     * @implNote Requirement traceability: FA-10, FA-12, NFA-07.
     */
    public WateringStateResult assess(
            Plant plant,
            Integer baseIntervall,
            LightLevel lightLevel,
            TemperatureLevel temperatureLevel
    ) {


        double daysTillNextWatering = Math.round(baseIntervall *
                factorTemperature(temperatureLevel)
                * factorLight(lightLevel));

        WateringStateReason state;
        LocalDate today = LocalDate.now(clock);
        LocalDate lastWatered = plant.getLastWateredDate();
        LocalDate nextWateringDate = lastWatered.plusDays((int) daysTillNextWatering);

        if (nextWateringDate.isBefore(today)) {
            state = WateringStateReason.OVERDUE;
        } else if (nextWateringDate.isEqual(today)) {
            state = WateringStateReason.DUE_TODAY;
        } else if (!nextWateringDate.isAfter(today.plusDays(2))) { // including the day after tomorrow
            state = WateringStateReason.DUE_SOON;
        } else {
            state = WateringStateReason.NOT_DUE;
        }

        return new WateringStateResult(plant, state, nextWateringDate);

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
     * @return temperatureFactor for calculation
     */

    private double factorTemperature (TemperatureLevel level) {
        return switch (level) {
            case COOL -> 1.15;
            case NORMAL -> 1;
            case WARM -> 0.9;
        };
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
     * @return factor for multiplication
     */

    private double factorLight(LightLevel level) {
        return switch (level) {
            case SHADE -> 1.2;
            case PARTIAL_SHADE -> 1;
            case BRIGHT -> 0.9;
            case DIRECT_SUN -> 0.8;
        };
    }
}
