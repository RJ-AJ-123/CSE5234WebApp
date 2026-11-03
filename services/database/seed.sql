-- Insert the Lab 7 catalog only when a product is missing.
-- Re-running this script preserves existing prices, stock, and product edits.
USE cse5234;

INSERT INTO ITEM (PRODUCT_ID, NAME, UNIT_PRICE, AVAILABLE_QUANTITY, IMAGE_URL, CATEGORY_ID, CATEGORY, DESCRIPTION)
VALUES
('p1', 'Wireless Mouse', 24.99, 50, 'placeholder1.png', 'input-devices', 'Input Devices',
 'A compact mouse that connects over a 2.4 GHz USB receiver, with a quiet click and a smooth optical sensor. It runs for months on a single AA battery.'),
('p2', 'Mechanical Keyboard', 89.99, 20, 'placeholder2.png', 'input-devices', 'Input Devices',
 'A full-size keyboard with tactile mechanical switches and white backlighting. Its solid build and detachable USB-C cable make it ready for long typing sessions.'),
('p3', 'USB-C Hub', 34.50, 35, 'placeholder3.png', 'accessories', 'Accessories',
 'Turns one USB-C port into HDMI, two USB-A ports, an SD card reader and pass-through charging. Its slim aluminum body fits easily in a laptop bag.'),
('p4', 'Noise-Cancelling Headphones', 149.00, 10, 'placeholder4.png', 'audio', 'Audio',
 'Over-ear headphones with active noise cancelling that quiets trains, offices and airplanes. Up to 30 hours of battery life and soft cushions for all-day comfort.'),
('p5', 'Laptop Stand', 39.95, 25, 'placeholder5.png', 'accessories', 'Accessories',
 'An adjustable aluminum stand that raises your laptop to eye level for better posture. It folds flat for travel, and its open design keeps your laptop cool.')
ON DUPLICATE KEY UPDATE PRODUCT_ID = PRODUCT_ID;
