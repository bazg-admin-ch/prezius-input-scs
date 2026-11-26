import { PreziusFile } from './PreziusFile';
import { DocumentType } from './enums/DocumentType';

export interface PreziusDocument {
  documentId: string;
  locked?: boolean;
  files: PreziusFile[];
  documentType: DocumentType;
}
