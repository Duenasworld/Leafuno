package com.duenasworld.leafuno.application;

import com.duenasworld.leafuno.application.dto.ApplicationWarning;
import com.duenasworld.leafuno.domain.model.PlantSpecies;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Combines the bundled read-only species catalogue with the user's catalogue.
 * @implNote Requirement traceability: FA-04, FA-09, FA-15, SFA-01, NFA-08.
 */
@Service
public class PlantSpeciesService {

    private final PlantSpeciesRepository defaultCatalog;   // read-only, delivered with the app
    private final PlantSpeciesUserRepository userCatalog;    // user data

    public PlantSpeciesService(@Qualifier("jsonPlantSpeciesDefaultRepository")
                               PlantSpeciesRepository defaultCatalog,
                               PlantSpeciesUserRepository userCatalog) {
        this.defaultCatalog = defaultCatalog;
        this.userCatalog = userCatalog;
    }

    /** All species: the delivered ones first, then the user's own.
     * @implNote Requirement traceability: FA-04, FA-15, SFA-01.
     */
    public List<PlantSpecies> getAllSpecies() {
        List<PlantSpecies> all = new ArrayList<>(defaultCatalog.findAllSpecies());
        all.addAll(userCatalog.findAllSpecies());
        return List.copyOf(all);
    }

    /** Looks in both catalogues; ids are unique across them (see creation rule).
     * @implNote Requirement traceability: FA-04, FA-09, SFA-01.
     */
    public Optional<PlantSpecies> findSpeciesById(String id) {
        return defaultCatalog.findSpeciesById(id).or(() -> userCatalog.findSpeciesById(id));
    }

    /** Returns loading and persistence messages from both catalogue sources.
     * @implNote Requirement traceability: FA-15, FA-19, SFA-01.
     */
    public List<ApplicationWarning> getWarnings() {
        List<ApplicationWarning> warnings = new ArrayList<>(defaultCatalog.getWarnings());
        warnings.addAll(userCatalog.getWarnings());
        return List.copyOf(warnings);
    }


}
