# Functional interfaces and stream operations

A **functional interface** has one abstract method. That method's input and output types tell Java what a lambda or method reference must provide. A lambda such as `student -> student.marks() >= 50` names the input and returns the result of the comparison. A method reference such as `System.out::println` refers to an existing operation with a compatible signature.

Assignment 1 uses three functional interfaces explicitly. `Predicate<Student>.test(student)` answers whether the student's mark reaches 50. `Function<Student, String>.apply(student)` converts the student's ID, name, and mark into one display row. `Consumer<String>.accept(row)` uses the row for an action and returns no value. The console passes a printing consumer. The test passes a list-collecting consumer and checks the rows it received. The program uses a loop to make the three calls easy to follow.

Assignment 2 calls `students.stream()` to create a stream over the collection. `filter()` retains matching elements, and the terminal `count()` counts the passed students. For the highest and average marks, `mapToInt(Student::marks)` creates a primitive stream from **all** students. Separate terminal calls to `max()` and `average()` produce the two statistics. Each pipeline starts with a fresh stream because a terminal operation consumes it. Empty numeric streams return empty results, displayed as N/A.

The ID lookup uses `filter()` and `findFirst()`, which returns an `Optional<Student>`. The caller uses `map()` to format a match and `orElse()` to supply a message for a missing ID. This avoids assuming a student is present.

A **text block** keeps the report heading, rows, and summary in a readable multiline template. Locale-independent formatting gives the average two decimal places. A **switch expression** returns a grade based on the mark's tens digit after validation. The grade ranges are exercise assumptions. Both programs accept marks from 0 to 100, and the pass threshold includes 50.
