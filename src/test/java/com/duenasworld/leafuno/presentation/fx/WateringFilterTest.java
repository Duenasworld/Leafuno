package com.duenasworld.leafuno.presentation.fx;

import com.duenasworld.leafuno.domain.model.WateringStateReason;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WateringFilterTest {

    @ParameterizedTest
    @EnumSource(WateringStateReason.class)
    void allMatchesEveryReason(WateringStateReason reason) {
        assertTrue(WateringFilter.ALL.matches(reason));
    }

    @ParameterizedTest
    @EnumSource(value = WateringStateReason.class,
            names = {"OVERDUE", "DUE_TODAY"})
    void dueMatchesOverdueAndToday(WateringStateReason reason) {
        assertTrue(WateringFilter.DUE.matches(reason));
    }

    @ParameterizedTest
    @EnumSource(value = WateringStateReason.class,
            names = {"DUE_SOON", "NOT_DUE", "UNKNOWN"})
    void dueRejectsAllOtherReasons(WateringStateReason reason) {
        assertFalse(WateringFilter.DUE.matches(reason));
    }

    @Test
    void dueSoonMatchesDueSoon() {
        assertTrue(WateringFilter.DUE_SOON.matches(WateringStateReason.DUE_SOON));
    }

    @ParameterizedTest
    @EnumSource(value = WateringStateReason.class,
            names = "DUE_SOON", mode = EnumSource.Mode.EXCLUDE)
    void dueSoonRejectsAllOtherReasons(WateringStateReason reason) {
        assertFalse(WateringFilter.DUE_SOON.matches(reason));
    }
}
