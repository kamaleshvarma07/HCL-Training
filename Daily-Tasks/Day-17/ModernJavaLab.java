import java.util.List;
import java.util.Locale;

public final class ModernJavaLab {
    sealed interface Shape permits Circle, Rectangle, Triangle { }

    record Circle(double radius) implements Shape {
        Circle { requireDimension(radius); }
    }

    record Rectangle(double width, double height) implements Shape {
        Rectangle {
            requireDimension(width);
            requireDimension(height);
        }
    }

    // A triangle's height is perpendicular to its base.
    record Triangle(double base, double height) implements Shape {
        Triangle {
            requireDimension(base);
            requireDimension(height);
        }
    }

    private static void requireDimension(double value) {
        if (!Double.isFinite(value) || value <= 0) {
            throw new IllegalArgumentException("Dimensions must be finite and positive.");
        }
    }

    static double area(Shape shape) {
        return switch (shape) {
            case Circle(var radius) -> Math.PI * radius * radius;
            case Rectangle(var width, var height) -> width * height;
            case Triangle(var base, var height) -> base * height / 2;
        };
    }

    static String invoiceEmail(String input, double total) {
        var customer = input.strip();
        if (customer.isBlank()) {
            throw new IllegalArgumentException("Customer name is required.");
        }
        return String.format(Locale.ROOT, """
                Subject: Your invoice

                Hello %s,
                Your invoice total is %.2f.
                Thank you.
                """, customer, total);
    }

    public static void main(String[] args) {
        var shapes = List.<Shape>of(new Circle(2), new Rectangle(3, 4), new Triangle(6, 4));
        var expected = List.of(4 * Math.PI, 12.0, 12.0);
        for (int index = 0; index < shapes.size(); index++) {
            var shape = shapes.get(index);
            var actual = area(shape);
            if (Math.abs(actual - expected.get(index)) > 1e-9) {
                throw new IllegalStateException("Unexpected area for " + shape);
            }
            System.out.printf(Locale.ROOT, "%s area: %.2f%n", shape.getClass().getSimpleName(), actual);
        }

        var email = invoiceEmail("\u2003Asha\u2003", 95.50);
        if (!email.equals("""
                Subject: Your invoice

                Hello Asha,
                Your invoice total is 95.50.
                Thank you.
                """)) {
            throw new IllegalStateException("Unexpected invoice text.");
        }
        System.out.println(email);
        expectFailure(UnsupportedOperationException.class, () -> shapes.add(new Circle(1)));
        expectFailure(IllegalArgumentException.class, () -> invoiceEmail("\u2003\t", 95.50));
        expectFailure(IllegalArgumentException.class, () -> new Circle(Double.NaN));
        expectFailure(IllegalArgumentException.class, () -> new Rectangle(3, Double.POSITIVE_INFINITY));
        expectFailure(IllegalArgumentException.class, () -> new Triangle(0, 4));
        expectFailure(IllegalArgumentException.class, () -> new Triangle(6, -4));
    }

    private static void expectFailure(Class<? extends RuntimeException> type, Runnable operation) {
        try {
            operation.run();
        } catch (RuntimeException failure) {
            if (!type.isInstance(failure)) {
                throw failure;
            }
            System.out.println("Caught expected " + type.getSimpleName()
                    + (failure.getMessage() == null ? "" : " (" + failure.getMessage() + ")"));
            return;
        }
        throw new IllegalStateException("Expected " + type.getSimpleName());
    }
}
