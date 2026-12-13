package com.duenasworld.leafuno.application;

import com.duenasworld.leafuno.application.dto.CRUDResult;
import com.duenasworld.leafuno.application.dto.PlantUpdateDeleteInput;
import com.duenasworld.leafuno.application.dto.PlantWateringConfirmationInput;
import com.duenasworld.leafuno.domain.errorHandling.UserMessage;
import com.duenasworld.leafuno.domain.model.Plant;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Defines plant inventory operations required by application services.
 * @implNote Requirement traceability: FA-04, FA-05, FA-06, FA-11, FA-15, FA-16, NFA-08.
 */
public interface PlantRepository {

    /** Loads persisted plants into the repository and returns any recoverable messages.
     * @implNote Requirement traceability: FA-15, FA-18, FA-19.
     */
    List <UserMessage> load();

    /** Returns an immutable snapshot of the plants currently held in memory.
     * @implNote Requirement traceability: FA-04, FA-05, FA-06, FA-07, FA-12, FA-13, NFA-03.
     */
    List<Plant> findAllPlants();

    /** Finds a plant by its stable identifier.
     * @implNote Requirement traceability: FA-05, FA-06, FA-11.
     */
    Optional<Plant> findPlantById(String id);

    /** Persists a new plant and returns any messages produced during storage.
     * @implNote Requirement traceability: FA-04, FA-16, FA-19, NFA-02.
     */
    List<UserMessage> addPlant(Plant plant);

    /** Updates an existing plant.
     * @implNote Requirement traceability: FA-05, FA-16, FA-19, NFA-02.
     */
    CRUDResult<Plant> updatePlant(Plant plant, PlantUpdateDeleteInput input) ;

    /** Deletes an existing plant.
     * @implNote Requirement traceability: FA-06, FA-16, FA-19, NFA-02.
     */
    CRUDResult<Plant> deletePlant(Plant plant, String modifiedBy) ;

    /** Persists a watering confirmation and its selected date.
     * @implNote Requirement traceability: FA-11, FA-16, FA-19, NFA-02.
     */
    CRUDResult<Plant> updatePlantWateringDate(Plant plant, PlantWateringConfirmationInput input);

}
