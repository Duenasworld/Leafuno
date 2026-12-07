package com.duenasworld.leafuno.domain.model;

/**
 * holds the external source references from where we got the basic / initial information
 * for the plant species catalogue
 * @author Patricia Lüthi
 */
public class PlantSource {
    private String name;
    private String url;

    public PlantSource() {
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
        return "PlantSource{" +
                "name='" + name + '\'' +
                ", url='" + url + '\'' +
                '}';
    }
}
