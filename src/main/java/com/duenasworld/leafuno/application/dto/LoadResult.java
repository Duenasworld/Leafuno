package com.duenasworld.leafuno.application.dto;

import com.duenasworld.leafuno.domain.errorHandling.UserMessage;

import java.util.List;

/** Groups successfully loaded items with any recoverable messages from the same load operation. */
public record LoadResult<T>(List<T> items, List<UserMessage> messages) { }
