package domain.report;

import java.time.YearMonth;

/**
 * The number of friendships created in a month (used in the statistics report).
 * @param month the month (year and month)
 * @param count how many friendships were created in that month
 */
public record MonthCount(YearMonth month, long count) {
}
