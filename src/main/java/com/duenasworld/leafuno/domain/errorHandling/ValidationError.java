package com.duenasworld.leafuno.domain.errorHandling;

public record ValidationError(String field, UserCode code) {
}