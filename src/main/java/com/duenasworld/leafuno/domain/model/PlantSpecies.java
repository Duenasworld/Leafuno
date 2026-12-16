package com.duenasworld.leafuno.domain.model;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Represents a reusable profile for a plant species.
 * The profile contains general botanical information and care guidance.
 * @implNote Requirement traceability: FA-04, SFA-01.
 *
 * @author Patricia Lüthi
 */
public class PlantSpecies {

    private String speciesId;                   // Stable catalogue identifier, for example "monstera_deliciosa".
    private String name;                        // Common name shown to users.
    private String botanicalName;               // Scientific botanical name.
    private List<PlantSpeciesSynonyms> synonyms;// Additional names the plant goes by (botanical and regular names).
    private String family;                      // Botanical family of this species.
    private LightLevel lightLevel;              // Preferred light category for this species.
    private TemperatureLevel temperatureLevel;  // Preferred temperature category for this species.
    private HumidityLevel humidityLevel = HumidityLevel.NOT_SPECIFIED; // Optional general humidity guidance.
    private Integer baseIntervalDays;           // Suggested baseline watering interval in days.
    private String idealLocationDetail;         // Descriptive guidance about a suitable location.
    private String preferredTemperatureRange;   // Human-readable preferred temperature range.
    private String wateringIntervalPractice;    // Reference information about common watering practice.
    private String wateringCheckAlternative;    // Alternative signs or checks that can indicate watering needs.
    private String description;                 // Short description of the species.
    private String careNote;                    // Additional care information or cautions.
    private LocalDateTime creationDateTime;     // Local date and time when the catalogue entry was created.
    private LocalDateTime updateDateTime;       // Local date and time when the catalogue entry was last modified.
    private String createdBy;                   // User or process that created the catalogue entry.
    private String updatedBy;                   // User or process that last updated the catalogue entry.
    private List<PlantSpeciesSource> sources;   // Sources used for the catalogue information.

    /**
     * Creates an empty species profile for loading catalogue data.
     */
    public PlantSpecies() {
    }

    public static PlantSpecies createNew(
            String name,
            String botanicalName,
            List<PlantSpeciesSynonyms> synonyms,
            String family,
            LightLevel lightLevel,
            TemperatureLevel temperatureLevel,
            HumidityLevel humidityLevel,
            Integer baseIntervalDays,
            String idealLocationDetail,
            String preferredTemperatureRange,
            String wateringIntervalPractice,
            String wateringCheckAlternative,
            String description,
            String careNote,
            String userName,
            List<PlantSpeciesSource> sources

    ) {
        PlantSpecies species = new PlantSpecies();
        species.speciesId = UUID.randomUUID().toString();
        species.name = name;
        species.botanicalName = botanicalName;
        species.synonyms = synonyms;
        species.family = family;
        species.lightLevel = lightLevel;
        species.temperatureLevel = temperatureLevel;
        species.humidityLevel = humidityLevel == null
                ? HumidityLevel.NOT_SPECIFIED
                : humidityLevel;
        species.baseIntervalDays = baseIntervalDays;
        species.idealLocationDetail = idealLocationDetail;
        species.preferredTemperatureRange = preferredTemperatureRange;
        species.wateringIntervalPractice = wateringIntervalPractice;
        species.wateringCheckAlternative = wateringCheckAlternative;
        species.description = description;
        species.careNote = careNote;
        species.creationDateTime = LocalDateTime.now();
        species.updateDateTime = LocalDateTime.now();
        species.createdBy = userName;
        species.updatedBy = userName;
        return species;
    }

    public String getSpeciesId() {
        return speciesId;
    }

