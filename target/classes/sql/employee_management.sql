CREATE DATABASE IF NOT EXISTS employee_management;
USE employee_management;

-- 1. Bảng Street
CREATE TABLE tbl_street (
    id INT AUTO_INCREMENT PRIMARY KEY,
    street_name VARCHAR(255) NOT NULL
);

-- 2. Bảng Restaurant
CREATE TABLE tbl_restaurant (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    street_id INT,
    FOREIGN KEY (street_id) REFERENCES tbl_street(id)
);

-- 3. Bảng Employee
CREATE TABLE tbl_employee (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    role VARCHAR(100),
    phone VARCHAR(50),
    email VARCHAR(255),
    dob DATE,
    gender ENUM('Male','Female','Other')
);

-- 4. Bảng Account
CREATE TABLE tbl_account (
    account_id INT AUTO_INCREMENT PRIMARY KEY,
    account_name VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    salt VARCHAR(255),
    active BOOLEAN DEFAULT TRUE,
    employee_id INT,
    auth VARCHAR(50),
    FOREIGN KEY (employee_id) REFERENCES tbl_employee(id)
);

-- 5. Bảng Contract
CREATE TABLE tbl_contract (
    contract_id INT AUTO_INCREMENT PRIMARY KEY,
    employee_id INT,
    start_date DATE,
    end_date DATE,
    salary DECIMAL(15,2),
    position VARCHAR(100),
    status ENUM('Active','Expired','Pending'),
    FOREIGN KEY (employee_id) REFERENCES tbl_employee(id)
);

-- 6. Bảng Shift
CREATE TABLE tbl_shift (
    id INT AUTO_INCREMENT PRIMARY KEY,
    shift_name VARCHAR(100),
    start_time TIME,
    end_time TIME
);

-- 7. Bảng Absent
CREATE TABLE tbl_absent (
    id INT AUTO_INCREMENT PRIMARY KEY,
    absent_type VARCHAR(100),
    reason TEXT,
    description TEXT
);

-- 8. Bảng Work Schedule
CREATE TABLE tbl_work_schedule (
    id INT AUTO_INCREMENT PRIMARY KEY,
    employee_id INT,
    shift_id INT,
    work_date DATE,
    come_late BOOLEAN DEFAULT FALSE,
    early_leave BOOLEAN DEFAULT FALSE,
    absent_id INT,
    time_work DECIMAL(5,2),
    total_ot DECIMAL(5,2),
    check_in_time TIME,
    check_out_time TIME,
    FOREIGN KEY (employee_id) REFERENCES tbl_employee(id),
    FOREIGN KEY (shift_id) REFERENCES tbl_shift(id),
    FOREIGN KEY (absent_id) REFERENCES tbl_absent(id)
);

-- 9. Bảng OT Type
CREATE TABLE tbl_ot_type (
    id INT AUTO_INCREMENT PRIMARY KEY,
    ot_name VARCHAR(100),
    ot_start TIME,
    ot_end TIME
);

-- 10. Bảng OT Junction
CREATE TABLE tbl_ot_junction (
    id INT AUTO_INCREMENT PRIMARY KEY,
    work_schedule_id INT,
    ot_type_id INT,
    ot_check_in_time TIME,
    ot_check_out_time TIME,
    ot_confirm BOOLEAN DEFAULT FALSE,
    FOREIGN KEY (work_schedule_id) REFERENCES tbl_work_schedule(id),
    FOREIGN KEY (ot_type_id) REFERENCES tbl_ot_type(id)
);

-- 11. Bảng Employee Restaurant (liên kết nhiều-nhiều)
CREATE TABLE tbl_employee_restaurant (
    id INT AUTO_INCREMENT PRIMARY KEY,
    employee_id INT,
    restaurant_id INT,
    FOREIGN KEY (employee_id) REFERENCES tbl_employee(id),
    FOREIGN KEY (restaurant_id) REFERENCES tbl_restaurant(id)
);

-- 12. Bảng Monthly Summary
CREATE TABLE tbl_monthly_summary (
    id INT AUTO_INCREMENT PRIMARY KEY,
    employee_id INT,
    total_shift INT DEFAULT 0,
    bonus DECIMAL(10,2) DEFAULT 0,
    final_salary DECIMAL(15,2) DEFAULT 0,
    status ENUM('Pending','Approved','Paid') DEFAULT 'Pending',
    month INT,
    year INT,
    total_come_late INT DEFAULT 0,
    total_early_leave INT DEFAULT 0,
    total_over_time DECIMAL(10,2) DEFAULT 0,
    total_work_time DECIMAL(10,2) DEFAULT 0,
    al_used DECIMAL(10,2) DEFAULT 0,
    total_work_salary DECIMAL(15,2) DEFAULT 0,
    total_ot_salary DECIMAL(15,2) DEFAULT 0,
    FOREIGN KEY (employee_id) REFERENCES tbl_employee(id)
);
