# Functional Programming

The TOC covers lambda expressions, functional interfaces, and method references. A functional interface has one abstract method. Lambdas may capture local values whose variables are effectively final. Predicates combine checks, functions compose transformations, consumers take values, and suppliers create values.

FilterEngine selects in-stock home or electronics products within an inclusive price ceiling. It demonstrates and, or and negate, then composes label and price transformations with compose and andThen. The four reference forms are static `FilterEngine::filter`, bound instance `System.out::println`, unbound instance `Product::inStock`, and constructor `Product::new`. The price lambda captures the effectively final ceiling.

From this directory, create `out`, run `javac -Xlint:all -d out FilterEngine.java`, then run `java -cp out FilterEngine`. See [run output](Run-Output.txt) and [verification](Verification-Results.md).

- Deliverable is FilterEngine.java. The PEBT budget evaluator now receives lambda strategies through the active service call.
- Done When requires no anonymous inner classes where a lambda fits. The reviewed report and alert paths contain none.
- Expected commit `day-13: functional-programming`.
