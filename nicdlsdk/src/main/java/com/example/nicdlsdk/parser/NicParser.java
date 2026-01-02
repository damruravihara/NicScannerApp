package com.example.nicdlsdk.parser;

import java.util.Calendar;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class NicParser {

    private static final int[] DAYS_IN_MONTH = {31, 29, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31};

    public static ParsedData parse(String nic) {
        if (nic == null) return null;
        nic = nic.toUpperCase().replaceAll("[^A-Z0-9]", "");

        boolean isOldFormat = nic.length() == 10 && (nic.endsWith("V") || nic.endsWith("X"));
        boolean isNewFormat = nic.length() == 12 && nic.matches("\\d+");

        if (!isOldFormat && !isNewFormat) return null;

        String birthYear;
        int days;

        if (isOldFormat) {
            birthYear = "19" + nic.substring(0, 2);
            days = Integer.parseInt(nic.substring(2, 5));
        } else {
            birthYear = nic.substring(0, 4);
            days = Integer.parseInt(nic.substring(4, 7));
        }

        String gender = "Male";
        if (days > 500) {
            gender = "Female";
            days = days - 500;
        }

        String dob = calculateDob(Integer.parseInt(birthYear), days);

        return new ParsedData(nic, dob, gender);
    }

    private static String calculateDob(int year, int dayOfYear) {
        // Validation for dayOfYear range
        if (dayOfYear < 1 || dayOfYear > 366) return null;

        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.YEAR, year);
        cal.set(Calendar.DAY_OF_YEAR, dayOfYear);

        // Manual Month/Day calculation if Calendar fails logic in old Android versions or leap years issues
        int month = 0;
        for (int d : DAYS_IN_MONTH) {
            if (dayOfYear <= d) break;
            dayOfYear -= d;
            month++;
        }

        // Format YYYY-MM-DD manually
        return year + "-" + String.format("%02d", month + 1) + "-" + String.format("%02d", dayOfYear);
    }

    public static class ParsedData {
        public String nic;
        public String dob;
        public String gender;

        public ParsedData(String nic, String dob, String gender) {
            this.nic = nic;
            this.dob = dob;
            this.gender = gender;
        }
    }
}