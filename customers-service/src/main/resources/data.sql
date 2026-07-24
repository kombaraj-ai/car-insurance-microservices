INSERT INTO policy_holders (first_name, last_name, address, city, state, zip, phone, email, date_of_birth, license_number)
VALUES ('Alex', 'Rivera', '482 Oakwood Ave', 'Austin', 'TX', '78701', '512-555-0142', 'alex.rivera@example.com', '1988-04-12', 'TX-DL-88231190');

INSERT INTO policy_holders (first_name, last_name, address, city, state, zip, phone, email, date_of_birth, license_number)
VALUES ('Priya', 'Nair', '19 Maple Ct', 'Denver', 'CO', '80203', '303-555-0198', 'priya.nair@example.com', '1992-11-03', 'CO-DL-55219087');

INSERT INTO vehicles (vin, make, model, year, license_plate, policy_holder_id)
VALUES ('1HGCM82633A004352', 'Honda', 'Accord', 2021, 'TXA-4821', 1);

INSERT INTO vehicles (vin, make, model, year, license_plate, policy_holder_id)
VALUES ('5YJ3E1EA7KF317000', 'Tesla', 'Model 3', 2023, 'COB-1190', 2);
