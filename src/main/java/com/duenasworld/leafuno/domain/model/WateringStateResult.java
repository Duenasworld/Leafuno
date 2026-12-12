package com.duenasworld.leafuno.domain.model;

import java.time.LocalDate;

public record WateringStateResult(
        Plant plant,
        WateringStateReason reason,
        LocalDate nextWateringDate
) {
}
