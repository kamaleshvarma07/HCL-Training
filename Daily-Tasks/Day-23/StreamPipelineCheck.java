import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

class StreamPipelineCheck {
    enum Status { PAID, PENDING, CANCELLED }

    record Order(String buyer, Status status, BigDecimal amount) {
        Order(String buyer, Status status, String amount) {
            this(buyer, status, new BigDecimal(amount));
        }

        boolean paid() {
            return status == Status.PAID;
        }
    }

    public static void main(String[] args) {
        var orders = List.of(
                new Order("Drew", Status.PAID, "6.00"),
                new Order("Ada", Status.PAID, "0.10"),
                new Order("Ada", Status.PAID, "0.20"),
                new Order("Ada", Status.PENDING, "9.00"),
                new Order("Ben", Status.PAID, "10.00"),
                new Order("Cy", Status.CANCELLED, "50.00"),
                new Order("Drew", Status.PAID, "4.01"));

        var totals = orders.stream().filter(Order::paid).collect(Collectors.groupingBy(
                Order::buyer, Collectors.reducing(BigDecimal.ZERO, Order::amount, BigDecimal::add)));
        expect("D1 exact totals", Map.of("Ada", new BigDecimal("0.30"),
                "Ben", new BigDecimal("10.00"), "Drew", new BigDecimal("10.01")), totals);

        var names = orders.stream().filter(Order::paid).map(Order::buyer).distinct().sorted().toList();
        expect("D2 distinct sorted buyers", List.of("Ada", "Ben", "Drew"), names);

        expect("D3 counts", Map.of(true, 5L, false, 2L), countByPaidStatus(orders));
        expect("D3 missing status", Map.of(true, 1L, false, 0L), countByPaidStatus(List.of(orders.getFirst())));
        expect("D3 empty input", Map.of(true, 0L, false, 0L), countByPaidStatus(List.of()));
    }

    private static Map<Boolean, Long> countByPaidStatus(List<Order> orders) {
        return orders.stream().collect(Collectors.partitioningBy(Order::paid, Collectors.counting()));
    }

    private static void expect(String label, Object expected, Object actual) {
        if (!expected.equals(actual)) {
            throw new AssertionError(label + " expected " + expected + ", got " + actual);
        }
        System.out.println("PASS " + label + " " + actual);
    }
}
