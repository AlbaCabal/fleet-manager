-- Fleet Manager - demo data. Run after schema.sql.
-- Demo logins:  alice / admin123 (Administrator)   bob / employee123   carole / employee123
USE fleetManager;

INSERT INTO company (legal_name, trade_name, legal_form, tax_id, tax_address, phone, email) VALUES
('Software Solutions Iberia S.L.', 'SSI Tech', 'S.L.', 'B12345678', 'C/ Innovacion 22, Valencia', '963112233', 'contact@ssitech.example');

INSERT INTO office (company_id, type, contact_email, street, number, postal_code, city, province) VALUES
(1, 'Headquarters', 'valencia@ssitech.example', 'C/ Innovacion', '22', '46001', 'Valencia', 'Valencia'),
(1, 'Branch', 'madrid@ssitech.example', 'Gran Via', '20', '28013', 'Madrid', 'Madrid');

INSERT INTO department (company_id, code, name, description) VALUES
(1, 'DEV', 'Development', 'Backend and frontend development'),
(1, 'HR', 'Human Resources', 'People management'),
(1, 'OPS', 'Operations', 'Fleet and facilities');

INSERT INTO job_category (company_id, agreement, professional_group, level, description) VALUES
(1, 'IT Agreement', 'Developer', 'II', 'Senior developer'),
(1, 'IT Agreement', 'Management', 'IV', 'Team management'),
(1, 'General', 'Operations', 'III', 'Operations staff');

INSERT INTO job_position (office_id, department_id, job_category_reference, name, job_description, work_schedule, work_mode, active) VALUES
(1, 1, 1, 'Backend Developer', 'Java development', 'Full-time', 'Hybrid', TRUE),
(1, 2, 2, 'HR Manager', 'Employee management', 'Full-time', 'On-site', TRUE),
(2, 3, 3, 'Fleet Coordinator', 'Vehicle logistics', 'Full-time', 'On-site', TRUE);

INSERT INTO employee (current_position_id, current_category_id, national_id, first_name, last_name, corporate_email, personal_email, phone, address, social_security_number, birth_date, start_date, end_date, employment_status) VALUES
(1, 1, '11111111A', 'Alice', 'Smith', 'alice@ssitech.example', 'alice@mail.example', '600000001', 'Valencia', '280000000001', '1995-01-10', '2022-01-01', NULL, 'Active'),
(2, 2, '22222222B', 'Bob', 'Johnson', 'bob@ssitech.example', 'bob@mail.example', '600000002', 'Valencia', '280000000002', '1990-02-15', '2021-03-10', NULL, 'Active'),
(3, 3, '33333333C', 'Carole', 'Brown', 'carole@ssitech.example', 'carole@mail.example', '600000003', 'Madrid', '280000000003', '1998-06-20', '2023-01-20', NULL, 'Active');

INSERT INTO role (name) VALUES ('Administrator'), ('Employee');

INSERT INTO user (employee_id, username, password_hash, active, role_id) VALUES
(1, 'alice', 'pbkdf2$120000$tksa3GOwG8ZraMQsLaeRrQ==$xeKTz+SPvr3ETt7RFmex6lPYsMINQZc1PcL7mPqfB3c=', TRUE, 1),
(2, 'bob', 'pbkdf2$120000$+tFUP+NUVKH53ICkFLApNA==$46OrpsCl7on5dRCg9s7lKaEPznGZ5b2b4USil1AN1h8=', TRUE, 2),
(3, 'carole', 'pbkdf2$120000$vaUUvgeiCG0SEuWrGsM6rQ==$kMq1OZuYqBt7r37jhLzjc3YEdiT18uUtldA5WWGoAk0=', TRUE, 2);

INSERT INTO vehicle (license_plate, model, kilometers, seats, fuel_type, availability, transmission_type, office_id) VALUES
('1111BBB', 'Toyota Corolla', 45000, 5, 'Hybrid', 'Available', 'Automatic', 1),
('2222CCC', 'Tesla Model 3', 15000, 5, 'Electric', 'Available', 'Automatic', 1),
('3333CCC', 'Ford Focus', 70000, 5, 'Gasoline', 'Out of Service', 'Manual', 2),
('4444DDD', 'Seat Leon', 50000, 5, 'Gasoline', 'Available', 'Manual', 2),
('5555FFF', 'Hyundai Ioniq', 12000, 5, 'Hybrid', 'Available', 'Automatic', 1);

-- 3333CCC has an open breakdown (matches its "Out of Service" status); the others are closed.
INSERT INTO incident (vehicle_license_plate, type, cost, description, start_date, end_date, expected_end_date) VALUES
('1111BBB', 'Maintenance', 250.00, 'Oil change', CURDATE() - INTERVAL 60 DAY, CURDATE() - INTERVAL 59 DAY, CURDATE() - INTERVAL 59 DAY),
('4444DDD', 'Maintenance', 400.00, 'Brake replacement', CURDATE() - INTERVAL 30 DAY, CURDATE() - INTERVAL 28 DAY, CURDATE() - INTERVAL 28 DAY),
('3333CCC', 'Breakdown', 1200.00, 'Engine issue', CURDATE() - INTERVAL 3 DAY, NULL, CURDATE() + INTERVAL 10 DAY);

INSERT INTO reservation (vehicle_license_plate, employee_id, start_date, end_date, distance_traveled, purpose, status) VALUES
('1111BBB', 1, CURDATE() - INTERVAL 20 DAY, CURDATE() - INTERVAL 18 DAY, 350, 'Client visit', 'Completed'),
('2222CCC', 2, CURDATE() - INTERVAL 10 DAY, CURDATE() - INTERVAL 9 DAY, 120, 'Conference', 'Completed'),
('3333CCC', 3, CURDATE() - INTERVAL 5 DAY, CURDATE() + INTERVAL 2 DAY, 0, 'Site inspection', 'Cancelled'),
('5555FFF', 2, CURDATE() + INTERVAL 3 DAY, CURDATE() + INTERVAL 5 DAY, 0, 'Marketing event', 'Pending'),
('4444DDD', 1, CURDATE() + INTERVAL 7 DAY, CURDATE() + INTERVAL 9 DAY, 0, 'Operations meeting', 'Pending');

INSERT INTO notification (incident_id, employee_id, reservation_id, date, is_read, comment) VALUES
(3, 3, 3, CURDATE() - INTERVAL 3 DAY, FALSE, 'An incident has been reported involving the vehicle 3333CCC. Your booking #3 has been cancelled.');
