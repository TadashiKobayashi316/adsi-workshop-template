-- Default admin user (password: Admin123!pass)
INSERT INTO employees (employee_code, name, email, password, role, active)
VALUES (
    'ADMIN001',
    '管理者',
    'admin@example.com',
    '$2a$10$/HjlKuggObaxOnpNmetVi.KBrYMjEw0xEpp/jUekQZLjIAdu8amW6',
    'ADMIN',
    true
);
