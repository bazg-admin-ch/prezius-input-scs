import { ServiceUrlsService } from '../../../services/service-urls.service';
import { WindowNavigationService } from '../../../services/window-navigation.service';
import { ServiceUrlsResponseDto } from '../../../modules/openapi';
import { Component, computed, inject, Signal, signal, WritableSignal } from '@angular/core';
import { toObservable, toSignal } from '@angular/core/rxjs-interop';
import { DocumentType } from '../../../models/enums/DocumentType';
import { PreziusDocument } from '../../../models/PreziusDocument';
import { Observable } from 'rxjs';
import { InputService } from '../../../services/input.service';
import { QdButtonModule, QdPageConfig, QdPageModule, QdSectionModule } from '@quadrel-enterprise-ui/framework';
import { TranslatePipe } from '@ngx-translate/core';
import { QdAuthModule } from '@quadrel-enterprise-ui/auth';
import { FileUploaderComponent } from '../../files/file-uploader/file-uploader.component';

const REGISTRATION_DETAIL_PATHS: Readonly<Record<string, string>> = {
  MARK: 'mark-registrations',
  LICENCE: 'licence-registrations'
};

@Component({
  selector: 'app-registration-input-list',
  templateUrl: './registration-input-list.component.html',
  imports: [QdPageModule, QdSectionModule, QdAuthModule, QdButtonModule, FileUploaderComponent, TranslatePipe]
})
export class RegistrationInputListComponent {
  private readonly inputService: InputService = inject(InputService);

  private readonly serviceUrlsService: ServiceUrlsService = inject(ServiceUrlsService);
  private readonly windowNavigationService: WindowNavigationService = inject(WindowNavigationService);

  readonly pageConfig: QdPageConfig = {
    title: { i18n: 'i18n.prezius.input.registration-input-list.title' },
    pageType: 'custom'
  };

  private readonly documents: Signal<Map<DocumentType, PreziusDocument>> = toSignal(this.inputService.documents$, {
    initialValue: new Map<DocumentType, PreziusDocument>()
  });

  readonly registrationDocument: Observable<PreziusDocument> = toObservable(
    computed(() => this.documents().get(DocumentType.ADDITIONAL_REGISTRATION_DOCUMENTS))
  );

  private readonly uploadedFileCount: WritableSignal<number> = signal(0);

  readonly hasUploadedFiles: Signal<boolean> = computed(() => this.uploadedFileCount() > 0);

  onFileCountChange(fileCount: number): void {
    this.uploadedFileCount.set(fileCount);
  }

  navigateBack(): void {
    const detailPath: string | undefined = REGISTRATION_DETAIL_PATHS[this.inputService.registrationType];
    if (!detailPath) {
      return;
    }
    this.serviceUrlsService.getServiceUrls().subscribe((urls: ServiceUrlsResponseDto): void => {
      const baseUrl: string = urls.preziusRegisterServiceBaseUrl.replace(/\/+$/, '');
      this.windowNavigationService.navigateTo(`${baseUrl}/views/${detailPath}/${this.inputService.correlationId}`);
    });
  }
}
