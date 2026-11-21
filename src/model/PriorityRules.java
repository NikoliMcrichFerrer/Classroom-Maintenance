package model;

import java.util.Locale;

/**
 * "The system sets the priority automatically" (from the design).
 * Starts from the category's default, then raises it if the text mentions danger.
 * Shared by the Report screen (live preview) and anything that re-scores an issue.
 * Want different rules? Ask the team leader; keep them in this one place.
 */

public final class PriorityRules {
    private PriorityRules() {}

    private static final String[] CRITICAL_WORDS = {
        "spark", "smoke", "fire", "burn", "exposed wire", "electric shock", "shock", "flood", "gas", "collapsed"
    };
    private static final String[] HIGH_WORDS = {
        "not working", "will not turn on", "won't turn on", "dead", "broken", "leak", "no power", "cannot use"
    };

    public static final class Result {
        public final Urgency urgency;
        public final String reason;
        Result(Urgency urgency, String reason) { this.urgency = urgency; this.reason = reason; }
    }

    public static Result evaluate(Category category, String problem, String description) {
        if (category == null) return new Result(Urgency.LOW, "Pick a category to see the priority.");
        String text = ((problem == null ? "" : problem) + " " + (description == null ? "" : description))
                .toLowerCase(Locale.ROOT);

        for (String w : CRITICAL_WORDS) {
            if (text.contains(w)) return new Result(Urgency.CRITICAL, "Mentions \"" + w + "\", which is a safety risk.");
        }
        Urgency base = category.getDefaultUrgency();
        if (base.compareTo(Urgency.HIGH) < 0) {
            for (String w : HIGH_WORDS) {
                if (text.contains(w)) return new Result(Urgency.HIGH, "Says \"" + w + "\", so it raises to High.");
            }
        }
        return new Result(base, category.getLabel() + " problems start at " + base + ".");
    }
}