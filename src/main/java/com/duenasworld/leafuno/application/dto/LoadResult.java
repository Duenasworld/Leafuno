package com.duenasworld.leafuno.application.dto;

import com.duenasworld.leafuno.domain.errorHandling.UserMessage;

import java.util.List;

public record LoadResult<T>(List<T> items, List<UserMessage> messages) { }