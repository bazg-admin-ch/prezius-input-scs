-- Delete duplicates of document with the same correlation_id and document_type before creating a unique constraint
DELETE FROM document
WHERE id IN (
    SELECT id
    FROM (
        SELECT id, ROW_NUMBER() OVER (PARTITION BY correlation_id, document_type ORDER BY id) AS r
        FROM document
    ) t
    WHERE r > 1
);
ALTER TABLE document ADD CONSTRAINT uk_document_correlation_id_document_type UNIQUE (correlation_id, document_type);