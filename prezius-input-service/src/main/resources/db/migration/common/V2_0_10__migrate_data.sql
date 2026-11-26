UPDATE document SET document_type_code = document_type WHERE document_type_code IS NULL;
ALTER TABLE document ALTER COLUMN document_type DROP NOT null;
ALTER TABLE document ALTER COLUMN document_type_code SET NOT NULL;

UPDATE document
SET doc_type = 'INVOICE'
WHERE document_type_code = 'PLRGK';

UPDATE document
SET doc_type = 'CERTIFICATE_REPORT'
WHERE document_type_code = 'APEAN';

UPDATE document
SET doc_type = 'COMPLAINT_PROTOCOL'
WHERE document_type_code = 'APEBP';

UPDATE document
SET doc_type = 'IMAGE'
WHERE document_type_code = 'APEQB';

UPDATE document
SET doc_type = 'MATERIAL_CERTIFICATE'
WHERE document_type_code = 'APGMZ';

UPDATE document
SET doc_type = 'DRAWING'
WHERE document_type_code = 'APGPZ';

UPDATE document
SET doc_type = 'ADDITIONAL_DOCUMENT'
WHERE document_type_code = 'APGZD';

ALTER TABLE document ALTER COLUMN doc_type SET NOT NULL;
