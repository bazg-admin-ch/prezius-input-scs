ALTER TABLE document DROP CONSTRAINT IF EXISTS uk_document_correlation_id_document_type_code;
ALTER TABLE document DROP COLUMN IF EXISTS document_type_code;
ALTER TABLE document ADD CONSTRAINT uk_document_correlation_id_doc_type UNIQUE (correlation_id, doc_type);
