package demo;

import java.sql.*;

record JdbcMembers(Connection db) implements MemberRepository {
    public void save(String email) throws SQLException {
        try (var statement = db.prepareStatement("INSERT INTO members VALUES (?)")) {
            statement.setString(1, email);
            statement.executeUpdate();
        }
    }
}
