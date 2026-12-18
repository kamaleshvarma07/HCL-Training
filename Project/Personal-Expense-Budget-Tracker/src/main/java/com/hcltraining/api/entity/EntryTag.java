package com.hcltraining.api.entity;

import jakarta.persistence.*;
import java.io.Serializable;

@Entity
@Table(name = "txn_tag")
public class EntryTag {
    // @MapsId reuses the foreign key as part of the composite primary key.
    @Embeddable
    public record Key(@Column(name = "txn_id") Integer txnId,
                      @Column(name = "tag_id") Integer tagId) implements Serializable { }

    @EmbeddedId
    private Key id;

    @MapsId("txnId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "txn_id")
    private LedgerEntry txn;

    @MapsId("tagId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tag_id")
    private Tag tag;
}
