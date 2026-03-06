package org.example.models;

import java.time.LocalDateTime;

public record MeteoPoint(LocalDateTime date, double temperatureC, double humidite) {}
