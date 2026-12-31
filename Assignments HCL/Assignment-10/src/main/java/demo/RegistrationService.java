package demo;

import java.sql.SQLException;

interface MemberRepository {
    void save(String email) throws SQLException;
}

interface Mailer {
    void welcome(String email);
}

class AddressValidator {
    void validate(String email) {
        if (email == null || !email.matches("[a-z]+@example[.]invalid")) {
            throw new IllegalArgumentException("Invalid demo address");
        }
    }
}

public record RegistrationService(AddressValidator validator, MemberRepository members, Mailer mailer) {
    public void register(String email) throws SQLException {
        validator.validate(email);
        members.save(email);
        mailer.welcome(email);
    }
}
