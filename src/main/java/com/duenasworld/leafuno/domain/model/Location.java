package com.duenasworld.leafuno.domain.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

/**
 * Represents a specific place in a room where one or more plants can be kept.
 * It stores the manually selected light and temperature conditions of that place.
 *
 * @author Patricia Lüthi
 */
public class Location {

    private String id;                          // Stable identifier used by plants to refer to this location.
    private String roomName;                    // Name of the room, for example "Living room".
    private String spotName;                    // Specific spot within the room, for example "Left windowsill".
    private LightLevel lightLevel;              // Actual light category at this location.
    private TemperatureLevel temperatureLevel;  // Actual temperature category at this location.
    private String locationNotes;               // Optional notes entered by the user.
    private LocalDateTime creationDateTime;     // Local date and time when the location record was created.
    private LocalDateTime changeDateTime;       // Local date and time when the location record was last changed.
    private String createdBy;                   // User who created the location.
    private String updatedBy;                   // User who last updated the location.


    /**
     * Creates an empty location for restoring stored data.
     */
    public Location() {
    }

    /**
     * Creates a location and assigns it a new unique identifier.
     *
     * @param roomName the name of the room
     * @param spotName the specific spot within the room
     * @param lightLevel the manually selected light category at the spot
     * @param temperatureLevel the manually selected temperature category at the spot
     * @param locationNotes optional notes about the location
     * @param userName the user who created the location
     * Creation and change timestamps are set when the location is created.
     * @return the newly created location with a generated identifier
     */

    public static Location createNew(
            String roomName,
            String spotName,
            LightLevel lightLevel,
            TemperatureLevel temperatureLevel,
            String locationNotes,
            String userName
    ) {
        Location location = new Location();
        location.id = UUID.randomUUID().toString();
        location.roomName = roomName;
        location.spotName = spotName;
        location.lightLevel = lightLevel;
        location.temperatureLevel = temperatureLevel;
        location.locationNotes = locationNotes;
        location.creationDateTime = LocalDateTime.now();
        location.changeDateTime = LocalDateTime.now();
        location.createdBy = userName;
        location.updatedBy = userName;
        return location;
    }

    public String getId() {
        return id;
    }

    /**
     * Restores the identifier from stored data.
     * New locations should be created with {@link #createNew(String, String, LightLevel, TemperatureLevel, String, String)}.
     *
     * @param id the identifier read from stored data
     */
    public void setId(String id) {
        this.id = id;
    }

    public String getRoomName() {
        return roomName;
    }

    public void setRoomName(String roomName) {
        this.roomName = roomName;
    }

    public String getSpotName() {
        return spotName;
    }

    public void setSpotName(String spotName) {
        this.spotName = spotName;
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

    public String getLocationNotes() {
        return locationNotes;
    }

    public void setLocationNotes(String locationNotes) {
        this.locationNotes = locationNotes;
    }

    @Override
    public String toString() {
        return "Location{" +
                "plantId='" + id + '\'' +
                ", roomName='" + roomName + '\'' +
                ", spotName='" + spotName + '\'' +
                ", lightLevel=" + lightLevel +
                ", temperatureLevel=" + temperatureLevel +
                ", locationNotes='" + locationNotes + '\'' +
                ", creationDateTime=" + creationDateTime +
                ", changeDateTime=" + changeDateTime +
                ", createdBy='" + createdBy + '\'' +
                ", updatedBy='" + updatedBy + '\'' +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Location location = (Location) o;
        return Objects.equals(getId(), location.getId()) && Objects.equals(getRoomName(), location.getRoomName()) && Objects.equals(getSpotName(), location.getSpotName()) && getLightLevel() == location.getLightLevel() && getTemperatureLevel() == location.getTemperatureLevel();
    }

    @Override
    public int hashCode() {
        return Objects.hash(getId(), getRoomName(), getSpotName(), getLightLevel(), getTemperatureLevel());
    }
}
