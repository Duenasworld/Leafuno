package com.duenasworld.leafuno.application.dto;

import java.util.List;

/**
 * Groups successfully loaded items with non-fatal warnings from the same load operation.
 * @implNote Requirement traceability: FA-15, FA-18, FA-19, NFA-02.
 */
public record LoadResult<T>(List<T> items, List<ApplicationWarning> warnings) {
    public LoadResult {
        items = List.copyOf(items);
        warnings = List.copyOf(warnings);
    }
}
