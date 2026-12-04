-- LabLedger initial schema

CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(64) NOT NULL UNIQUE,
    email VARCHAR(128) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    full_name VARCHAR(128) NOT NULL,
    role VARCHAR(32) NOT NULL,
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT now(),
    updated_at TIMESTAMP
);

CREATE TABLE patients (
    id BIGSERIAL PRIMARY KEY,
    patient_code VARCHAR(32) NOT NULL UNIQUE,
    first_name VARCHAR(64) NOT NULL,
    last_name VARCHAR(64) NOT NULL,
    date_of_birth DATE,
    gender VARCHAR(16),
    phone VARCHAR(32),
    email VARCHAR(128),
    address VARCHAR(256),
    created_at TIMESTAMP NOT NULL DEFAULT now(),
    updated_at TIMESTAMP
);

CREATE TABLE test_types (
    id BIGSERIAL PRIMARY KEY,
    code VARCHAR(32) NOT NULL UNIQUE,
    name VARCHAR(128) NOT NULL,
    category VARCHAR(64),
    unit VARCHAR(32),
    reference_range_low DOUBLE PRECISION,
    reference_range_high DOUBLE PRECISION,
    reference_range_text VARCHAR(128),
    price NUMERIC(10,2),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT now(),
    updated_at TIMESTAMP
);

CREATE TABLE samples (
    id BIGSERIAL PRIMARY KEY,
    sample_code VARCHAR(48) NOT NULL UNIQUE,
    patient_id BIGINT NOT NULL REFERENCES patients(id),
    sample_type VARCHAR(64),
    status VARCHAR(24) NOT NULL,
    collected_at TIMESTAMP,
    received_at TIMESTAMP,
    collected_by BIGINT REFERENCES users(id),
    registered_by BIGINT REFERENCES users(id),
    notes VARCHAR(512),
    created_at TIMESTAMP NOT NULL DEFAULT now(),
    updated_at TIMESTAMP
);

CREATE TABLE test_requests (
    id BIGSERIAL PRIMARY KEY,
    sample_id BIGINT NOT NULL REFERENCES samples(id),
    test_type_id BIGINT NOT NULL REFERENCES test_types(id),
    requested_by BIGINT REFERENCES users(id),
    assigned_technician_id BIGINT REFERENCES users(id),
    status VARCHAR(24) NOT NULL,
    priority VARCHAR(16) NOT NULL,
    requested_at TIMESTAMP NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT now(),
    updated_at TIMESTAMP
);

CREATE TABLE test_results (
    id BIGSERIAL PRIMARY KEY,
    test_request_id BIGINT NOT NULL UNIQUE REFERENCES test_requests(id),
    result_value VARCHAR(64),
    unit VARCHAR(32),
    reference_range VARCHAR(128),
    flag VARCHAR(16),
    performed_by BIGINT REFERENCES users(id),
    performed_at TIMESTAMP,
    reviewed_by BIGINT REFERENCES users(id),
    reviewed_at TIMESTAMP,
    status VARCHAR(24) NOT NULL,
    comments VARCHAR(512),
    created_at TIMESTAMP NOT NULL DEFAULT now(),
    updated_at TIMESTAMP
);

CREATE TABLE inventory_items (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(128) NOT NULL,
    category VARCHAR(64),
    unit_of_measure VARCHAR(32),
    quantity_on_hand INT NOT NULL DEFAULT 0,
    reorder_level INT NOT NULL DEFAULT 0,
    supplier VARCHAR(128),
    expiry_date DATE,
    created_at TIMESTAMP NOT NULL DEFAULT now(),
    updated_at TIMESTAMP
);

CREATE TABLE inventory_transactions (
    id BIGSERIAL PRIMARY KEY,
    item_id BIGINT NOT NULL REFERENCES inventory_items(id),
    type VARCHAR(16) NOT NULL,
    quantity INT NOT NULL,
    performed_by BIGINT REFERENCES users(id),
    performed_at TIMESTAMP NOT NULL,
    reference VARCHAR(256),
    created_at TIMESTAMP NOT NULL DEFAULT now(),
    updated_at TIMESTAMP
);

CREATE INDEX idx_samples_status ON samples(status);
CREATE INDEX idx_samples_patient ON samples(patient_id);
CREATE INDEX idx_test_requests_status ON test_requests(status);
CREATE INDEX idx_test_requests_technician ON test_requests(assigned_technician_id);
CREATE INDEX idx_test_results_status ON test_results(status);
CREATE INDEX idx_inventory_items_name ON inventory_items(name);
