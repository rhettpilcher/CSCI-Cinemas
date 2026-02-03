package com.csci4050.csci_cinemas.model.data.embeddable;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

/**
 * A movie genre
 */
public enum MovieGenre {
    ACTION,
    COMEDY,
    DOCUMENTARY,
    DRAMA,
    FANTASY,
    HORROR,
    MUSICAL,
    MYSTERY,
    ROMANCE,
    SCIFI,
    THRILLER,
    WESTERN,
    ADVENTURE,
    ANIMATION;

    private static Map<String, MovieGenre> namesMap = new HashMap<>();

    static {
        namesMap.put("Action", ACTION);
        namesMap.put("Comedy", COMEDY);
        namesMap.put("Documentary", DOCUMENTARY);
        namesMap.put("Drama", DRAMA);
        namesMap.put("Fantasy", FANTASY);
        namesMap.put("Horror", HORROR);
        namesMap.put("Musical", MUSICAL);
        namesMap.put("Mystery", MYSTERY);
        namesMap.put("Romance", ROMANCE);
        namesMap.put("Sci-Fi", SCIFI);
        namesMap.put("Thriller", THRILLER);
        namesMap.put("Western", WESTERN);
        namesMap.put("Adventure", ADVENTURE);
        namesMap.put("Animation", ANIMATION);
    }

    @JsonCreator
    public static MovieGenre forValue(String value) {
        return namesMap.get(value);
    }

    @JsonValue
    public String toValue() {
        for (Entry<String, MovieGenre> entry : namesMap.entrySet()) {
            if (entry.getValue() == this)
                return entry.getKey();
        }

        return null; // or fail
    }

    public static List<String> getNames() {
        return namesMap.keySet().stream().toList();
    }
}
