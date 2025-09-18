CREATE DATABASE IF NOT EXISTS vehicle;
USE vehicle;

CREATE TABLE IF NOT EXISTS RegistrationPage (
    name VARCHAR(20),
    userid VARCHAR(10),
    mobilenumber BIGINT,
    emailid VARCHAR(30),
    password VARCHAR(10)
);

CREATE TABLE IF NOT EXISTS sRegistrationPage (
    name VARCHAR(20),
    userid VARCHAR(10),
    mobilenumber BIGINT,
    emailid VARCHAR(30),
    password VARCHAR(10)
);

CREATE TABLE IF NOT EXISTS VehicleBooking (
    id INT AUTO_INCREMENT PRIMARY KEY,
    vehicleType VARCHAR(10),
    weight INT,
    fromLocation VARCHAR(100),
    toLocation VARCHAR(100),
    fromDate VARCHAR(20),
    toDate VARCHAR(20),
    status VARCHAR(20) DEFAULT 'Pending'
);
ALTER TABLE VehicleBooking ADD COLUMN status VARCHAR(20) DEFAULT 'Pending';
ALTER TABLE VehicleBooking ADD COLUMN confirmed_by VARCHAR(10);


SELECT * FROM RegistrationPage; 
SELECT * FROM sRegistrationPage;
SELECT * FROM VehicleBooking;
