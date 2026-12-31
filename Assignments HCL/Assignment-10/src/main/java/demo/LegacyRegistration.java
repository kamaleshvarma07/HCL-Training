package demo;

import java.sql.*;

class LegacyRegistration {
    void register(Connection db, String email) throws SQLException {
        if (email == null || !email.matches("[a-z]+@example[.]invalid")) {
            throw new IllegalArgumentException("Invalid demo address");
        }
        try (var statement = db.prepareStatement("INSERT INTO members VALUES (?)")) {
            statement.setString(1, email);
            statement.executeUpdate();
        }
        System.out.println("Demo mail to " + email + " - Welcome!");
    }
}
