-- ============================================================================
-- Day 7 Assignment - Set 1: Logistics Shipment Analysis (MySQL 8.4 LTS)
-- File: schema_and_seed.sql
-- Purpose: Creates beginner-friendly tables and realistic sample data so you
--          can run and test every query locally.
-- ============================================================================

DROP DATABASE IF EXISTS logistics_day7;
CREATE DATABASE logistics_day7;
USE logistics_day7;

-- 1. Hubs table
CREATE TABLE hubs (
    hub_id INT PRIMARY KEY AUTO_INCREMENT,
    hub_name VARCHAR(100) NOT NULL,
    city VARCHAR(80) NOT NULL,
    region VARCHAR(50) NOT NULL
);

-- 2. Carriers table
CREATE TABLE carriers (
    carrier_id INT PRIMARY KEY AUTO_INCREMENT,
    carrier_name VARCHAR(100) NOT NULL,
    service_tier VARCHAR(30) NOT NULL
);

-- 3. Customers table
CREATE TABLE customers (
    customer_id INT PRIMARY KEY AUTO_INCREMENT,
    customer_name VARCHAR(120) NOT NULL,
    industry VARCHAR(60) NOT NULL
);

-- 4. Employees table (supports self-join for supervisors)
CREATE TABLE employees (
    employee_id INT PRIMARY KEY AUTO_INCREMENT,
    employee_name VARCHAR(100) NOT NULL,
    role_title VARCHAR(80) NOT NULL,
    hub_id INT NULL,
    supervisor_id INT NULL,
    CONSTRAINT fk_emp_hub FOREIGN KEY (hub_id) REFERENCES hubs(hub_id),
    CONSTRAINT fk_emp_sup FOREIGN KEY (supervisor_id) REFERENCES employees(employee_id)
);

-- 5. Shipments table
CREATE TABLE shipments (
    shipment_id INT PRIMARY KEY AUTO_INCREMENT,
    origin_hub_id INT NOT NULL,
    destination_hub_id INT NOT NULL,
    carrier_id INT NOT NULL,
    customer_id INT NOT NULL,
    shipping_cost DECIMAL(10, 2) NOT NULL,
    promised_days INT NOT NULL,
    actual_days INT NOT NULL,
    shipped_date DATE NOT NULL,
    CONSTRAINT fk_ship_origin FOREIGN KEY (origin_hub_id) REFERENCES hubs(hub_id),
    CONSTRAINT fk_ship_dest FOREIGN KEY (destination_hub_id) REFERENCES hubs(hub_id),
    CONSTRAINT fk_ship_carrier FOREIGN KEY (carrier_id) REFERENCES carriers(carrier_id),
    CONSTRAINT fk_ship_customer FOREIGN KEY (customer_id) REFERENCES customers(customer_id)
);

-- 6. Delivery events table
CREATE TABLE delivery_events (
    event_id INT PRIMARY KEY AUTO_INCREMENT,
    shipment_id INT NOT NULL,
    event_status VARCHAR(50) NOT NULL,
    event_timestamp DATETIME NOT NULL,
    notes VARCHAR(255),
    CONSTRAINT fk_evt_shipment FOREIGN KEY (shipment_id) REFERENCES shipments(shipment_id)
);

-- Seed Hubs (4 hubs: Hub 4 has NO outbound shipments intentionally)
INSERT INTO hubs (hub_id, hub_name, city, region) VALUES
(1, 'Northgate Hub', 'Chicago', 'Midwest'),
(2, 'Bayfront Hub', 'Seattle', 'West'),
(3, 'Harborview Hub', 'Newark', 'Northeast'),
(4, 'Sunbelt Hub', 'Phoenix', 'Southwest');

-- Seed Carriers
INSERT INTO carriers (carrier_id, carrier_name, service_tier) VALUES
(1, 'SwiftFreight', 'Express'),
(2, 'ContinentalHaul', 'Standard'),
(3, 'ApexCargo', 'Priority'),
(4, 'MetroMove', 'Economy');

-- Seed Customers (Customer 1 ships to ALL 4 hubs so EVERY-hub queries return a clear result)
INSERT INTO customers (customer_id, customer_name, industry) VALUES
(1, 'OmniRetail Corp', 'Retail'),
(2, 'MedSupply Co', 'Healthcare'),
(3, 'AutoParts Direct', 'Automotive'),
(4, 'FreshHarvest Foods', 'Food & Beverage');

-- Seed Employees
INSERT INTO employees (employee_id, employee_name, role_title, hub_id, supervisor_id) VALUES
(1, 'Elena Vance', 'Regional Operations Director', 1, NULL),
(2, 'Marcus Sterling', 'Hub Manager', 1, 1),
(3, 'Priya Nair', 'Logistics Coordinator', 1, 2),
(4, 'Devon Brooks', 'Hub Manager', 2, 1),
(5, 'Hannah Kim', 'Dispatch Specialist', 2, 4);

-- Seed Shipments
-- Delays: actual_days - promised_days
-- S1: 5 - 3 = +2 days
-- S2: 7 - 3 = +4 days (> 2 days)
-- S3: 6 - 2 = +4 days (> 2 days)
-- S4: 4 - 4 = 0 days
-- S5: 8 - 5 = +3 days (> 2 days)
-- S6: 3 - 3 = 0 days
-- S7: 6 - 3 = +3 days (> 2 days)
-- S8: 5 - 4 = +1 day
INSERT INTO shipments (shipment_id, origin_hub_id, destination_hub_id, carrier_id, customer_id, shipping_cost, promised_days, actual_days, shipped_date) VALUES
(1, 1, 2, 1, 1, 1200.00, 3, 5, '2026-09-01'),
(2, 1, 3, 2, 1, 1850.00, 3, 7, '2026-09-02'),
(3, 2, 1, 2, 1, 1600.00, 2, 6, '2026-09-03'),
(4, 2, 3, 3, 2, 2400.00, 4, 4, '2026-09-04'),
(5, 3, 1, 4, 1, 1100.00, 5, 8, '2026-09-05'),
(6, 3, 2, 1, 3, 2100.00, 3, 3, '2026-09-06'),
(7, 1, 4, 2, 1, 1500.00, 3, 6, '2026-09-07'),
(8, 2, 4, 3, 4, 1950.00, 4, 5, '2026-09-08');

-- Seed Delivery Events
INSERT INTO delivery_events (event_id, shipment_id, event_status, event_timestamp, notes) VALUES
(1, 1, 'PICKED_UP', '2026-09-01 09:00:00', 'Collected from Northgate'),
(2, 1, 'DELIVERED', '2026-09-06 14:30:00', 'Delivered to Bayfront'),
(3, 2, 'DELAYED', '2026-09-05 11:00:00', 'Highway congestion'),
(4, 3, 'DELAYED', '2026-09-07 16:00:00', 'Weather hold'),
(5, 5, 'DELAYED', '2026-09-11 10:15:00', 'Port backlog'),
(6, 6, 'DELIVERED', '2026-09-09 12:00:00', 'On-time arrival');
