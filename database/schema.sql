-- BloodConnect MySQL Schema Reference
-- Note: Spring Boot JPA (spring.jpa.hibernate.ddl-auto=update) also auto-creates/updates these tables on startup.

CREATE DATABASE IF NOT EXISTS bloodconnect
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE bloodconnect;

-- Tables created/managed by JPA:
-- 1. users (id, name, email, password, phone, city, address, role, enabled, created_at, updated_at)
-- 2. donor_profiles (id, user_id, blood_group, city, state, age, weight, available, last_donation_date, total_donations, medical_notes, consent_to_share, created_at, updated_at)
-- 3. blood_requests (id, requester_id, patient_name, blood_group, units_required, hospital_name, city, contact_phone, required_date, urgency_level, status, additional_notes, created_at, updated_at)
-- 4. donation_records (id, donor_id, blood_request_id, donation_date, units_donated, notes, created_at)
