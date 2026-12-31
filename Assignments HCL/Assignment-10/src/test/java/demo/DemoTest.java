package demo;

import java.sql.*;
import java.util.ArrayList;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import static org.junit.jupiter.api.Assertions.*;

class DemoTest {
    @Test
    void bothVersionsPersistAndDuplicateStopsMail() throws SQLException {
        try (var db = DriverManager.getConnection("jdbc:h2:mem:test");
             var sql = db.createStatement()) {
            sql.execute("CREATE TABLE members(email VARCHAR PRIMARY KEY)");
            new LegacyRegistration().register(db, "before@example.invalid");
            var sent = new ArrayList<String>();
            var service = new RegistrationService(new AddressValidator(), new JdbcMembers(db), sent::add);
            String email = "a@example.invalid";
            service.register(email);
            assertThrows(SQLException.class, () -> service.register(email));
            assertEquals(java.util.List.of(email), sent);
            try (var rows = sql.executeQuery("SELECT COUNT(*) FROM members")) {
                assertTrue(rows.next());
                assertEquals(2, rows.getInt(1));
            }
        }
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"bad", "@example.invalid"})
    void invalidInputHasNoSideEffects(String address) {
        var service = new RegistrationService(new AddressValidator(),
            email -> fail("Unexpected insert"), email -> fail("Unexpected mail"));
        assertThrows(IllegalArgumentException.class, () -> service.register(address));
    }

    @ParameterizedTest
    @CsvSource({"0,0,0", "9,9,0", "500,450,0", "501,451,1", "2000,1800,1500"})
    void interchangeableRules(int price, int percentage, int coupon) {
        assertEquals(percentage, new Pricing(new TenPercent()).total(price));
        assertEquals(coupon, new Pricing(new FixedCoupon()).total(price));
    }

    @Test
    void rejectsNegativePrice() {
        assertThrows(IllegalArgumentException.class, () -> new Pricing(new FixedCoupon()).total(-1));
    }
}
