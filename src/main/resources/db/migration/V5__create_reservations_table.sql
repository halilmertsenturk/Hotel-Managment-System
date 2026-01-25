-- Reservations table for HMS
CREATE TABLE reservations (
    id              BIGSERIAL PRIMARY KEY,
    room_id         BIGINT NOT NULL REFERENCES rooms (id) ON DELETE RESTRICT,
    guest_id        BIGINT NOT NULL REFERENCES guests (id) ON DELETE RESTRICT,
    check_in_date   DATE NOT NULL,
    check_out_date  DATE NOT NULL,
    status          VARCHAR(20) NOT NULL DEFAULT 'CREATED',
    total_price     DECIMAL(10, 2),
    created_at      TIMESTAMP WITHOUT TIME ZONE DEFAULT NOW() NOT NULL,
    updated_at      TIMESTAMP WITHOUT TIME ZONE DEFAULT NOW() NOT NULL,
    CONSTRAINT check_dates CHECK (check_out_date > check_in_date)
);

CREATE INDEX idx_reservations_room_id ON reservations (room_id);
CREATE INDEX idx_reservations_guest_id ON reservations (guest_id);
CREATE INDEX idx_reservations_dates ON reservations (check_in_date, check_out_date);
CREATE INDEX idx_reservations_status ON reservations (status);

-- Index for availability queries (overlapping date ranges)
CREATE INDEX idx_reservations_date_range ON reservations (room_id, check_in_date, check_out_date) 
WHERE status != 'CANCELLED';
