package com.duenasworld.leafuno.application.dto;

import com.duenasworld.leafuno.domain.errorHandling.UserCode;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ApplicationWarningTest {

    @Test
    void supportsWarningsWithAndWithoutContext() {
        ApplicationWarning withoutContext = new ApplicationWarning(UserCode.FILE_ENTRY_INVALID);
        ApplicationWarning withContext = new ApplicationWarning(UserCode.FILE_ENTRY_INVALID, "plant-1");

        assertEquals(UserCode.FILE_ENTRY_INVALID, withoutContext.code());
        assertNull(withoutContext.context());
        assertEquals("plant-1", withContext.context());
    }

    @Test
    void rejectsWarningsWithoutAnErrorCode() {
        assertThrows(IllegalArgumentException.class, () -> new ApplicationWarning(null));
    }
}
