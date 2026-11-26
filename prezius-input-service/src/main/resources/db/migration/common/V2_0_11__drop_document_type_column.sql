ALTER TABLE document DROP CONSTRAINT uk_document_correlation_id_document_type;
ALTER TABLE document ADD CONSTRAINT uk_document_correlation_id_document_type_code UNIQUE (correlation_id, document_type_code);
ALTER TABLE document DROP COLUMN IF EXISTS document_type;
