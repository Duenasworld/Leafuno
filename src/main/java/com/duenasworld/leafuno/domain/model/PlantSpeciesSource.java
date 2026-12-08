package com.duenasworld.leafuno.domain.model;

/**
 * Stores the name and URL of an external reference used to prepare a plant species entry.
 * @author Patricia Lüthi
 */
public class PlantSpeciesSource {
    private String name;
    private String url;

    public PlantSpeciesSource() {
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    @Override
    public String toString() {
        return "PlantSpeciesSource{" +
                "name='" + name + '\'' +
                ", url='" + url + '\'' +
                '}';
    }
}
