package com.presensi.service;

import java.time.LocalDate;

public record CalendarDayDto(
        int dayNumber,
        LocalDate date,
        String statusCode,
        String detailText
) {
}
