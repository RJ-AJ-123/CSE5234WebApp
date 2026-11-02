-- The 5 products from the Lab 7 hardcoded list. PRODUCT_ID is the API id (p1..p5),
-- so the frontend and order-processing keep working unchanged.
INSERT INTO ITEM (PRODUCT_ID, NAME, DESCRIPTION, AVAILABLE_QUANTITY, UNIT_PRICE, IMAGE_URL, CATEGORY_ID, CATEGORY) VALUES
('p1', 'Wireless Mouse',
 'A compact mouse that connects over a 2.4 GHz USB receiver, with a quiet click and a smooth optical sensor. It runs for months on a single AA battery.',
 50, 24.99, 'placeholder1.png', 'input-devices', 'Input Devices'),
('p2', 'Mechanical Keyboard',
 'A full-size keyboard with tactile mechanical switches and white backlighting. Its solid build and detachable USB-C cable make it ready for long typing sessions.',
 20, 89.99, 'placeholder2.png', 'input-devices', 'Input Devices'),
('p3', 'USB-C Hub',
 'Turns one USB-C port into HDMI, two USB-A ports, an SD card reader and pass-through charging. Its slim aluminum body fits easily in a laptop bag.',
 35, 34.50, 'placeholder3.png', 'accessories', 'Accessories'),
('p4', 'Noise-Cancelling Headphones',
 'Over-ear headphones with active noise cancelling that quiets trains, offices and airplanes. Up to 30 hours of battery life and soft cushions for all-day comfort.',
 10, 149.00, 'placeholder4.png', 'audio', 'Audio'),
('p5', 'Laptop Stand',
 'An adjustable aluminum stand that raises your laptop to eye level for better posture. It folds flat for travel, and its open design keeps your laptop cool.',
 25, 39.95, 'placeholder5.png', 'accessories', 'Accessories');
