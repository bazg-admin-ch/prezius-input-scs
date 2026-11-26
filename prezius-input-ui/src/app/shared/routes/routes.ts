import { Routes } from '@angular/router';
import { QdApplicationRoleFilter, QdAuthorizationGuard } from '@quadrel-enterprise-ui/auth';
import { BackRedirectGuard } from '../../back-redirect-guard';
import { HallmarkingPositionInputListComponent } from '../../components/views/hallmarking-position-input-list/hallmarking-position-input-list.component';
import { PositionInputResolverService } from '../../resolver/position-input-resolver.service';
import { FileDownloadComponent } from '../../file-download/file-download.component';
import { ComplaintInputListComponent } from '../../components/views/complaint-input-list/complaint-input-list.component';
import { ComplaintInputResolverService } from '../../resolver/complaint-input-resolver.service';
import { InvoiceInputListComponent } from '../../components/views/invoice-input-list/invoice-input-list.component';
import { InvoiceInputResolverService } from '../../resolver/invoice-input-resolver.service';
import { NoAccessComponent } from '../../no-access/no-access.component';
import { AnalysisPositionInputListComponent } from '../../components/views/analysis-position-input-list/analysis-position-input-list.component';
import { AnalysisPositionInputResolverService } from '../../resolver/analysis-position-input-resolver.service';
import { AnalysisSeriesInputListComponent } from '../../components/views/analysis-series-input-list/analysis-series-input-list.component';
import { AnalysisSeriesInputResolverService } from '../../resolver/analysis-series-input-resolver.service';
import { ApplicationInputListComponent } from '../../components/views/application-input-list/application-input-list.component';
import { ApplicationInputResolverService } from '../../resolver/application-input-resolver.service';
import { RegistrationInputListComponent } from '../../components/views/registration-input-list/registration-input-list.component';
import { RegistrationInputResolverService } from '../../resolver/registration-input-resolver.service';
import { LayoutComponent } from '../../components/layout/layout.component';
import { AuditInputListComponent } from '../../components/views/audit-input-list/audit-input-list.component';
import { AuditInputResolverService } from '../../resolver/audit-input-resolver.service';

