INSERT INTO agents (first_name, last_name, license_number, email, phone) VALUES ('Marcus', 'Webb', 'AG-100234', 'marcus.webb@carinsurance.example', '512-555-0110');
INSERT INTO agents (first_name, last_name, license_number, email, phone) VALUES ('Dana', 'Kowalski', 'AG-100235', 'dana.kowalski@carinsurance.example', '303-555-0177');

INSERT INTO agent_licensed_states (agent_id, state) VALUES (1, 'TX');
INSERT INTO agent_licensed_states (agent_id, state) VALUES (1, 'OK');
INSERT INTO agent_licensed_states (agent_id, state) VALUES (2, 'CO');

INSERT INTO agent_product_lines (agent_id, product_line) VALUES (1, 'AUTO');
INSERT INTO agent_product_lines (agent_id, product_line) VALUES (1, 'HOME');
INSERT INTO agent_product_lines (agent_id, product_line) VALUES (2, 'AUTO');
INSERT INTO agent_product_lines (agent_id, product_line) VALUES (2, 'UMBRELLA');
