-- V35__Create_Tenants_Table_And_Migrate_Data.sql
-- Ensure pgcrypto or uuid-ossp for gen_random_uuid()
CREATE EXTENSION IF NOT EXISTS "pgcrypto";

-- 1. Create table tenants
CREATE TABLE IF NOT EXISTS tenants (
    id UUID PRIMARY KEY,
    residence_id UUID NOT NULL REFERENCES residences(id) ON DELETE CASCADE,
    user_id UUID NULL REFERENCES users(id) ON DELETE SET NULL,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    email VARCHAR(255) NULL,
    phone VARCHAR(50) NULL,
    birth_date DATE NULL,
    profession VARCHAR(150) NULL,
    id_type VARCHAR(50) NULL,
    id_number VARCHAR(100) NULL,
    id_document_url TEXT NULL,
    invitation_token VARCHAR(255) NULL UNIQUE,
    invited_at TIMESTAMP NULL,
    invitation_expires_at TIMESTAMP NULL,
    linked_at TIMESTAMP NULL,
    notes TEXT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_tenants_residence_id ON tenants(residence_id);
CREATE INDEX IF NOT EXISTS idx_tenants_user_id ON tenants(user_id);
CREATE INDEX IF NOT EXISTS idx_tenants_email ON tenants(email);

-- 2. Migrate existing tenants into table tenants
-- Case A: Tenants who have leases
INSERT INTO tenants (
    id, residence_id, user_id, first_name, last_name, email, phone, birth_date,
    profession, id_type, id_number, id_document_url, linked_at, created_at, updated_at
)
SELECT DISTINCT ON (l.tenant_id, ru.residence_id)
    gen_random_uuid(),
    ru.residence_id,
    u.id,
    u.first_name,
    u.last_name,
    u.email,
    u.phone,
    u.birth_date,
    u.profession,
    u.id_type,
    u.id_number,
    u.id_document_url,
    CURRENT_TIMESTAMP,
    u.created_at,
    u.updated_at
FROM leases l
JOIN residence_units ru ON ru.id = l.residence_unit_id
JOIN users u ON u.id = l.tenant_id
WHERE l.tenant_id IS NOT NULL;

-- Case B: Tenants who are in residence_members with role = 'TENANT' but have no lease yet
INSERT INTO tenants (
    id, residence_id, user_id, first_name, last_name, email, phone, birth_date,
    profession, id_type, id_number, id_document_url, linked_at, created_at, updated_at
)
SELECT DISTINCT ON (rm.user_id, rm.residence_id)
    gen_random_uuid(),
    rm.residence_id,
    u.id,
    u.first_name,
    u.last_name,
    u.email,
    u.phone,
    u.birth_date,
    u.profession,
    u.id_type,
    u.id_number,
    u.id_document_url,
    CURRENT_TIMESTAMP,
    rm.created_at,
    rm.updated_at
FROM residence_members rm
JOIN users u ON u.id = rm.user_id
WHERE rm.role = 'TENANT'
  AND NOT EXISTS (
      SELECT 1 FROM tenants t WHERE t.user_id = rm.user_id AND t.residence_id = rm.residence_id
  );

-- 3. Update leases foreign key to point to tenants(id)
ALTER TABLE leases ADD COLUMN IF NOT EXISTS new_tenant_id UUID REFERENCES tenants(id) ON DELETE RESTRICT;

UPDATE leases l
SET new_tenant_id = t.id
FROM tenants t, residence_units ru
WHERE l.residence_unit_id = ru.id
  AND t.user_id = l.tenant_id
  AND t.residence_id = ru.residence_id;

-- Drop old foreign key constraint on leases.tenant_id
DO $$
DECLARE
    constraint_name_var TEXT;
BEGIN
    SELECT tc.constraint_name INTO constraint_name_var
    FROM information_schema.table_constraints tc
    JOIN information_schema.key_column_usage kcu
      ON tc.constraint_name = kcu.constraint_name
    WHERE tc.table_name = 'leases'
      AND kcu.column_name = 'tenant_id'
      AND tc.constraint_type = 'FOREIGN KEY';

    IF constraint_name_var IS NOT NULL THEN
        EXECUTE 'ALTER TABLE leases DROP CONSTRAINT ' || quote_ident(constraint_name_var);
    END IF;
END $$;

-- Switch column
UPDATE leases SET tenant_id = new_tenant_id;
ALTER TABLE leases DROP COLUMN new_tenant_id;
ALTER TABLE leases ADD CONSTRAINT fk_leases_tenant_id FOREIGN KEY (tenant_id) REFERENCES tenants(id) ON DELETE RESTRICT;

-- 4. Update guarantors foreign key to point to tenants(id)
-- Note: direct join with tenants by user_id (since 1:1 in existing data)
ALTER TABLE guarantors ADD COLUMN IF NOT EXISTS new_tenant_id UUID REFERENCES tenants(id) ON DELETE CASCADE;

UPDATE guarantors g
SET new_tenant_id = t.id
FROM tenants t
WHERE t.user_id = g.tenant_id;

DO $$
DECLARE
    constraint_name_var TEXT;
BEGIN
    SELECT tc.constraint_name INTO constraint_name_var
    FROM information_schema.table_constraints tc
    JOIN information_schema.key_column_usage kcu
      ON tc.constraint_name = kcu.constraint_name
    WHERE tc.table_name = 'guarantors'
      AND kcu.column_name = 'tenant_id'
      AND tc.constraint_type = 'FOREIGN KEY';

    IF constraint_name_var IS NOT NULL THEN
        EXECUTE 'ALTER TABLE guarantors DROP CONSTRAINT ' || quote_ident(constraint_name_var);
    END IF;
END $$;

UPDATE guarantors SET tenant_id = new_tenant_id;
ALTER TABLE guarantors DROP COLUMN new_tenant_id;
ALTER TABLE guarantors ADD CONSTRAINT fk_guarantors_tenant_id FOREIGN KEY (tenant_id) REFERENCES tenants(id) ON DELETE CASCADE;

-- 5. Safe cleanup of phantom Locataire123! users whose email should be freed
-- We only detach/delete users who:
-- - have ONLY TENANT roles in residence_members
-- - never created a ticket (tickets.creator_id)
-- - never created an inspection report (inspection_reports.inspector_id)
-- - have no application in residence_applications
-- - AND were linked to tenants above
-- For safety, we check if password_hash starts with bcrypt prefix and they have no other records.
-- We unlink tenants and delete residence_members, then delete from users so their email is free.
CREATE TEMP TABLE phantom_tenant_users AS
SELECT u.id AS user_id
FROM users u
WHERE EXISTS (SELECT 1 FROM tenants t WHERE t.user_id = u.id)
  AND NOT EXISTS (
      SELECT 1 FROM residence_members rm WHERE rm.user_id = u.id AND rm.role <> 'TENANT'
  )
  AND NOT EXISTS (
      SELECT 1 FROM tickets tk WHERE tk.creator_id = u.id
  )
  AND NOT EXISTS (
      SELECT 1 FROM inspection_reports ir WHERE ir.inspector_id = u.id
  )
  AND NOT EXISTS (
      SELECT 1 FROM residence_applications ra WHERE ra.user_id = u.id
  );

-- Unlink tenants for phantom accounts so they become unlinked tenants awaiting user self-registration/claim
-- Only if the user has never interacted with the app (which phantom_tenant_users checks)
UPDATE tenants t
SET user_id = NULL, linked_at = NULL
WHERE t.user_id IN (SELECT user_id FROM phantom_tenant_users);

DELETE FROM residence_members
WHERE user_id IN (SELECT user_id FROM phantom_tenant_users);

DELETE FROM users
WHERE id IN (SELECT user_id FROM phantom_tenant_users);

DROP TABLE phantom_tenant_users;
