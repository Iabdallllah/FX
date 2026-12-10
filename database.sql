-- ============================================================
-- Gym Membership System - Oracle DB Setup Script
-- ============================================================
-- Optional: Run as SYSDBA in SQL*Plus to create user 'gym'
--   SQLPLUS / AS SYSDBA
--   CREATE USER gym IDENTIFIED BY 123;
--   GRANT CONNECT, RESOURCE TO gym;
--   ALTER USER gym QUOTA UNLIMITED ON USERS;
--   CONNECT gym/123@localhost:1521/XE
-- (If you use an existing user like 'students/123', update dbConn.java)
-- ============================================================

-- Clean up existing tables if re-running (ignore errors on first run)
DROP TABLE members CASCADE CONSTRAINTS;
DROP TABLE trainers CASCADE CONSTRAINTS;
DROP TABLE plans CASCADE CONSTRAINTS;
DROP TABLE users CASCADE CONSTRAINTS;

-- 1. USERS table (Scene 1: Login Screen)
CREATE TABLE users (
    user_id NUMBER PRIMARY KEY,
    username VARCHAR2(50) UNIQUE NOT NULL,
    password VARCHAR2(50) NOT NULL,
    role VARCHAR2(20) NOT NULL
);

-- 2. PLANS table (Scene 4: Membership Plans)
CREATE TABLE plans (
    plan_id NUMBER PRIMARY KEY,
    plan_name VARCHAR2(50) NOT NULL,
    duration_months NUMBER NOT NULL,
    price NUMBER(10, 2) NOT NULL
);

-- 3. TRAINERS table (Scene 5: Trainers Management)
CREATE TABLE trainers (
    trainer_id NUMBER PRIMARY KEY,
    name VARCHAR2(60) NOT NULL,
    phone VARCHAR2(20) NOT NULL,
    specialty VARCHAR2(30) NOT NULL,
    salary NUMBER(10, 2) NOT NULL
);

-- 4. MEMBERS table (Scene 3, 6, 7: Members with Foreign Keys)
CREATE TABLE members (
    member_id NUMBER PRIMARY KEY,
    name VARCHAR2(60) NOT NULL,
    phone VARCHAR2(20) NOT NULL,
    gender VARCHAR2(10) NOT NULL,
    plan_id NUMBER NOT NULL,
    trainer_id NUMBER NOT NULL,
    status VARCHAR2(20) NOT NULL,
    CONSTRAINT fk_members_plan FOREIGN KEY (plan_id) REFERENCES plans(plan_id),
    CONSTRAINT fk_members_trainer FOREIGN KEY (trainer_id) REFERENCES trainers(trainer_id)
);

-- ============================================================
-- Sample Seed Data
-- ============================================================

-- Users (Admin and Receptionist accounts for Login)
INSERT INTO users (user_id, username, password, role) VALUES (1, 'admin', '123', 'Admin');
INSERT INTO users (user_id, username, password, role) VALUES (2, 'rec', '123', 'Receptionist');

-- Plans (Monthly, 3 Months, Annual)
INSERT INTO plans (plan_id, plan_name, duration_months, price) VALUES (1, 'Monthly', 1, 500);
INSERT INTO plans (plan_id, plan_name, duration_months, price) VALUES (2, '3 Months', 3, 1300);
INSERT INTO plans (plan_id, plan_name, duration_months, price) VALUES (3, 'Annual', 12, 4500);

-- Trainers (Fitness, Bodybuilding, Cardio)
INSERT INTO trainers (trainer_id, name, phone, specialty, salary) VALUES (1, 'Ahmed Ali', '01012345678', 'Bodybuilding', 6000);
INSERT INTO trainers (trainer_id, name, phone, specialty, salary) VALUES (2, 'Omar Hassan', '01123456789', 'Fitness', 5500);
INSERT INTO trainers (trainer_id, name, phone, specialty, salary) VALUES (3, 'Sara Mahmoud', '01234567890', 'Cardio', 5000);

-- Members (Active and Expired)
INSERT INTO members (member_id, name, phone, gender, plan_id, trainer_id, status) VALUES (101, 'Mohamed Adel', '01011112222', 'Male', 1, 1, 'Active');
INSERT INTO members (member_id, name, phone, gender, plan_id, trainer_id, status) VALUES (102, 'Nourhan Tarek', '01122223333', 'Female', 2, 3, 'Active');
INSERT INTO members (member_id, name, phone, gender, plan_id, trainer_id, status) VALUES (103, 'Karim Samir', '01233334444', 'Male', 3, 2, 'Active');
INSERT INTO members (member_id, name, phone, gender, plan_id, trainer_id, status) VALUES (104, 'Youssef Nabil', '01544445555', 'Male', 1, 2, 'Expired');

COMMIT;
