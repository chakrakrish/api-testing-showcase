package io.github.chakrakrish.conduit.model;

import java.util.Map;

/** The Conduit API wraps every body in one named key, e.g. {"user": {...}} or {"article": {...}}. */
public final class Envelope {
    private Envelope() {}

    public static Map<String, Object> of(String key, Object value) {
        return Map.of(key, value);
    }
}
