-- INSERT INTO roles (name) VALUES ('ROLE_OPERATOR') ON CONFLICT (name) DO NOTHING;
-- INSERT INTO roles (name) VALUES ('ROLE_ENGINEER') ON CONFLICT (name) DO NOTHING;
-- INSERT INTO roles (name) VALUES ('ROLE_OVEN_MANAGER') ON CONFLICT (name) DO NOTHING;
-- INSERT INTO roles (name) VALUES ('ROLE_ADMIN') ON CONFLICT (name) DO NOTHING;


INSERT INTO roles (name) VALUES
    ('ROLE_ADMIN'), ('ROLE_OPERATOR'), ('ROLE_ENGINEER'), ('ROLE_OVEN_MANAGER')
ON CONFLICT (name) DO NOTHING;


INSERT INTO users (name, email) VALUES
    ('Mei Lian', 'meilian@gmail.com'),
    ('Sheck', 'sheck@gmail.com'),
    ('You Zu', 'youzu@gmail.com'),
    ('Shau Jie K', 'k.shaujie@gmail.com'),
    ON CONFLICT (email) DO NOTHING;

-- Link users to roles (this is the users_roles insert)
/*
same as  INSERT INTO users_roles (user_id, role_id) VALUES (1, 1), (1, 2);
where assume user_id 1 is naruto
*/
INSERT INTO users_roles (user_id, role_id)
SELECT u.user_id, r.role_id
FROM (VALUES
          ('meilian@gmail.com','ROLE_OPERATOR'),
          ('Sheck@gmail.com', 'ROLE_OPERATOR'),
          ('Sheck@gmail.com', 'ROLE_ENGINEER'),
          ('youzu@gmail.com', 'ROLE_OPERATOR'),
          ('youzu@gmail.com', 'ROLE_OVEN_MANAGER'),
          ('k.shaujie@gmail.com', 'ROLE_OPERATOR'),
          ('k.shaujie@gmail.com', 'ROLE_ADMIN'),
          ('k.shaujie@gmail.com', 'ROLE_ENGINEER'),

     ) AS v(email, role_name)
         JOIN users u ON u.email = v.email
         JOIN roles r ON r.name  = v.role_name
    ON CONFLICT DO NOTHING;