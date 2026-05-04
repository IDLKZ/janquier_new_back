CREATE TABLE IF NOT EXISTS role_permissions (id BIGSERIAL PRIMARY KEY, created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL, updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL, role_id BIGINT NOT NULL, permission_id BIGINT NOT NULL, CONSTRAINT fk_role_permissions_role_id__id FOREIGN KEY (role_id) REFERENCES roles(id) ON DELETE CASCADE ON UPDATE CASCADE, CONSTRAINT fk_role_permissions_permission_id__id FOREIGN KEY (permission_id) REFERENCES permissions(id) ON DELETE CASCADE ON UPDATE CASCADE);

CREATE INDEX role_permissions_role_id ON role_permissions (role_id);

CREATE INDEX role_permissions_permission_id ON role_permissions (permission_id);

ALTER TABLE role_permissions ADD CONSTRAINT role_permissions_permission_id_role_id_unique UNIQUE (permission_id, role_id);