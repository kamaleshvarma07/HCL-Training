import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public final class SalesAnalytics {
    enum Status { PAID, PENDING }
    record Product(String name, String category, double price) { }
    record Order(int id, String customer, Status status, List<Product> items) {
        double revenue() {
            return items.stream().mapToDouble(Product::price).sum();
        }
    }

    public static void main(String[] args) {
        List<Order> orders = sampleOrders();
        List<Order> paid = orders.stream().filter(order -> order.status() == Status.PAID).toList();
        var categoryRevenue = paid.stream().flatMap(order -> order.items().stream())
                .collect(Collectors.groupingBy(Product::category, TreeMap::new,
                        Collectors.summingDouble(Product::price)));
        var customerTotals = paid.stream().collect(Collectors.toMap(Order::customer, Order::revenue,
                Double::sum));
        var highest = customerTotals.entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue(Comparator.reverseOrder())
                        .thenComparing(Map.Entry.comparingByKey()))
                .limit(3).toList();
        var byStatus = orders.stream().collect(Collectors.partitioningBy(
                order -> order.status() == Status.PAID));
        var basket = orders.stream().collect(Collectors.summarizingInt(order -> order.items().size()));
        String products = orders.stream().flatMap(order -> order.items().stream()).map(Product::name)
                .distinct().sorted().collect(Collectors.joining(", "));
        double revenue = paid.stream().map(Order::revenue).reduce(0.0, Double::sum);
        double groupedRevenue = categoryRevenue.values().stream().mapToDouble(Double::doubleValue).sum();
        long paidCount = paid.stream().count();
        check(orders.size() == 1_000 && paidCount == 800 && byStatus.get(false).size() == 200,
                "fixed dataset and partitions");
        check(Math.abs(revenue - groupedRevenue) < 0.000001 && highest.size() == 3,
                "revenue reconciles and ranking has three customers");
        check(basket.getMin() == 1 && basket.getMax() == 5 && !products.isBlank()
                && paid.stream().anyMatch(order -> order.customer().equals("Customer 002")),
                "basket size and product list");
        System.out.println("Paid revenue by category: " + categoryRevenue);
        System.out.println("Top 3 paid customers: " + highest);
        System.out.println("Orders by status: paid=" + paidCount + ", pending=" + byStatus.get(false).size());
        System.out.println("Average items per order: " + basket.getAverage());
        System.out.println("Products: " + products);
        System.out.println("Paid revenue total: " + revenue);
        demonstrateLaziness(orders);
        timeMapping(orders);
        System.out.println("PASS: dataset, report reconciliation, partitions and equivalent mapping results");
    }

    private static List<Order> sampleOrders() {
        var random = new Random(2026);
        var catalog = List.of(new Product("Notebook", "Stationery", 4.25),
                new Product("Pen set", "Stationery", 6.50), new Product("Lamp", "Home", 20.00),
                new Product("USB cable", "Electronics", 7.75), new Product("Mug", "Home", 9.50));
        return IntStream.rangeClosed(1, 1_000).mapToObj(id -> {
            String customer = String.format(java.util.Locale.ROOT, "Customer %03d", id % 80 + 1);
            Status status = id % 5 == 0 ? Status.PENDING : Status.PAID;
            List<Product> items = IntStream.range(0, random.nextInt(5) + 1)
                    .mapToObj(index -> catalog.get(random.nextInt(catalog.size()))).toList();
            return new Order(id, customer, status, items);
        }).toList();
    }

    private static void demonstrateLaziness(List<Order> orders) {
        Function<Order, Integer> observe = order -> {
            System.out.println("Mapping order " + order.id());
            return order.id();
        };
        var lazy = orders.stream().map(observe).limit(1);
        System.out.println("Pipeline built; consuming it now");
        check(lazy.findFirst().orElseThrow() == 1, "first mapped order");
    }

    private static void timeMapping(List<Order> orders) {
        orders.stream().mapToLong(SalesAnalytics::work).sum();
        orders.parallelStream().mapToLong(SalesAnalytics::work).sum();
        long start = System.nanoTime();
        long sequential = orders.stream().mapToLong(SalesAnalytics::work).sum();
        long middle = System.nanoTime();
        long parallel = orders.parallelStream().mapToLong(SalesAnalytics::work).sum();
        long finish = System.nanoTime();
        check(sequential == parallel, "sequential and parallel checksum");
        System.out.printf(java.util.Locale.ROOT, "Checksum %d; sequential %.3f ms; parallel %.3f ms%n",
                sequential, (middle - start) / 1e6, (finish - middle) / 1e6);
    }

    private static long work(Order order) {
        long value = order.id();
        for (int step = 0; step < 50_000; step++) {
            value = Long.rotateLeft(value * 31 ^ step, 7);
        }
        return value;
    }

    private static void check(boolean condition, String subject) {
        if (!condition) throw new AssertionError(subject);
    }
}
