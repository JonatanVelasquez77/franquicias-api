package com.evalart.franquicias.domain;

final class Names {

    private Names() {
    }

    static String normalized(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("El nombre es obligatorio");
        }
        String normalized = name.trim();
        if (normalized.length() > 150) {
            throw new IllegalArgumentException("El nombre no puede superar 150 caracteres");
        }
        return normalized;
    }
}
