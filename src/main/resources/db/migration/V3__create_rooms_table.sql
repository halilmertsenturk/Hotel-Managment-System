-- Rooms table for HMS
CREATE TABLE rooms (
    id              BIGSERIAL PRIMARY KEY,
    room_number     VARCHAR(50) NOT NULL,
    room_type       VARCHAR(100) NOT NULL,
    capacity        INTEGER NOT NULL,
    price_per_night DECIMAL(10, 2) NOT NULL,
    status          VARCHAR(20) NOT NULL DEFAULT 'AVAILABLE',
    hotel_id        BIGINT NOT NULL REFERENCES hotels (id) ON DELETE CASCADE,
    created_at      TIMESTAMP WITHOUT TIME ZONE DEFAULT NOW() NOT NULL,
    updated_at      TIMESTAMP WITHOUT TIME ZONE DEFAULT NOW() NOT NULL,
    CONSTRAINT unique_room_per_hotel UNIQUE (hotel_id, room_number)
);

CREATE INDEX idx_rooms_hotel_id ON rooms (hotel_id);
CREATE INDEX idx_rooms_status ON rooms (status);
CREATE INDEX idx_rooms_room_type ON rooms (room_type);
