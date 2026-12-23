-- Existing books start available at version zero.
ALTER TABLE books
    ADD COLUMN borrowed BOOLEAN NOT NULL DEFAULT FALSE,
    ADD COLUMN version BIGINT NOT NULL DEFAULT 0;
