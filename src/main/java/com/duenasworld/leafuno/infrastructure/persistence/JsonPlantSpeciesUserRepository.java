package com.duenasworld.leafuno.infrastructure.persistence;

import com.duenasworld.leafuno.application.PlantSpeciesUserRepository;
import com.duenasworld.leafuno.application.dto.ApplicationWarning;
import com.duenasworld.leafuno.domain.model.PlantSpecies;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Placeholder repository for user-defined species; no user catalogue is loaded or persisted yet.
 * Read methods currently report an empty catalogue. Mutation methods deliberately fail fast so
 * callers cannot mistake an unimplemented operation for a successful save.
 * @implNote Requirement traceability: SFA-01 (not implemented); NFA-08.
 */
@Repository
public class JsonPlantSpeciesUserRepository implements PlantSpeciesUserRepository {
    /**
     * @param species species the caller requested to add
     * @throws UnsupportedOperationException user-defined species persistence is not implemented
     */
    @Override
    public List<ApplicationWarning> addPlantSpecies(PlantSpecies species) {
        throw new UnsupportedOperationException("User species are not implemented yet");
    }

    /**
     * @param species species the caller requested to update
     * @throws UnsupportedOperationException user-defined species persistence is not implemented
     */
    @Override
    public List<ApplicationWarning> updatePlantSpecies(PlantSpecies species) {
        throw new UnsupportedOperationException("User species are not implemented yet");
    }

    /**
     * @param species species the caller requested to delete
     * @throws UnsupportedOperationException user-defined species persistence is not implemented
     */
    @Override
    public List<ApplicationWarning> deletePlantSpecies(PlantSpecies species) {
        throw new UnsupportedOperationException("User species are not implemented yet");
    }
    /** Returns an empty list until user-catalogue loading is implemented.
     * @return currently empty list
     */
    @Override
    public List<PlantSpecies> findAllSpecies() {
        return List.of();
    }

    /** Returns no match until user-catalogue loading is implemented.
     * @param id species identifier
     * @return currently always empty
     */
    @Override
    public Optional<PlantSpecies> findSpeciesById(String id) {
        return Optional.empty();
    }

    /** Returns no load warnings because this placeholder does not read a file.
     * @return currently empty warning list
     */
    @Override
    public List<ApplicationWarning> getWarnings() {
        return List.of();
    }


}
