-- Hotels table for HMS
CREATE TABLE hotels (
    id          BIGSERIAL PRIMARY KEY,
    name        VARCHAR(255) NOT NULL,
    address     VARCHAR(500),
    city        VARCHAR(100),
    state       VARCHAR(100),
    country     VARCHAR(100),
    postal_code VARCHAR(20),
    phone       VARCHAR(50),
    email       VARCHAR(255),
    created_at  TIMESTAMP WITHOUT TIME ZONE DEFAULT NOW() NOT NULL,
    updated_at  TIMESTAMP WITHOUT TIME ZONE DEFAULT NOW() NOT NULL
);

CREATE INDEX idx_hotels_name ON hotels (name);
CREATE INDEX idx_hotels_city ON hotels (city);
CREATE INDEX idx_hotels_country ON hotels (country);
