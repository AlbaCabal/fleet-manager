-- Fleet Manager - database schema (MySQL 8+)
-- Usage: mysql -u <user> -p < database/schema.sql      (then run seed.sql)

CREATE DATABASE IF NOT EXISTS fleetManager CHARACTER SET utf8mb4;
USE fleetManager;

DROP TABLE IF EXISTS notification;
DROP TABLE IF EXISTS reservation;
DROP TABLE IF EXISTS incident;
DROP TABLE IF EXISTS vehicle;
DROP TABLE IF EXISTS user;
DROP TABLE IF EXISTS role;
DROP TABLE IF EXISTS employee;
DROP TABLE IF EXISTS job_position;
DROP TABLE IF EXISTS job_category;
DROP TABLE IF EXISTS department;
DROP TABLE IF EXISTS office;
DROP TABLE IF EXISTS company;

CREATE TABLE company (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    legal_name VARCHAR(255) NOT NULL,
    trade_name VARCHAR(255),
    legal_form VARCHAR(100),
    tax_id VARCHAR(20) UNIQUE NOT NULL,
    tax_address VARCHAR(255),
    phone VARCHAR(50),
    email VARCHAR(100)
);

CREATE TABLE office (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    company_id BIGINT NOT NULL,
    type VARCHAR(50),
    contact_email VARCHAR(100),
    street VARCHAR(255),
    number VARCHAR(20),
    postal_code VARCHAR(10),
    city VARCHAR(100),
    province VARCHAR(100),
    FOREIGN KEY (company_id) REFERENCES company(id)
);

CREATE TABLE department (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    company_id BIGINT NOT NULL,
    code VARCHAR(20),
    name VARCHAR(100),
    description TEXT,
    FOREIGN KEY (company_id) REFERENCES company(id)
);

CREATE TABLE job_category (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    company_id BIGINT NOT NULL,
    agreement VARCHAR(100),
    professional_group VARCHAR(100),
    level VARCHAR(50),
    description TEXT,
    FOREIGN KEY (company_id) REFERENCES company(id)
);

CREATE TABLE job_position (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    office_id BIGINT NOT NULL,
    department_id BIGINT NOT NULL,
    job_category_reference BIGINT NOT NULL,
    name VARCHAR(100),
    job_description TEXT,
    work_schedule VARCHAR(50),
    work_mode VARCHAR(50),
    active BOOLEAN DEFAULT TRUE,
    FOREIGN KEY (office_id) REFERENCES office(id),
    FOREIGN KEY (department_id) REFERENCES department(id),
    FOREIGN KEY (job_category_reference) REFERENCES job_category(id)
);

CREATE TABLE employee (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    current_position_id BIGINT,
    current_category_id BIGINT,
    national_id VARCHAR(20) UNIQUE NOT NULL,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(150),
    corporate_email VARCHAR(100) UNIQUE,
    personal_email VARCHAR(100),
    phone VARCHAR(50),
    address VARCHAR(255),
    social_security_number VARCHAR(20),
    birth_date DATE,
    start_date DATE,
    end_date DATE,
    employment_status VARCHAR(50),
    FOREIGN KEY (current_position_id) REFERENCES job_position(id),
    FOREIGN KEY (current_category_id) REFERENCES job_category(id)
);

CREATE TABLE role (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) UNIQUE NOT NULL
);

CREATE TABLE user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    employee_id BIGINT,
    username VARCHAR(100) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,   -- PBKDF2 hash, see PasswordHasher
    active BOOLEAN DEFAULT TRUE,
    role_id BIGINT,
    FOREIGN KEY (employee_id) REFERENCES employee(id),
    FOREIGN KEY (role_id) REFERENCES role(id)
);

CREATE TABLE vehicle (
    license_plate CHAR(7) PRIMARY KEY,
    model VARCHAR(100) NOT NULL,
    kilometers INT NOT NULL DEFAULT 0,
    seats INT NOT NULL,
    fuel_type ENUM('Electric', 'Hybrid', 'Gasoline') NOT NULL,
    availability ENUM('Available', 'Reserved', 'Out of Service') NOT NULL DEFAULT 'Available',
    transmission_type ENUM('Manual', 'Automatic') NOT NULL,
    office_id BIGINT,
    FOREIGN KEY (office_id) REFERENCES office(id)
);

CREATE TABLE incident (
    id INT AUTO_INCREMENT PRIMARY KEY,
    vehicle_license_plate CHAR(7) NOT NULL,
    type ENUM('Breakdown', 'Maintenance', 'Other') NOT NULL,
    cost DECIMAL(10,2),
    description TEXT,
    start_date DATE NOT NULL,
    end_date DATE,
    expected_end_date DATE,
    FOREIGN KEY (vehicle_license_plate) REFERENCES vehicle(license_plate)
);

CREATE TABLE reservation (
    id INT AUTO_INCREMENT PRIMARY KEY,
    vehicle_license_plate CHAR(7) NOT NULL,
    employee_id BIGINT NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    distance_traveled INT NOT NULL DEFAULT 0,
    purpose TEXT,
    status ENUM('Pending', 'Active', 'Completed', 'Cancelled') NOT NULL DEFAULT 'Pending',
    FOREIGN KEY (vehicle_license_plate) REFERENCES vehicle(license_plate),
    FOREIGN KEY (employee_id) REFERENCES employee(id)
);

-- Notifications disappear together with the incident or reservation they refer to.
CREATE TABLE notification (
    id INT AUTO_INCREMENT PRIMARY KEY,
    incident_id INT NOT NULL,
    employee_id BIGINT NOT NULL,
    reservation_id INT NOT NULL,
    date DATE NOT NULL,
    is_read BOOLEAN NOT NULL DEFAULT FALSE,
    comment TEXT,
    INDEX idx_incident (incident_id),
    INDEX idx_employee (employee_id),
    INDEX idx_reservation (reservation_id),
    FOREIGN KEY (incident_id) REFERENCES incident(id) ON DELETE CASCADE,
    FOREIGN KEY (employee_id) REFERENCES employee(id),
    FOREIGN KEY (reservation_id) REFERENCES reservation(id) ON DELETE CASCADE
);
