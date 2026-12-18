package com.hcltraining.api.entity;

import jakarta.persistence.*;
import java.io.Serializable;

@Entity
@Table(name = "alert")
public class Alert {
    // @MapsId reuses the foreign key as part of the composite primary key.
    @Embeddable
    public record Key(@Column(name = "budget_id") Integer budgetId,
                      @Column(name = "threshold_percent") Integer threshold) implements Serializable { }

    @EmbeddedId
    private Key id;

    @MapsId("budgetId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "budget_id")
    private Budget budget;

    @Column(name = "first_triggered_at", nullable = false)
    private java.time.Instant triggeredAt;
}
