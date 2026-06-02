package org.agro.agriculturesystem.random_forest;

import java.util.HashMap;
import java.util.Map;

public class LabelEncoder {

    private Map<String,Integer> map =
            new HashMap<>();

    public int encode(String value) {

        if(!map.containsKey(value)) {
            map.put(value,map.size());
        }

        return map.get(value);
    }
}
