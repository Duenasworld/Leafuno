package com.duenasworld.leafuno.domain.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

/**
 * Represents an individual plant owned by the user.
 * It refers to its species and location by their identifiers.
 *
 * @author Patricia Lüthi
 */
public class Plant {

    private String id;                          // Stable identifier for this individual plant.
    private String personalName;                // Name chosen by the user for this plant.
    private String plantSpeciesId;              // Identifier of the plant species in the species catalogue.
    private String locationId;                  // Identifier of the location where this plant is placed.
    private LocalDate lastWateredDate;          // Date when this plant was last watered.
    private String plantNotes;                  // Optional notes entered by the user.
    private LocalDateTime creationDateTime;     // Local date and time when the plant record was created.
    private LocalDateTime changeDateTime;       // Local date and time when the plant record was last changed.
    private String createdBy;                   // User who created the plant.
    private String updatedBy;                   // User who last updated the plant.

    /**
     * Creates an empty plant for restoring stored data.
     */
    public Plant() {
    }

    /**
     * Creates a new plant and assigns a unique identifier.
     *
     * @param personalName the name chosen by the user
     * @param plantSpeciesId the identifier of the plant species
     * @param locationId the identifier of the location
     * @param lastWateredDate the last watering date; defaults to today if {@code null}
     * @param ownNotes optional notes entered by the user
     * @param userName the user who created the plant
     * @return the newly created plant with a generated identifier
     */
    public static Plant createNew(
            String personalName,
            String plantSpeciesId,
            String locationId,
            LocalDate lastWateredDate,
            String ownNotes,
            String userName
    ) {
        Plant plant = new Plant();
        plant.id = UUID.randomUUID().toString();
        plant.personalName = personalName;
        plant.plantSpeciesId = plantSpeciesId;
        plant.locationId = locationId;
        plant.lastWateredDate = lastWateredDate != null ? lastWateredDate : LocalDate.now();
        plant.plantNotes = ownNotes;
        plant.creationDateTime = LocalDateTime.now();
        plant.changeDateTime = LocalDateTime.now();
        plant.createdBy = userName;
        plant.updatedBy = userName;
        return plant;
    }

    public String getId() {
        return id;
    }

    /**
     * Restores the identifier from stored data.
     * New plants should be created with {@link #createNew(String, String, String, LocalDate, String, String)}.
     *
     * @param id the identifier read from stored data
     */
    public void setId(String id) {
        this.id = id;
    }

    public String getPersonalName() {
        return personalName;
    }

    public void setPersonalName(String personalName) {
        this.personalName = personalName;
    }

    public String getPlantSpeciesId() {
        return plantSpeciesId;
    }

    public void setPlantSpeciesId(String plantSpeciesId) {
        this.plantSpeciesId = plantSpeciesId;
    }

    public String getLocationId() {
        return locationId;
    }

    public void setLocationId(String locationId) {
        this.locationId = locationId;
    }

    public LocalDate getLastWateredDate() {
        return lastWateredDate;
    }

    public void setLastWateredDate(LocalDate lastWateredDate) {
        this.lastWateredDate = lastWateredDate;
    }

    public String getPlantNotes() {
        return plantNotes;
    }

    public void setPlantNotes(String plantNotes) {
        this.plantNotes = plantNotes;
    }

    public LocalDateTime getCreationDateTime() {
        return creationDateTime;
    }

    public void setCreationDateTime(LocalDateTime creationDateTime) {
        this.creationDateTime = creationDateTime;
    }

    public LocalDateTime getChangeDateTime() {
        return changeDateTime;
    }

    public void setChangeDateTime(LocalDateTime changeDateTime) {
        this.changeDateTime = changeDateTime;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    public String getUpdatedBy() {
        return updatedBy;
    }

    public void setUpdatedBy(String updatedBy) {
        this.updatedBy = updatedBy;
    }

    @Override
    public String toString() {
        return "Plant{" +
                "id='" + id + '\'' +
                ", personalName='" + personalName + '\'' +
                ", plantSpeciesId='" + plantSpeciesId + '\'' +
                ", locationId='" + locationId + '\'' +
                ", lastWateredDate=" + lastWateredDate +
                ", plantNotes='" + plantNotes + '\'' +
                ", creationDateTime=" + creationDateTime +
                ", changeDateTime=" + changeDateTime +
                ", createdBy='" + createdBy + '\'' +
                ", updatedBy='" + updatedBy + '\'' +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Plant plant = (Plant) o;
        return Objects.equals(getId(), plant.getId()) && Objects.equals(getPersonalName(), plant.getPersonalName()) && Objects.equals(getPlantSpeciesId(), plant.getPlantSpeciesId()) && Objects.equals(getLocationId(), plant.getLocationId()) && Objects.equals(getLastWateredDate(), plant.getLastWateredDate());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getId(), getPersonalName(), getPlantSpeciesId(), getLocationId(), getLastWateredDate());
    }
}
