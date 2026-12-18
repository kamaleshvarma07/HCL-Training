package com.hcltraining.api.service;

import com.hcltraining.api.entity.Membership;
import com.hcltraining.api.exception.ApiFailure;
import com.hcltraining.api.repository.MembershipRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

@Component
public class HouseholdAccess {
    private final MembershipRepository memberships;

    // Spring injects the repository into the single constructor. No service creates its own connection.
    public HouseholdAccess(MembershipRepository memberships) {
        this.memberships = memberships;
    }

    public int current() {
        return verify(false);
    }

    public void requireAdmin() {
        verify(true);
    }

    private int verify(boolean adminOnly) {
        // IDs come from the verified JWT. A request body cannot select someone else's household.
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof Jwt jwt)) throw forbidden();
        try {
            int household = Integer.parseInt(jwt.getClaimAsString("householdId"));
            int user = Integer.parseInt(jwt.getSubject());
            var key = new Membership.Key(household, user);
            var member = memberships.findByIdAndStatus(key, "ACTIVE").orElseThrow(this::forbidden);
            if (!"OWNER".equals(member.getRole()) && !"MEMBER".equals(member.getRole())) throw forbidden();
            if (adminOnly && !"ADMIN".equals(jwt.getClaimAsString("role"))) throw forbidden();
            return household;
        } catch (NumberFormatException invalidClaim) {
            throw forbidden();
        }
    }

    private ApiFailure forbidden() {
        return new ApiFailure(HttpStatus.FORBIDDEN, "An active membership and appropriate role are required.");
    }
}
