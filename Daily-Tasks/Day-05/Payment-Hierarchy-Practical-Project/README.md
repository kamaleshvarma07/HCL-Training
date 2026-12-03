# Payment Hierarchy Practical Project

This guide documents the standalone Day 5 payment exercise. It is separate from the daily learning record in [Day 5 README](../README.md) and from the PEBT project task.

The program simulates payments for demonstration. It does not contact a bank, card network, or payment provider and does not move money.

## Implementation

- `../src/Payment.java` is the abstract base class. It validates payer and amount values and declares payment type/details methods.
- `../src/Card.java`, `../src/UPI.java`, and `../src/Cash.java` extend `Payment`, override its abstract methods, and implement `Refundable`.
- `../src/Refundable.java` defines the simulated refund operation.
- `../src/PaymentService.java` declares `pay(Payment)` and the overloaded `pay(Payment, String)` method; `../src/DemoPaymentService.java` implements both.
- `../src/PaymentRefunds.java` contains shared refund validation and description logic.
- `../src/Main.java` demonstrates the payment types through the `PaymentService` interface, runtime dispatch, the overloaded method, and a simulated refund.

## UML sketch

```mermaid
classDiagram
    class Payment {
        <<abstract>>
        -String payer
        -double amount
        #Payment(String payer, double amount)
        +getPaymentType() String
        +getPaymentDetails() String
    }
    class Card
    class UPI
    class Cash
    class Refundable {
        <<interface>>
        +refund(double amount) String
    }
    class PaymentService {
        <<interface>>
        +pay(Payment payment) void
        +pay(Payment payment, String reference) void
    }
    class DemoPaymentService
    class PaymentRefunds {
        <<package-private helper>>
        +describe(Payment payment, double amount) String
    }
    class Main

    Payment <|-- Card
    Payment <|-- UPI
    Payment <|-- Cash
    Refundable <|.. Card
    Refundable <|.. UPI
    Refundable <|.. Cash
    PaymentService <|.. DemoPaymentService
    Card ..> PaymentRefunds : validates refund
    UPI ..> PaymentRefunds : validates refund
    Cash ..> PaymentRefunds : validates refund
    Main ..> PaymentService : calls
    Main ..> Payment : stores Payment array
```

## Run and verify

Run from `Daily-Tasks/Day-05` with a JDK installed:

```powershell
javac -Xlint:all -d out src\*.java
java -cp out Main
```

The captured output and command results remain in [`Run-Output.txt`](../Run-Output.txt) and [`Verification-Results.md`](../Verification-Results.md).
