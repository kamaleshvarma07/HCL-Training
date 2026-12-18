package com.hcltraining.api.repository;

import com.hcltraining.api.entity.Membership;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

// Spring Data implements this interface and binds method parameters as query values.
public interface MembershipRepository extends JpaRepository<Membership, Membership.Key> {
    // Check current membership on every request, even when the signed token is still valid.
    Optional<Membership> findByIdAndStatus(Membership.Key id, String status);
}
