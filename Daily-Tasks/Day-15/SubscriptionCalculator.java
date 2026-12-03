import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

public final class SubscriptionCalculator {
    private static final ZoneId IST = ZoneId.of("Asia/Kolkata");
    private static final ZoneId UTC = ZoneId.of("UTC");
    private static final DateTimeFormatter DISPLAY =
            DateTimeFormatter.ofPattern("dd MMM uuuu HH:mm z", Locale.ENGLISH);
    enum Status { NOT_STARTED, ACTIVE, GRACE, EXPIRED }

    record Plan(Period term, int graceDays) {
        Plan {
            if (term.isZero() || term.isNegative() || graceDays < 0) {
                throw new IllegalArgumentException("Positive term and nonnegative grace required");
            }
        }
    }

    record Subscription(LocalDate start, String planCode) { }

    record Result(LocalDate expiry, LocalDate graceEnd, long remainingDays, Status status) { }

    static Result evaluate(LocalDate start, Plan plan, LocalDate today) {
        LocalDate expiry = start.plus(plan.term());
        LocalDate graceEnd = expiry.plusDays(plan.graceDays());
        long days = Math.max(0, ChronoUnit.DAYS.between(today, expiry));
        Status status;
        if (today.isBefore(start)) status = Status.NOT_STARTED;
        else if (today.isBefore(expiry)) status = Status.ACTIVE;
        else if (today.isBefore(graceEnd)) status = Status.GRACE;
        else status = Status.EXPIRED;
        return new Result(expiry, graceEnd, days, status);
    }

    // The previous lookup contract used a null sentinel. Optional exposes absence to callers.
    record Lookup(Map<String, Subscription> subscriptions, Map<String, Plan> plans) {
        Lookup {
            subscriptions = Map.copyOf(subscriptions);
            plans = Map.copyOf(plans);
        }

        Optional<Subscription> findById(String id) {
            return Optional.ofNullable(subscriptions.get(Objects.requireNonNull(id, "subscription ID")));
        }

        Optional<Plan> findPlan(String code) {
            return Optional.ofNullable(plans.get(Objects.requireNonNull(code, "plan code")));
        }
    }

    static final class SubscriptionNotFound extends RuntimeException {
        private static final long serialVersionUID = 1L;
        SubscriptionNotFound(String id) {
            super("No subscription with ID " + id);
        }
    }

    public static void main(String[] args) {
        LocalDate start = LocalDate.parse("2026-01-31");
        Plan monthly = new Plan(Period.ofMonths(1), 3);
        Lookup lookup = new Lookup(Map.of("S-01", new Subscription(start, "monthly")),
                Map.of("monthly", monthly));
        var subscription = lookup.findById("S-01")
                .orElseThrow(() -> new SubscriptionNotFound("S-01"));
        var plan = lookup.findById("S-01").map(Subscription::planCode).flatMap(lookup::findPlan)
                .orElseThrow();
        check(lookup.findById("missing").equals(Optional.empty()), "empty lookup");
        checkMissing(lookup);
        checkDefaults(Optional.of(subscription.planCode()));
        checkDates(start, plan);
        ZonedDateTime ist = LocalDateTime.of(2026, 1, 1, 1, 0).atZone(IST);
        ZonedDateTime utc = ist.withZoneSameInstant(UTC);
        check(utc.toLocalDate().equals(LocalDate.of(2025, 12, 31)), "UTC date rollover");
        Duration elapsed = Duration.between(ist, utc.plusHours(24));
        check(elapsed.equals(Duration.ofHours(24)), "same instant and elapsed duration");
        System.out.println("IST " + DISPLAY.format(ist) + " | UTC " + DISPLAY.format(utc));
        System.out.println("Elapsed duration: " + elapsed);
        System.out.println("PASS: Optional, date boundaries, invalid dates and time zone conversion");
    }

    private static void checkDates(LocalDate start, Plan monthly) {
        Result active = evaluate(start, monthly, LocalDate.of(2026, 2, 1));
        check(active.status() == Status.ACTIVE && active.remainingDays() == 27
                && active.expiry().equals(LocalDate.of(2026, 2, 28)), "active and month end");
        check(evaluate(start, monthly, start.minusDays(1)).status() == Status.NOT_STARTED, "before start");
        check(evaluate(start, monthly, active.expiry()).status() == Status.GRACE, "expiry boundary");
        check(evaluate(start, monthly, active.graceEnd().minusDays(1)).status() == Status.GRACE,
                "last grace day");
        check(evaluate(start, monthly, active.graceEnd()).status() == Status.EXPIRED, "grace boundary");
        check(evaluate(start, monthly, active.graceEnd().plusDays(1)).remainingDays() == 0,
                "expired days are zero");
        check(evaluate(LocalDate.of(2028, 1, 31), monthly, LocalDate.of(2028, 2, 1))
                .expiry().equals(LocalDate.of(2028, 2, 29)), "leap-year month end");
        try {
            LocalDate.parse("2026-02-29");
            throw new AssertionError("Expected invalid date");
        } catch (DateTimeParseException expected) {
            System.out.println("Rejected invalid non-leap date.");
        }
        System.out.println("Monthly term " + monthly.term() + " | " + active);
    }

    private static void checkMissing(Lookup lookup) {
        try {
            lookup.findById("missing").orElseThrow(() -> new SubscriptionNotFound("missing"));
            throw new AssertionError("Expected missing lookup failure");
        } catch (SubscriptionNotFound expected) {
            System.out.println(expected.getMessage());
        }
    }

    private static void checkDefaults(Optional<String> planCode) {
        AtomicInteger calls = new AtomicInteger();
        java.util.function.Supplier<String> fallback = () -> {
            calls.incrementAndGet();
            return "default";
        };
        check(planCode.orElse(fallback.get()).equals("monthly") && calls.get() == 1, "eager fallback");
        check(planCode.orElseGet(fallback).equals("monthly") && calls.get() == 1, "lazy present fallback");
        check(Optional.<String>empty().orElseGet(fallback).equals("default") && calls.get() == 2,
                "lazy empty fallback");
    }

    private static void check(boolean condition, String test) {
        if (!condition) throw new AssertionError(test);
    }
}
