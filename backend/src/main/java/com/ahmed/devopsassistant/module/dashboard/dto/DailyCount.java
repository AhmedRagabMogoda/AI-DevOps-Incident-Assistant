package com.ahmed.devopsassistant.module.dashboard.dto;

import java.time.LocalDate;

public record DailyCount(LocalDate date, long count) {
}
