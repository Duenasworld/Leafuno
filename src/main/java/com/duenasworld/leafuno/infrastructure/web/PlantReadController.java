package com.duenasworld.leafuno.infrastructure.web;

import com.duenasworld.leafuno.application.StartupService;
import com.duenasworld.leafuno.application.dto.LoadAllDataResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Exposes the current read-only startup data through the HTTP interface.
 *
 * @author Patricia Lüthi
 */
@RestController
public class PlantReadController {

    private final StartupService startupService;

    public PlantReadController(StartupService startupService) {
        this.startupService = startupService;

    }

    /** Returns the loaded catalogues, inventory data, and any startup messages as JSON. */
    @GetMapping("/")
    public LoadAllDataResult getAllData() {
        return startupService.loadAllDataAtStart();
    }


}
