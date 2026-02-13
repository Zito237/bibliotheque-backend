package com.example.bibliotheque_backend.common.util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

public class DateUtil {

    public static final int LOAN_DURATION_DAYS = 14;
    public static final int LOAN_EXTENSION_DAYS = 14;
    public static final int RESERVATION_EXPIRATION_DAYS = 7;
    public static final double DAILY_PENALTY_RATE = 0.50;

    public static LocalDate calculateDueDate(LocalDate startDate) {
        return startDate.plusDays(LOAN_DURATION_DAYS);
    }

    public static LocalDate calculateExtensionDate(LocalDate currentDueDate) {
        return currentDueDate.plusDays(LOAN_EXTENSION_DAYS);
    }

    public static LocalDate calculateReservationExpirationDate(LocalDate reservationDate) {
        return reservationDate.plusDays(RESERVATION_EXPIRATION_DAYS);
    }

    public static long calculateDaysOverdue(LocalDate dueDate, LocalDate returnDate) {
        if (returnDate == null) {
            return ChronoUnit.DAYS.between(dueDate, LocalDate.now());
        }
        return ChronoUnit.DAYS.between(dueDate, returnDate);
    }

    public static double calculatePenalty(LocalDate dueDate, LocalDate returnDate) {
        long daysOverdue = calculateDaysOverdue(dueDate, returnDate);
        return daysOverdue > 0 ? daysOverdue * DAILY_PENALTY_RATE : 0;
    }

    public static boolean isOverdue(LocalDate dueDate) {
        return dueDate.isBefore(LocalDate.now());
    }

    public static String formatDate(LocalDate date) {
        return date.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
    }

    public static String formatDateTime(LocalDateTime dateTime) {
        return dateTime.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"));
    }
}