package org.example.model.valueobject;

import java.time.LocalDateTime;
import org.example.model.validation.Validations;

/** A one-time recovery code bound to a user and valid until {@code expiresAt}. */
public record PasswordResetToken(String userId, String code, LocalDateTime expiresAt) {

    public PasswordResetToken {
        userId = Validations.requireNotBlank(userId, "User ID");
        code = Validations.requireNotBlank(code, "Recovery code");
        Validations.requirePresent(expiresAt, "Expiry time");
    }

    public boolean isExpired(LocalDateTime now) {
        return now.isAfter(expiresAt);
    }

    public boolean matches(String candidateCode) {
        return code.equals(candidateCode);
    }
}
