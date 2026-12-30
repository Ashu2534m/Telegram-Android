package org.telegram.messenger;

/**
 * Estimates approximate Telegram account registration month/year from numeric user IDs
 * by interpolating between known historical user ID milestones (2013 through 2026).
 */
public final class AccountDateEstimator {

    private static final String[] MONTHS = {
        "Jan", "Feb", "Mar", "Apr", "May", "Jun",
        "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
    };

    private static final class Milestone {
        final long userId;
        final int year;
        final int month; // 1-12

        Milestone(long userId, int year, int month) {
            this.userId = userId;
            this.year = year;
            this.month = month;
        }

        int totalMonths() {
            return year * 12 + (month - 1);
        }
    }

    private static final Milestone[] MILESTONES = new Milestone[] {
        new Milestone(2768409L, 2013, 10),
        new Milestone(10000000L, 2013, 11),
        new Milestone(50000000L, 2014, 4),
        new Milestone(100000000L, 2014, 12),
        new Milestone(150000000L, 2015, 8),
        new Milestone(220000000L, 2016, 5),
        new Milestone(330000000L, 2017, 2),
        new Milestone(460000000L, 2017, 12),
        new Milestone(600000000L, 2018, 8),
        new Milestone(800000000L, 2019, 5),
        new Milestone(1050000000L, 2020, 2),
        new Milestone(1400000000L, 2020, 10),
        new Milestone(1850000000L, 2021, 7),
        new Milestone(5200000000L, 2022, 3),
        new Milestone(5800000000L, 2022, 12),
        new Milestone(6400000000L, 2023, 9),
        new Milestone(7000000000L, 2024, 5),
        new Milestone(7600000000L, 2025, 1),
        new Milestone(8200000000L, 2025, 9),
        new Milestone(8800000000L, 2026, 6)
    };

    private AccountDateEstimator() {
    }

    public static String estimate(long userId) {
        if (userId <= 0) {
            return "Unknown";
        }

        Milestone first = MILESTONES[0];
        if (userId <= first.userId) {
            return "< " + formatMonthYear(first.year, first.month);
        }

        Milestone last = MILESTONES[MILESTONES.length - 1];
        if (userId >= last.userId) {
            return "> " + formatMonthYear(last.year, last.month);
        }

        for (int i = 0; i < MILESTONES.length - 1; i++) {
            Milestone low = MILESTONES[i];
            Milestone high = MILESTONES[i + 1];
            if (userId >= low.userId && userId <= high.userId) {
                double spanIds = (double) (high.userId - low.userId);
                double ratio = spanIds > 0 ? (userId - low.userId) / spanIds : 0.0;
                int lowMonths = low.totalMonths();
                int highMonths = high.totalMonths();
                int estimatedTotalMonths = (int) Math.round(lowMonths + ratio * (highMonths - lowMonths));
                int year = estimatedTotalMonths / 12;
                int month = (estimatedTotalMonths % 12) + 1;
                return "~" + formatMonthYear(year, month);
            }
        }

        return "Unknown";
    }

    private static String formatMonthYear(int year, int month) {
        int index = Math.max(0, Math.min(11, month - 1));
        return MONTHS[index] + " " + year;
    }
}
