package com.duenasworld.leafuno.application;

import com.duenasworld.leafuno.application.dto.ApplicationWarning;
import com.duenasworld.leafuno.application.dto.LoadResult;
import com.duenasworld.leafuno.domain.model.PlantSpecies;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Initializes and reads the one active plant species catalogue.
 *
 * <p>The bundled catalogue is only a seed source. It is copied to the active catalogue
 * repository when no catalogue file exists. Later reads use that repository alone.</p>
 *
 * @implNote Requirement traceability: FA-15, SFA-01, NFA-02, NFA-08.
 */
@Service
public class PlantSpeciesService {

    private final PlantSpeciesDefaultRepository defaultCatalog;
    private final PlantSpeciesRepository activeCatalog;
    private boolean loaded;

    public PlantSpeciesService(PlantSpeciesDefaultRepository defaultCatalog,
                               PlantSpeciesRepository activeCatalog) {
        this.defaultCatalog = defaultCatalog;
        this.activeCatalog = activeCatalog;
    }

    /**
     * Loads the existing active catalogue, or initializes it from the bundled catalogue once.
     * An existing file is never replaced during this operation.
     *
     * @return active species and warnings from both the seed and active catalogue
     * @implNote Requirement traceability: FA-15, SFA-01, NFA-02.
     */
    public synchronized LoadResult<PlantSpecies> load() {
        if (!loaded) {
            activeCatalog.loadOrInitialize(defaultCatalog.findAllSpecies());
            loaded = true;
        }
        return new LoadResult<>(activeCatalog.findAllSpecies(), getWarningsWithoutLoading());
    }

    /**
     * Returns an immutable snapshot of the active catalogue.
     *
     * @implNote Requirement traceability: FA-04, SFA-01.
     */
    public List<PlantSpecies> getAllSpecies() {
        return load().items();
    }

    /**
     * Finds a species only in the active catalogue.
     *
     * @implNote Requirement traceability: FA-04, FA-09, SFA-01.
     */
    public Optional<PlantSpecies> findSpeciesById(String id) {
        return activeCatalog.findSpeciesById(id);
    }

    /**
     * Returns seed and active-catalogue warnings after ensuring the catalogue is loaded.
     */
    public List<ApplicationWarning> getWarnings() {
        return getWarningsWithoutLoading();
    }

    private List<ApplicationWarning> getWarningsWithoutLoading() {
        List<ApplicationWarning> warnings = new ArrayList<>(defaultCatalog.getWarnings());
        warnings.addAll(activeCatalog.getWarnings());
        return List.copyOf(warnings);
    }
}
