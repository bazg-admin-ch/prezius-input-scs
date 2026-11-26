import { ComponentFixture, TestBed } from '@angular/core/testing';
import { CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { of, throwError } from 'rxjs';
import { HttpResponse, HttpErrorResponse, HttpHeaders } from '@angular/common/http';
import { FileDownloadComponent } from './file-download.component';
import { InputService } from '../services/input.service';

describe('FileDownloadComponent', (): void => {
  let component: FileDownloadComponent;
  let fixture: ComponentFixture<FileDownloadComponent>;
  let inputServiceMock: jest.Mocked<Partial<InputService>>;
  let activatedRouteMock: Partial<ActivatedRoute>;

  beforeEach(async (): Promise<void> => {
    inputServiceMock = {
      downloadFile: jest.fn()
    };

    activatedRouteMock = {
      snapshot: {
        params: { fileId: 'test-file-id' }
      } as any
    };

    await TestBed.configureTestingModule({
      imports: [FileDownloadComponent],
      providers: [
        { provide: InputService, useValue: inputServiceMock },
        { provide: ActivatedRoute, useValue: activatedRouteMock }
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA]
    }).compileComponents();

    fixture = TestBed.createComponent(FileDownloadComponent);
    component = fixture.componentInstance;
  });

  it('should create the component', (): void => {
    const mockResponse = new HttpResponse<Blob>({
      body: new Blob(['file content'], { type: 'application/pdf' }),
      headers: new HttpHeaders({ 'Content-Disposition': 'attachment; filename="test.pdf"' }),
      status: 200
    });
    inputServiceMock.downloadFile.mockReturnValue(of(mockResponse));
    fixture.detectChanges();
    expect(component).toBeTruthy();
  });

  it('should call downloadFile with fileId from route params on init', (): void => {
    const mockResponse = new HttpResponse<Blob>({
      body: new Blob(['content'], { type: 'application/pdf' }),
      headers: new HttpHeaders({ 'Content-Disposition': 'attachment; filename="test.pdf"' }),
      status: 200
    });
    inputServiceMock.downloadFile.mockReturnValue(of(mockResponse));

    component.ngOnInit();

    expect(inputServiceMock.downloadFile).toHaveBeenCalledWith('test-file-id');
  });

  it('should trigger download with correct filename from Content-Disposition header', (): void => {
    const mockBlob = new Blob(['content'], { type: 'application/pdf' });
    const mockResponse = new HttpResponse<Blob>({
      body: mockBlob,
      headers: new HttpHeaders({ 'Content-Disposition': 'attachment; filename="document.pdf"' }),
      status: 200
    });
    inputServiceMock.downloadFile.mockReturnValue(of(mockResponse));

    const mockUrl = 'blob:http://localhost/test';
    Object.defineProperty(window.URL, 'createObjectURL', {
      value: jest.fn().mockReturnValue(mockUrl),
      writable: true
    });
    const mockAnchor = { href: '', download: '', click: jest.fn() };
    jest.spyOn(document, 'createElement').mockReturnValue(mockAnchor as any);
    jest.spyOn(window, 'close').mockImplementation(() => {});

    component.ngOnInit();

    expect(mockAnchor.href).toBe(mockUrl);
    expect(mockAnchor.download).toBe('document.pdf');
    expect(mockAnchor.click).toHaveBeenCalled();
  });

  it('fileDownloadErrorHandler should close window and rethrow error', (done): void => {
    const error = new HttpErrorResponse({ status: 404 });
    const closeWindowSpy = jest.spyOn(window, 'close').mockImplementation(() => {});

    component.fileDownloadErrorHandler(error).subscribe({
      error: err => {
        expect(closeWindowSpy).toHaveBeenCalled();
        expect(err).toBe(error);
        closeWindowSpy.mockRestore();
        done();
      }
    });
  });

  it('should handle error from downloadFile gracefully', (): void => {
    const error = new HttpErrorResponse({ status: 500 });
    inputServiceMock.downloadFile.mockReturnValue(throwError(() => error));
    jest.spyOn(window, 'close').mockImplementation(() => {});

    expect(() => component.ngOnInit()).not.toThrow();
  });
});
