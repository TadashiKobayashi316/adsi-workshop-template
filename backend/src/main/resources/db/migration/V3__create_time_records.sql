CREATE TABLE time_records (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    employee_id BIGINT NOT NULL,
    clock_type VARCHAR(20) NOT NULL,
    clock_time TIMESTAMP NOT NULL,
    record_date DATE NOT NULL,
    note VARCHAR(500),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT fk_time_records_employee FOREIGN KEY (employee_id) REFERENCES employees(id)
);

CREATE INDEX idx_time_records_employee_date ON time_records (employee_id, record_date);
CREATE INDEX idx_time_records_record_date ON time_records (record_date);
