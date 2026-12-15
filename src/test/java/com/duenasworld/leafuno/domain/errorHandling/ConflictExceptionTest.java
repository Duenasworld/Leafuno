package com.duenasworld.leafuno.domain.errorHandling;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ConflictExceptionTest {

    @Test
    void storesRelatedItemsAsAnImmutableSnapshot() {
        List<String> relatedItems = new ArrayList<>(List.of("plant-1"));
        ConflictException exception = new ConflictException(UserCode.PLANT_NAME_ALREADY_USED, relatedItems);
        relatedItems.add("plant-2");

        assertEquals(List.of("plant-1"), exception.getRelatedItems());
        assertThrows(UnsupportedOperationException.class,
                () -> exception.getRelatedItems().add("plant-3"));
    }

    @Test
    void preservesTheTechnicalCause() {
        RuntimeException cause = new RuntimeException("storage detail");

        ConflictException exception = new ConflictException(UserCode.PLANT_NAME_ALREADY_USED, cause);

        assertSame(cause, exception.getCause());
        assertEquals(List.of(), exception.getRelatedItems());
    }

    @Test
    void supportsAConflictWithoutRelatedItems() {
        ConflictException exception = new ConflictException(UserCode.PLANT_NAME_ALREADY_USED);

        assertEquals(List.of(UserCode.PLANT_NAME_ALREADY_USED), exception.getErrorCodes());
        assertEquals(List.of(), exception.getRelatedItems());
    }
}
