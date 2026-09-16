import { Component } from '@angular/core';

import { ContractQueryComponent } from './features/query/contract-query.component';
import { DocumentUploadComponent } from './features/upload/document-upload.component';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [DocumentUploadComponent, ContractQueryComponent],
  templateUrl: './app.component.html',
  styleUrl: './app.component.scss',
})
export class AppComponent {}
