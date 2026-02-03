package com.csci4050.csci_cinemas.model.data.embeddable;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

/**
 * An MPAAS-US Rating
 *
 * @see <a href="https://www.filmratings.com/RatingsGuide">...</a>
 */
public enum MpaaRating {
    G,
    PG,
    PG13,
    R,
    NC17;

    private static Map<String, MpaaRating> namesMap = new HashMap<>();

    static {
        namesMap.put("G", G);
        namesMap.put("PG", PG);
        namesMap.put("PG-13", PG13);
        namesMap.put("R", R);
        namesMap.put("NC-17", NC17);
    }

    @JsonCreator
    public static MpaaRating forValue(String value) {
        return namesMap.get(value);
    }

    @JsonValue
    public String toValue() {
        for (Entry<String, MpaaRating> entry : namesMap.entrySet()) {
            if (entry.getValue() == this)
                return entry.getKey();
        }

        return null; // or fail
    }

    public static List<String> getNames() {
        return namesMap.keySet().stream().toList();
    }
}
