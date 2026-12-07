package net.chaimae.model;

import java.util.Objects;

public record Site(String code, String nom, Type type) {
    public enum Type { DEPOT, CENTRE_TRI, POINT_RELAIS }

    public Site {
        Objects.requireNonNull(code);
        Objects.requireNonNull(nom);
        Objects.requireNonNull(type);
    }
}
