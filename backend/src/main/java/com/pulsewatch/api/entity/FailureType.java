package com.pulsewatch.api.entity;

public enum FailureType {
    HTTP_5XX,
    UNEXPECTED_STATUS,
    LATENCY_THRESHOLD,
    TIMEOUT,
    UNREACHABLE,
    CLIENT_ERROR
}
