import { Component, OnInit, inject } from '@angular/core';
import { InputService } from '../services/input.service';
import { ActivatedRoute } from '@angular/router';
import { HttpErrorResponse, HttpResponse } from '@angular/common/http';
import { catchError, throwError } from 'rxjs';

@Component({
  selector: 'app-file-download',
  templateUrl: './file-download.component.html'
})
export class FileDownloadComponent implements OnInit {
  private readonly inputService = inject(InputService);
  private readonly route = inject(ActivatedRoute);

  ngOnInit(): void {
    this.inputService
      .downloadFile(this.route.snapshot.params['fileId'])
      .pipe(catchError(this.fileDownloadErrorHandler))
      .subscribe((httpResponse: HttpResponse<Blob>) => {
        const downloadAnchor = document.createElement('a');
        downloadAnchor.href = window.URL.createObjectURL(httpResponse.body);
        // Get filename in Content-Disposition header
        const contentDispositionHeader = httpResponse.headers.get('Content-Disposition');
        downloadAnchor.download = contentDispositionHeader
          .substring(contentDispositionHeader.indexOf('filename=') + 9)
          .replace(/"/gi, '');
        downloadAnchor.click();
        window.close();
      });
  }

  fileDownloadErrorHandler(error: HttpErrorResponse) {
    window.close();
    return throwError(() => error);
  }
}
