# Day 5 — Payment Hierarchy and Git Workflows

## Payment hierarchy exercise

This standalone Java exercise models simulated payments. It does not contact a bank, card network, or payment provider and does not move money.

- `Payment` is an abstract base class that validates payer and amount values and declares payment type/details methods.
- `Card`, `UPI`, and `Cash` extend `Payment`, override its abstract methods, and implement `Refundable`.
- `Refundable` defines the simulated refund operation.
- `PaymentService` declares `pay(Payment)` and the overloaded `pay(Payment, String)` method; `DemoPaymentService` implements both.
- `Main` sends the concrete payment objects through `PaymentService`, demonstrating runtime dispatch and method overriding. It also calls the overloaded method and demonstrates a refund through the `Refundable` interface.

## Run and verify

Run these commands from `Daily-Tasks/Day-05` with a JDK installed:

```powershell
javac -Xlint:all -d out src\*.java
java -cp out Main
```

The captured output from the latest run is in `Run-Output.txt`. The actual compiler and runtime results are recorded in `Verification-Results.md`.

## Git exercises

The Day 5 Git practice used separate branches for the payment demo. Branch A and Branch B made competing edits to `Main.java`; the conflict-practice branch merged them and recorded a conflict-resolution commit. The payment-B branch was also rebased onto Branch A; the repository reflog records the rebase start, continuation, and finish. These exercises are represented in the local branch and commit history and are separate from the Java payment demo.
