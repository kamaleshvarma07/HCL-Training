import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public final class PriceAggregator {
    private static final class Supplier {
        private final String name;
        private final int delayMillis;
        private final Optional<BigDecimal> price;

        private Supplier(String name, int delayMillis, Optional<BigDecimal> price) {
            this.name = name;
            this.delayMillis = delayMillis;
            this.price = price;
        }

        BigDecimal fetch() throws InterruptedException {
            Thread.sleep(delayMillis);
            return price.orElseThrow(() -> new IllegalStateException(name + " unavailable"));
        }
    }

    public static void main(String[] args) throws InterruptedException {
        var suppliers = List.of(
                new Supplier("North", 1000, Optional.of(new BigDecimal("120.00"))),
                new Supplier("Central", 1500, Optional.empty()),
                new Supplier("South", 2000, Optional.of(new BigDecimal("95.50"))));

        long start = System.nanoTime();
        var sequential = new ArrayList<Optional<BigDecimal>>();
        for (Supplier supplier : suppliers) {
            try {
                sequential.add(Optional.of(supplier.fetch()));
            } catch (IllegalStateException failure) {
                sequential.add(Optional.empty());
            }
        }
        long sequentialMillis = elapsedMillis(start);

        try (var pool = Executors.newFixedThreadPool(suppliers.size())) {
            start = System.nanoTime();
            var callable = withCallable(suppliers, pool);
            long callableMillis = elapsedMillis(start);

            start = System.nanoTime();
            var async = withCompletableFuture(suppliers, pool);
            long asyncMillis = elapsedMillis(start);

            print("Sequential", suppliers, sequential, sequentialMillis);
            print("ExecutorService + Callable", suppliers, callable, callableMillis);
            print("CompletableFuture.allOf", suppliers, async, asyncMillis);

            var expected = List.of(Optional.of(new BigDecimal("120.00")),
                    Optional.empty(), Optional.of(new BigDecimal("95.50")));
            if (!expected.equals(sequential) || !expected.equals(callable) || !expected.equals(async)) {
                throw new IllegalStateException("The three strategies returned different or unexpected results.");
            }
        }
    }

    private static List<Optional<BigDecimal>> withCallable(List<Supplier> suppliers, ExecutorService pool)
            throws InterruptedException {
        List<Callable<BigDecimal>> calls = suppliers.stream()
                .<Callable<BigDecimal>>map(supplier -> supplier::fetch)
                .toList();
        var results = new ArrayList<Optional<BigDecimal>>();
        for (Future<BigDecimal> future : pool.invokeAll(calls)) {
            try {
                results.add(Optional.of(future.get()));
            } catch (ExecutionException failure) {
                if (!(failure.getCause() instanceof IllegalStateException)) {
                    throw new IllegalStateException("Unexpected supplier failure", failure.getCause());
                }
                results.add(Optional.empty());
            }
        }
        return results;
    }

    private static List<Optional<BigDecimal>> withCompletableFuture(
            List<Supplier> suppliers, ExecutorService pool) {
        var futures = suppliers.stream()
                .map(supplier -> CompletableFuture.supplyAsync(() -> fetchAsync(supplier), pool)
                        .thenApply(Optional::of)
                        .exceptionally(failure -> {
                            if (failure.getCause() instanceof IllegalStateException) {
                                return Optional.empty();
                            }
                            throw new IllegalStateException("Unexpected supplier failure", failure.getCause());
                        }))
                .toList();
        CompletableFuture.allOf(futures.toArray(CompletableFuture<?>[]::new)).join();
        return futures.stream().map(CompletableFuture::join).toList();
    }

    private static BigDecimal fetchAsync(Supplier supplier) {
        try {
            return supplier.fetch();
        } catch (InterruptedException interruption) {
            Thread.currentThread().interrupt();
            throw new java.util.concurrent.CompletionException(interruption);
        }
    }

    private static long elapsedMillis(long start) {
        return (System.nanoTime() - start) / 1_000_000;
    }

    private static void print(String label, List<Supplier> suppliers,
                              List<Optional<BigDecimal>> results, long elapsedMillis) {
        System.out.printf("%s (%d ms)%n", label, elapsedMillis);
        for (int i = 0; i < suppliers.size(); i++) {
            System.out.printf("  %s: %s%n", suppliers.get(i).name,
                    results.get(i).map(BigDecimal::toPlainString).orElse("unavailable"));
        }
        results.stream().flatMap(Optional::stream).min(BigDecimal::compareTo)
                .ifPresent(price -> System.out.println("  Lowest price: " + price.toPlainString()));
    }
}
