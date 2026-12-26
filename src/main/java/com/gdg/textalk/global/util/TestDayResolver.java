package com.gdg.textalk.global.util;

import java.time.DayOfWeek;
import java.time.LocalDate;

public final class TestDayResolver {

    private static final int MONTHLY_TEST_DAY = 27;

    private TestDayResolver() {
    }

    public static String resolve(LocalDate date) {
        if (date.getDayOfMonth() == MONTHLY_TEST_DAY) {
            return "MONTHLY";
        }
        if (date.getDayOfWeek() == DayOfWeek.SUNDAY) {
            return "WEEKLY";
        }
        return null;
    }
}
