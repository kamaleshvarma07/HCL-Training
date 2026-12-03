import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

public final class FilterEngine {
    record Product(String name, String category, BigDecimal price, boolean inStock) {
        Product() {
            this("Reusable shopping bag", "Home", new BigDecimal("4.50"), true);
        }
    }

    @FunctionalInterface
    interface ProductFilter {
        List<Product> select(List<Product> products, Predicate<Product> rule);
    }

    public static void main(String[] args) {
        Supplier<Product> defaultProduct = Product::new;
        List<Product> products = List.of(defaultProduct.get(),
                new Product("Desk lamp", "Home", new BigDecimal("25.00"), true),
                new Product("Ceramic mug", "Home", new BigDecimal("7.50"), false),
                new Product("USB cable", "Electronics", new BigDecimal("12.00"), true),
                new Product("Webcam", "Electronics", new BigDecimal("59.99"), true));

        BigDecimal ceiling = new BigDecimal("25.00");
        Predicate<Product> withinBudget = p -> p.price().compareTo(ceiling) <= 0;
        Predicate<Product> home = p -> p.category().equals("Home");
        Predicate<Product> electronics = p -> p.category().equals("Electronics");
        Predicate<Product> inStock = Product::inStock;
        Predicate<Product> selected = withinBudget.and(home.or(electronics)).and(inStock);
        ProductFilter filter = FilterEngine::filter;
        List<Product> eligible = filter.select(products, selected);
        check(eligible.size() == 3 && eligible.get(1).price().equals(ceiling), "inclusive price filter");
        check(filter.select(products, inStock.negate()).getFirst().name().equals("Ceramic mug"),
                "negated stock filter");
        check(filter.select(products, electronics.and(selected)).size() == 1, "category composition");
        check(filter.select(List.of(), selected).isEmpty(), "empty list");

        Function<Product, String> name = Product::name;
        Function<String, String> cleanLabel = String::strip;
        Function<String, String> upperLabel = text -> text.toUpperCase(Locale.ROOT);
        Function<Product, String> label = upperLabel.compose(cleanLabel).compose(name);
        Function<Product, String> price = p -> p.price().toPlainString();
        Function<Product, String> priceLabel = price.andThen("USD "::concat);
        check(label.apply(eligible.getFirst()).equals("REUSABLE SHOPPING BAG"), "function composition");
        Consumer<String> print = System.out::println;
        for (Product product : eligible) {
            print.accept(label.apply(product) + " | " + priceLabel.apply(product));
        }
        print.accept("PASS: price boundary, categories, stock, empty input, transformation and default");
    }

    private static List<Product> filter(List<Product> products, Predicate<Product> rule) {
        java.util.ArrayList<Product> result = new java.util.ArrayList<>();
        for (Product product : products) {
            if (rule.test(product)) result.add(product);
        }
        return List.copyOf(result);
    }

    private static void check(boolean passes, String operation) {
        if (!passes) throw new AssertionError(operation);
    }
}
