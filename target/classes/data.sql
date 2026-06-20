INSERT INTO membership_plans (plan_id, plan_name, duration_days, price, description, is_active) VALUES
(1, 'Monthly', 30, 999.00, 'Basic monthly membership with access to all gym equipment and facilities.', TRUE),
(2, 'Quarterly', 90, 2499.00, 'Three-month membership with access to all facilities including group classes.', TRUE),
(3, 'Half-Yearly', 180, 4499.00, 'Six-month membership with personal trainer sessions twice a week.', TRUE),
(4, 'Annual', 365, 7999.00, 'Full year membership with unlimited access, personal training, and diet consultation.', TRUE);

INSERT INTO members (member_id, first_name, last_name, email, phone, gender, date_of_birth, address, emergency_contact, join_date, status) VALUES
(1, 'Rahul', 'Sharma', 'rahul.sharma@email.com', '9876543210', 'M', '1995-03-15', '123 MG Road, Mumbai, Maharashtra', '9876543211', '2024-01-15', 'ACTIVE'),
(2, 'Priya', 'Patel', 'priya.patel@email.com', '9876543220', 'F', '1998-07-22', '456 Park Street, Delhi', '9876543221', '2024-02-01', 'ACTIVE'),
(3, 'Amit', 'Kumar', 'amit.kumar@email.com', '9876543230', 'M', '1992-11-08', '789 Lake View, Bangalore, Karnataka', '9876543231', '2024-01-20', 'ACTIVE'),
(4, 'Sneha', 'Reddy', 'sneha.reddy@email.com', '9876543240', 'F', '1997-05-30', '321 Hill Road, Hyderabad, Telangana', '9876543241', '2024-03-01', 'ACTIVE'),
(5, 'Vikram', 'Singh', 'vikram.singh@email.com', '9876543250', 'M', '1990-09-12', '654 River Side, Pune, Maharashtra', '9876543251', '2023-12-10', 'EXPIRED');

INSERT INTO memberships (membership_id, member_id, plan_id, start_date, end_date, amount_paid, payment_method, status) VALUES
(1, 1, 2, '2024-01-15', '2024-04-14', 2499.00, 'UPI', 'EXPIRED'),
(2, 1, 4, '2024-04-15', '2025-04-14', 7999.00, 'CARD', 'ACTIVE'),
(3, 2, 1, '2024-02-01', '2024-03-02', 999.00, 'CASH', 'EXPIRED'),
(4, 2, 3, '2024-03-03', '2024-08-30', 4499.00, 'UPI', 'ACTIVE'),
(5, 3, 4, '2024-01-20', '2025-01-10', 7999.00, 'ONLINE', 'ACTIVE'),
(6, 4, 2, '2024-03-01', '2024-05-30', 2499.00, 'CARD', 'ACTIVE'),
(7, 5, 1, '2023-12-10', '2024-01-09', 999.00, 'CASH', 'EXPIRED');
