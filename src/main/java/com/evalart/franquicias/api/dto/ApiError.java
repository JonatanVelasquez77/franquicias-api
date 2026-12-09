package com.evalart.franquicias.api.dto;

import java.util.Map;

public record ApiError(String code, String message, Map<String, String> fields) {
}
