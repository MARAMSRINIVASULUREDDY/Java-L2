package com.wipro.bank.util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class DateUtil {
    private static final DateTimeFormatter DOB_FORMATTER = DateTimeFormatter.ofPattern("dd-MM-yyyy");
    private static final DateTimeFormatter ACCOUNT_NO_FORMATTER = DateTimeFormatter.ofPattern("MMddHHmmssSSSSSSS");
    private static final DateTimeFormatter REPORT_FORMATTER = DateTimeFormatter.ofPattern("dd MMM yyyy h:mm a");

    public static LocalDate parseDOB(String dobStr) throws DateTimeParseException {
        return LocalDate.parse(dobStr.trim(), DOB_FORMATTER);
    }

    public static long generateAccountNumber() {
        String accNoStr = LocalDateTime.now().format(ACCOUNT_NO_FORMATTER);
        return Long.parseLong(accNoStr);
    }

    public static String formatReportDate(LocalDateTime dateTime) {
        if (dateTime == null) return "N/A";
        return dateTime.format(REPORT_FORMATTER);
    }
}
