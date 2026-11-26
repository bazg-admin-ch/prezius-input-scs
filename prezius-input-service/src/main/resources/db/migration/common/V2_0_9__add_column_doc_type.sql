ALTER TABLE document ADD COLUMN IF NOT EXISTS document_type_code varchar(255);
ALTER TABLE document ADD COLUMN IF NOT EXISTS doc_type varchar(255);
