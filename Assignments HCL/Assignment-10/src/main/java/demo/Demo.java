package demo;

import java.sql.*;

public class Demo {
    public static void main(String[] args) throws SQLException {
        try (var db = DriverManager.getConnection("jdbc:h2:mem:demo");
             var sql = db.createStatement()) {
            sql.execute("CREATE TABLE members(email VARCHAR PRIMARY KEY)");
            new LegacyRegistration().register(db, "before@example.invalid");
            Mailer console = email -> System.out.println("Demo mail to " + email + " - Welcome!");
            new RegistrationService(new AddressValidator(), new JdbcMembers(db), console)
                .register("after@example.invalid");
            for (Discount rule : new Discount[]{new TenPercent(), new FixedCoupon()}) {
                System.out.println(rule.getClass().getSimpleName() + " total in cents = "
                    + new Pricing(rule).total(2000));
            }
        }
    }
}
