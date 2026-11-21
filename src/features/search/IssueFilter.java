package features.search;

import model.Issue;
import model.Urgency;

import java.util.ArrayList;
import java.util.List;

/**
 * OWNER: Nikoli. The search/filter/sort LOGIC, no Swing in here.
 * Keeping it separate means you can test it with a simple main() and Frank's table just calls it.
 */
public final class IssueFilter {
    private IssueFilter() {}

    public enum Sort { PRIORITY, DATE }

    /**
     * @param keyword  matches room, problem, description OR category label; case-insensitive; blank = everything
     * @param urgency  null = All
     * @param sort     PRIORITY: Critical first, then not-fixed before fixed, then newest.
     *                 DATE: newest dateReported first.
     * @return a NEW list; never modify the input list
     */
    public static List<Issue> apply(List<Issue> issues, String keyword, Urgency urgency, Sort sort) {
        // TODO (Nikoli): filter by keyword and urgency, then sort.
        // For now it returns everything unchanged so Frank's table has data to show.
        return new ArrayList<>(issues);
    }
}