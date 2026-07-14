CREATE TABLE leave_balances (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    employee_id BIGINT NOT NULL,
    leave_type VARCHAR(20) NOT NULL,
    fiscal_year INTEGER NOT NULL,
    total_days DECIMAL(4,1) NOT NULL,
    used_days DECIMAL(4,1) NOT NULL DEFAULT 0,
    carried_over_days DECIMAL(4,1) NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT fk_leave_balances_employee FOREIGN KEY (employee_id) REFERENCES employees(id),
    CONSTRAINT uq_leave_balances UNIQUE (employee_id, leave_type, fiscal_year),
    CONSTRAINT chk_used_days CHECK (used_days <= total_days),
    CONSTRAINT chk_carried_over CHECK (carried_over_days <= 5.0)
);

CREATE INDEX idx_leave_balances_employee_year ON leave_balances (employee_id, fiscal_year);
