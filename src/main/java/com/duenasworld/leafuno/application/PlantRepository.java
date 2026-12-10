package com.duenasworld.leafuno.application;

import com.duenasworld.leafuno.application.dto.CRUDResult;
import com.duenasworld.leafuno.application.dto.PlantUpdateDeleteInput;
import com.duenasworld.leafuno.application.dto.PlantWateringConfirmationInput;
import com.duenasworld.leafuno.domain.errorHandling.UserMessage;
import com.duenasworld.leafuno.domain.model.Plant;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/** Defines plant inventory operations required by application services. */
public interface PlantRepository {

    /** Loads persisted plants into the repository and returns any recoverable messages. */
    List <UserMessage> load();

    /** Returns an immutable snapshot of the plants currently held in memory. */
    List<Plant> findAllPlants();

    /** Finds a plant by its stable identifier. */
    Optional<Plant> findPlantById(String id);

    /** Persists a new plant and returns any messages produced during storage. */
    List<UserMessage> addPlant(Plant plant);

    /** update an existing plant */
    CRUDResult<Plant> updatePlant(Plant plant, PlantUpdateDeleteInput input) ;

    /** delete an existing plant */
    CRUDResult<Plant> deletePlant(Plant plant, String modifiedBy) ;

    CRUDResult<Plant> updatePlantWateringDate(Plant plant, PlantWateringConfirmationInput input) ;

}
