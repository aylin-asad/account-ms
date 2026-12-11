-- Demo users: all passwords are Password123! (BCrypt).
INSERT INTO users (id,first_name,last_name,email,password,role,created_at) VALUES
(1,'Aylin','Aliyeva','aylin@example.com','$2b$10$0123456789abcdefghijkeYkRxjjiOaAHnjJcV8Wyf5x9a8soLALm','USER',CURRENT_TIMESTAMP),
(2,'Murad','Hasanov','murad@example.com','$2b$10$0123456789abcdefghijkeYkRxjjiOaAHnjJcV8Wyf5x9a8soLALm','USER',CURRENT_TIMESTAMP),
(3,'Leyla','Mammadova','leyla@example.com','$2b$10$0123456789abcdefghijkeYkRxjjiOaAHnjJcV8Wyf5x9a8soLALm','USER',CURRENT_TIMESTAMP),
(4,'Nigar','Karimova','nigar@example.com','$2b$10$0123456789abcdefghijkeYkRxjjiOaAHnjJcV8Wyf5x9a8soLALm','USER',CURRENT_TIMESTAMP),
(5,'Admin','User','admin@example.com','$2b$10$0123456789abcdefghijkeYkRxjjiOaAHnjJcV8Wyf5x9a8soLALm','ADMIN',CURRENT_TIMESTAMP)
ON CONFLICT DO NOTHING;
INSERT INTO accounts (id,account_number,currency,balance,status,user_id,created_at) VALUES
(1,'AZ0000000000000001','AZN',1000,'ACTIVE',1,CURRENT_TIMESTAMP),
(2,'AZ0000000000000002','USD',800,'ACTIVE',1,CURRENT_TIMESTAMP),
(3,'AZ0000000000000003','AZN',150,'BLOCKED',2,CURRENT_TIMESTAMP),
(4,'AZ0000000000000004','EUR',500,'ACTIVE',2,CURRENT_TIMESTAMP),
(5,'AZ0000000000000005','AZN',300,'ACTIVE',3,CURRENT_TIMESTAMP),
(6,'AZ0000000000000006','USD',0,'CLOSED',3,CURRENT_TIMESTAMP),
(7,'AZ0000000000000007','EUR',700,'ACTIVE',4,CURRENT_TIMESTAMP),
(8,'AZ0000000000000008','AZN',1100,'ACTIVE',5,CURRENT_TIMESTAMP)
ON CONFLICT DO NOTHING;
SELECT setval(pg_get_serial_sequence('users','id'), GREATEST((SELECT MAX(id) FROM users),5));
SELECT setval(pg_get_serial_sequence('accounts','id'), GREATEST((SELECT MAX(id) FROM accounts),8));