export const routes: Routes = [
  {
    path: '',
    redirectTo: 'views/position-inputs',
    pathMatch: 'full'
  },
  {
    path: 'back-redirect',
    canActivate: [BackRedirectGuard],
    component: BackRedirectGuard
  },
  {
    path: 'views',
    component: LayoutComponent,
    canActivate: [QdAuthorizationGuard],
    children: [
      {
        path: 'position-inputs',
        component: HallmarkingPositionInputListComponent,
        canLoad: [QdAuthorizationGuard],
        canActivate: [QdAuthorizationGuard],
        resolve: {
          preziusDocuments: PositionInputResolverService
        },
        data: {
          name: 'position-inputs',
          description: '',
          isInternal: false,
          pageLevel: 'detail',
          previousHref: 'back-redirect',
          isHome: true,
          roleFilter: [
            [
              QdApplicationRoleFilter.hasRole({ system: 'prezius', resource: 'certificate', operation: 'read' }),
              QdApplicationRoleFilter.hasRole({ system: 'prezius', resource: 'drawing', operation: 'read' }),
              QdApplicationRoleFilter.hasRole({ system: 'prezius', resource: 'document', operation: 'read' })
            ]
          ]
        }
      },
      {
        path: 'analysis-position-inputs',
        component: AnalysisPositionInputListComponent,
        canLoad: [QdAuthorizationGuard],
        canActivate: [QdAuthorizationGuard],
        resolve: {
          preziusDocuments: AnalysisPositionInputResolverService
        },
        data: {
          name: 'analysis-position-inputs',
          description: '',
          isInternal: false,
          pageLevel: 'detail',
          previousHref: 'back-redirect',
          roleFilter: [
            [
              QdApplicationRoleFilter.hasRole({ system: 'prezius', resource: 'report', operation: 'read' }),
              QdApplicationRoleFilter.hasRole({ system: 'prezius', resource: 'document', operation: 'read' })
            ]
          ]
        }
      },
      {
        path: 'complaint-inputs',
        component: ComplaintInputListComponent,
        canLoad: [QdAuthorizationGuard],
        canActivate: [QdAuthorizationGuard],
        resolve: {
          preziusDocuments: ComplaintInputResolverService
        },
        data: {
          name: 'complaint-inputs',
          description: '',
          isInternal: false,
          pageLevel: 'detail',
          previousHref: 'back-redirect',
          roleFilter: [QdApplicationRoleFilter.hasRole({ system: 'prezius', resource: 'complaint', operation: 'read' })]
        }
      },
      {
        path: 'analysis-series-inputs',
        component: AnalysisSeriesInputListComponent,
        canLoad: [QdAuthorizationGuard],
        canActivate: [QdAuthorizationGuard],
        resolve: {
          preziusDocuments: AnalysisSeriesInputResolverService
        },
        data: {
          name: 'analysis-series-inputs',
          description: '',
          isInternal: false,
          pageLevel: 'detail',
          previousHref: 'back-redirect',
          roleFilter: [QdApplicationRoleFilter.hasRole({ system: 'prezius', resource: 'report', operation: 'read' })]
        }
      },
      {
        path: 'invoice-inputs',
        component: InvoiceInputListComponent,
        canLoad: [QdAuthorizationGuard],
        canActivate: [QdAuthorizationGuard],
        resolve: {
          preziusDocuments: InvoiceInputResolverService
        },
        data: {
          name: 'invoice-inputs',
          description: '',
          isInternal: false,
          pageLevel: 'detail',
          previousHref: 'back-redirect',
          roleFilter: [QdApplicationRoleFilter.hasRole({ system: 'prezius', resource: 'invoice', operation: 'read' })]
        }
      },
      {
        path: 'application-inputs',
        component: ApplicationInputListComponent,
        canLoad: [QdAuthorizationGuard],
        canActivate: [QdAuthorizationGuard],
        resolve: {
          setup: ApplicationInputResolverService
        },
        data: {
          name: 'application-inputs',
          description: '',
          isInternal: false,
          pageLevel: 'detail',
          previousHref: 'back-redirect',
          roleFilter: [
            QdApplicationRoleFilter.hasRole({ system: 'prezius', resource: 'application-document', operation: 'read' })
          ]
        }
      },
      {
        path: 'registration-inputs',
        component: RegistrationInputListComponent,
        canLoad: [QdAuthorizationGuard],
        canActivate: [QdAuthorizationGuard],
        resolve: {
          preziusDocuments: RegistrationInputResolverService
        },
        data: {
          name: 'registration-inputs',
          description: '',
          isInternal: false,
          pageLevel: 'detail',
          previousHref: 'back-redirect',
          roleFilter: [
            QdApplicationRoleFilter.hasRole({ system: 'prezius', resource: 'registration-document', operation: 'read' })
          ]
        }
      },
      {
        path: 'audit-inputs',
        component: AuditInputListComponent,
        canLoad: [QdAuthorizationGuard],
        canActivate: [QdAuthorizationGuard],
        resolve: {
          preziusDocuments: AuditInputResolverService
        },
        data: {
          name: 'audit-inputs',
          description: '',
          isInternal: false,
          pageLevel: 'detail',
          previousHref: 'back-redirect',
          roleFilter: [
            QdApplicationRoleFilter.hasRole({ system: 'prezius', resource: 'audit-document', operation: 'read' })
          ]
        }
      }
    ]
  },
  {
    path: 'files/:fileId',
    canLoad: [QdAuthorizationGuard],
    canActivate: [QdAuthorizationGuard],
    component: FileDownloadComponent
  },
  {
    path: 'Forbidden',
    component: NoAccessComponent
  },
  {
    path: '**',
    redirectTo: 'views/position-inputs'
  }
];
