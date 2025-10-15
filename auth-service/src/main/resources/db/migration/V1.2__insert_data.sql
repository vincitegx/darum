INSERT INTO departments (name)
VALUES
('IT'),
('Administrative'),
('Human Resources');

WITH inserted_users AS (
    INSERT INTO users (email, password, roles)
    VALUES
        ('david@example.com', '$2a$12$L5X1wIgw/VIWN1FqfVxXWu/NBKBjUJShn60g3N1m4rtpHIresFqve', 'ADMIN'),
        ('yekini@example.com', '$2a$12$L5X1wIgw/VIWN1FqfVxXWu/NBKBjUJShn60g3N1m4rtpHIresFqve', 'MANAGER'),
        ('babatunde@example.com', '$2a$12$L5X1wIgw/VIWN1FqfVxXWu/NBKBjUJShn60g3N1m4rtpHIresFqve', 'EMPLOYEE'),
        ('micheal@example.com', '$2a$12$L5X1wIgw/VIWN1FqfVxXWu/NBKBjUJShn60g3N1m4rtpHIresFqve', 'MANAGER'),
        ('hr@example.com', '$2a$12$L5X1wIgw/VIWN1FqfVxXWu/NBKBjUJShn60g3N1m4rtpHIresFqve', 'EMPLOYEE')
    RETURNING email, public_id
)
INSERT INTO employees (first_name, last_name, user_id, department_id, employee_status)
SELECT
    e.first_name,
    e.last_name,
    u.public_id,
    e.department_id,
    'ACTIVE'
FROM (
    VALUES
        ('David', 'Ogbodu', 'david@example.com', 1),
        ('Abiola', 'Yekini', 'yekini@example.com', 2),
        ('Babatunde', 'Oladotun', 'babatunde@example.com', 1),
        ('Jolomi', 'Micheal', 'micheal@example.com', 2),
        ('HR', 'HR', 'hr@example.com', 3)
) AS e(first_name, last_name, email, department_id)
JOIN inserted_users u ON e.email = u.email;