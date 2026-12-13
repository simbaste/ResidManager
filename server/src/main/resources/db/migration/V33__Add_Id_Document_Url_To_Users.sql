-- V33__Add_Id_Document_Url_To_Users.sql
ALTER TABLE users ADD COLUMN IF NOT EXISTS id_document_url TEXT;
