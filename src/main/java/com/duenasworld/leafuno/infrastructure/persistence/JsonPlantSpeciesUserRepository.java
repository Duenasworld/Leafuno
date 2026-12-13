package com.duenasworld.leafuno.infrastructure.persistence;

import com.duenasworld.leafuno.application.PlantSpeciesUserRepository;
import com.duenasworld.leafuno.domain.errorHandling.UserMessage;
import com.duenasworld.leafuno.domain.model.PlantSpecies;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Placeholder repository for user-defined species; persistence operations are not implemented yet.
 * @implNote Requirement traceability: SFA-01 (not implemented); NFA-08.
 */
@Repository
public class JsonPlantSpeciesUserRepository implements PlantSpeciesUserRepository {
    /** @implNote Requirement traceability: SFA-01 (not implemented). */
    @Override
    public List<UserMessage> addPlantSpecies(PlantSpecies species) {
        throw new UnsupportedOperationException("User species are not implemented yet");
    }

    /** @implNote Requirement traceability: SFA-01 (not implemented). */
    @Override
    public List<UserMessage> updatePlantSpecies(PlantSpecies species) {
        throw new UnsupportedOperationException("User species are not implemented yet");
    }

    /** @implNote Requirement traceability: SFA-01 (not implemented). */
    @Override
    public List<UserMessage> deletePlantSpecies(PlantSpecies species) {
        throw new UnsupportedOperationException("User species are not implemented yet");
    }
    /** @implNote Requirement traceability: SFA-01 (currently always empty). */
    @Override
    public List<PlantSpecies> findAllSpecies() {
        return List.of();
    }

    /** @implNote Requirement traceability: SFA-01 (currently always empty). */
    @Override
    public Optional<PlantSpecies> findSpeciesById(String id) {
        return Optional.empty();
    }

    /** @implNote Requirement traceability: SFA-01, FA-19. */
    @Override
    public List<UserMessage> getMessages() {
        return List.of();
    }

    // TODO Implement user-catalogue loading and persistence before enabling these operations.
}
