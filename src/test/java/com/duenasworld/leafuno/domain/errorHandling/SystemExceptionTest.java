package com.duenasworld.leafuno.domain.errorHandling;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class SystemExceptionTest {
    @Test
    void keepsErrorCodeAndCause() {
        IllegalStateException cause = new IllegalStateException("technical detail");

        SystemException exception = new SystemException(UserCode.FILE_LOAD_ERROR, cause);

        assertEquals(java.util.List.of(UserCode.FILE_LOAD_ERROR), exception.getErrorCodes());
        assertSame(cause, exception.getCause());
        assertNull(exception.getFurtherInformation());
    }

    @Test
    void keepsAdditionalInformationWithoutCause() {
        SystemException exception = new SystemException(UserCode.FILE_LOAD_ERROR, "catalog.json");

        assertEquals("catalog.json", exception.getFurtherInformation());
        assertNull(exception.getCause());
    }

    @Test
    void supportsCodeOnlyConstruction() {
        SystemException exception = new SystemException(UserCode.FILE_LOAD_ERROR);

        assertEquals(java.util.List.of(UserCode.FILE_LOAD_ERROR), exception.getErrorCodes());
        assertNull(exception.getCause());
        assertNull(exception.getFurtherInformation());
    }
}
