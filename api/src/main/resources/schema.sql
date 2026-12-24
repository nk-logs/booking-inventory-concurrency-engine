-- Baseline schema sketch. Deliberately no unique constraint on bookings.seat_id yet,
-- so the initial check-then-insert behavior can be studied and then replaced.
CREATE TABLE events (
    id UUID PRIMARY KEY,
    name TEXT NOT NULL,
    starts_at TIMESTAMPTZ NOT NULL
);

CREATE TABLE sections (
    id UUID PRIMARY KEY,
    event_id UUID NOT NULL REFERENCES events(id),
    name TEXT NOT NULL
);

CREATE TABLE seats (
    id UUID PRIMARY KEY,
    section_id UUID NOT NULL REFERENCES sections(id),
    label TEXT NOT NULL
);

CREATE TABLE bookings (
    id UUID PRIMARY KEY,
    seat_id UUID NOT NULL REFERENCES seats(id),
    buyer_id TEXT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL
);
