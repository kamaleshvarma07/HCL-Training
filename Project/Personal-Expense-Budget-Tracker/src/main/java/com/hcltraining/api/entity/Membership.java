package com.hcltraining.api.entity;

import jakarta.persistence.*;
import java.io.Serializable;

@Entity
@Table(name = "household_member")
public class Membership {
    // @MapsId reuses the foreign key as part of the composite primary key.
    @Embeddable
    public record Key(@Column(name = "household_id") Integer householdId,
                      @Column(name = "user_id") Integer userId) implements Serializable { }

    @EmbeddedId
    private Key id;

    @MapsId("householdId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "household_id")
    private Household household;

    @MapsId("userId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id")
    private MemberUser user;

    @Column(name = "member_role", nullable = false, length = 12)
    private String role;

    @Column(name = "invitation_status", nullable = false, length = 12)
    private String status;

    public String getRole() { return role; }
    public String getStatus() { return status; }
}
