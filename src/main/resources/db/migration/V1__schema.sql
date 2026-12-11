-- V1: схема бази даних планування подорожей
-- Базова модель (travel_plans, locations) за завданням курсової роботи,
-- розширена таблицею users і полем travel_plans.owner_id для розмежування доступу.

CREATE TABLE users (
    id          UUID         PRIMARY KEY,
    username    VARCHAR(50)  NOT NULL,
    email       VARCHAR(120) NOT NULL,
    password    VARCHAR(100) NOT NULL,
    role        VARCHAR(20)  NOT NULL,
    enabled     BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_users_username UNIQUE (username),
    CONSTRAINT uq_users_email    UNIQUE (email),
    CONSTRAINT ck_users_role     CHECK (role IN ('USER', 'ADMIN'))
);

CREATE TABLE travel_plans (
    id           UUID           PRIMARY KEY,
    owner_id     UUID           NOT NULL,
    title        VARCHAR(200)   NOT NULL,
    description  TEXT,
    start_date   DATE           NOT NULL,
    end_date     DATE           NOT NULL,
    budget       DECIMAL(12, 2) NOT NULL DEFAULT 0,
    currency     VARCHAR(3)     NOT NULL DEFAULT 'UAH',
    is_public    BOOLEAN        NOT NULL DEFAULT FALSE,
    version      INTEGER        NOT NULL DEFAULT 0,
    created_at   TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at   TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_plans_owner  FOREIGN KEY (owner_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT ck_plans_budget CHECK (budget >= 0),
    CONSTRAINT ck_plans_dates  CHECK (end_date >= start_date)
);

CREATE TABLE locations (
    id              UUID           PRIMARY KEY,
    travel_plan_id  UUID           NOT NULL,
    name            VARCHAR(200)   NOT NULL,
    address         TEXT,
    latitude        DECIMAL(9, 6),
    longitude       DECIMAL(9, 6),
    visit_order     INTEGER        NOT NULL,
    budget          DECIMAL(12, 2) NOT NULL DEFAULT 0,
    departure_date  TIMESTAMP,
    duration_h      INTEGER,
    notes           TEXT,
    created_at      TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_locations_plan    FOREIGN KEY (travel_plan_id) REFERENCES travel_plans (id) ON DELETE CASCADE,
    CONSTRAINT uq_locations_order   UNIQUE (travel_plan_id, visit_order),
    CONSTRAINT ck_locations_order   CHECK (visit_order > 0),
    CONSTRAINT ck_locations_budget  CHECK (budget >= 0),
    CONSTRAINT ck_locations_lat     CHECK (latitude BETWEEN -90 AND 90),
    CONSTRAINT ck_locations_lon     CHECK (longitude BETWEEN -180 AND 180),
    CONSTRAINT ck_locations_dur     CHECK (duration_h >= 0)
);

CREATE INDEX ix_plans_owner      ON travel_plans (owner_id);
CREATE INDEX ix_plans_public     ON travel_plans (is_public);
CREATE INDEX ix_plans_start_date ON travel_plans (start_date);
CREATE INDEX ix_locations_plan   ON locations (travel_plan_id);
