package com.duenasworld.leafuno.domain.model;

/**
 * Stores the name and URL of an external reference used to prepare a plant species entry.
 * @author Patricia Lüthi
 */
public class PlantSpeciesSynonyms {
    private String synName;


    public PlantSpeciesSynonyms() {
    }

    public String getName() {
        return synName;
    }

    public void setName(String synName) {
        this.synName = synName;
    }

    @Override
    public String toString() {
        return "PlantSpeciesSynonyms{" +
                "synName='" + synName + '\'' +
                '}';
    }
}