    public void setSpeciesId(String speciesId) {
        this.speciesId = speciesId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getBotanicalName() {
        return botanicalName;
    }

    public void setBotanicalName(String botanicalName) {
        this.botanicalName = botanicalName;
    }

    public List<PlantSpeciesSynonyms> getSynonyms() {
        return synonyms;
    }

    public void setSynonyms(List<PlantSpeciesSynonyms> synonyms) {
        this.synonyms = synonyms;
    }

    public String getFamily() {
        return family;
    }

    public void setFamily(String family) {
        this.family = family;
    }

    public LightLevel getLightLevel() {
        return lightLevel;
    }

    public void setLightLevel(LightLevel lightLevel) {
        this.lightLevel = lightLevel;
    }

    public TemperatureLevel getTemperatureLevel() {
        return temperatureLevel;
    }

    public void setTemperatureLevel(TemperatureLevel temperatureLevel) {
        this.temperatureLevel = temperatureLevel;
    }

    public HumidityLevel getHumidityLevel() {
        return humidityLevel;
    }

    public void setHumidityLevel(HumidityLevel humidityLevel) {
        this.humidityLevel = humidityLevel == null
                ? HumidityLevel.NOT_SPECIFIED
                : humidityLevel;
    }

    public Integer getBaseIntervalDays() {
        return baseIntervalDays;
    }

    public void setBaseIntervalDays(Integer baseIntervalDays) {
        this.baseIntervalDays = baseIntervalDays;
    }

    public String getIdealLocationDetail() {
        return idealLocationDetail;
    }

    public void setIdealLocationDetail(String idealLocationDetail) {
        this.idealLocationDetail = idealLocationDetail;
    }

    public String getPreferredTemperatureRange() {
        return preferredTemperatureRange;
    }

    public void setPreferredTemperatureRange(String preferredTemperatureRange) {
        this.preferredTemperatureRange = preferredTemperatureRange;
    }

    public String getWateringIntervalPractice() {
        return wateringIntervalPractice;
    }

    public void setWateringIntervalPractice(String wateringIntervalPractice) {
        this.wateringIntervalPractice = wateringIntervalPractice;
    }

    public String getWateringCheckAlternative() {
        return wateringCheckAlternative;
    }

    public void setWateringCheckAlternative(String wateringCheckAlternative) {
        this.wateringCheckAlternative = wateringCheckAlternative;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCareNote() {
        return careNote;
    }

    public void setCareNote(String careNote) {
        this.careNote = careNote;
    }

    public LocalDateTime getCreationDateTime() {
        return creationDateTime;
    }

    public void setCreationDateTime(LocalDateTime creationDateTime) {
        this.creationDateTime = creationDateTime;
    }

    public LocalDateTime getUpdateDateTime() {
        return updateDateTime;
    }

    public void setUpdateDateTime(LocalDateTime updateDateTime) {
        this.updateDateTime = updateDateTime;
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

    public List<PlantSpeciesSource> getSources() {
        return sources;
    }

    public void setSources(List<PlantSpeciesSource> sources) {
        this.sources = sources;
    }

    @Override
    public String toString() {
        return "PlantSpecies{" +
                "speciesId='" + speciesId + '\'' +
                ", name='" + name + '\'' +
                ", botanicalName='" + botanicalName + '\'' +
                ", synonyms=" + synonyms +
                ", family='" + family + '\'' +
                ", lightLevel=" + lightLevel +
                ", temperatureLevel=" + temperatureLevel +
                ", humidityLevel=" + humidityLevel +
                ", baseIntervalDays=" + baseIntervalDays +
                ", idealLocationDetail='" + idealLocationDetail + '\'' +
                ", preferredTemperatureRange='" + preferredTemperatureRange + '\'' +
                ", wateringIntervalPractice='" + wateringIntervalPractice + '\'' +
                ", wateringCheckAlternative='" + wateringCheckAlternative + '\'' +
                ", description='" + description + '\'' +
                ", careNote='" + careNote + '\'' +
                ", creationDateTime=" + creationDateTime +
                ", updateDateTime=" + updateDateTime +
                ", createdBy='" + createdBy + '\'' +
                ", updatedBy='" + updatedBy + '\'' +
                ", sources=" + sources +
                '}';
    }
}
