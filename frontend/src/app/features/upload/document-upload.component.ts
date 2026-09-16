import { CommonModule } from '@angular/common';
import { Component, inject, signal } from '@angular/core';

import { extractApiErrorMessage } from '../../core/models/api-error';
import { DocumentApiService } from '../../core/services/document-api.service';
import { SessionService } from '../../core/services/session.service';

@Component({
  selector: 'app-document-upload',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './document-upload.component.html',
  styleUrl: './document-upload.component.scss',
})
export class DocumentUploadComponent {
  private readonly documentApi = inject(DocumentApiService);
  readonly session = inject(SessionService);

  readonly selectedFile = signal<File | null>(null);
  readonly uploading = signal(false);
  readonly errorMessage = signal<string | null>(null);
  readonly dragOver = signal(false);

  private static readonly MAX_BYTES = 10 * 1024 * 1024;

  onFileInput(event: Event): void {
    const input = event.target as HTMLInputElement;
    const file = input.files?.[0] ?? null;
    this.setFile(file);
  }

  onDrop(event: DragEvent): void {
    event.preventDefault();
    this.dragOver.set(false);
    const file = event.dataTransfer?.files?.[0] ?? null;
    this.setFile(file);
  }

  onDragOver(event: DragEvent): void {
    event.preventDefault();
    this.dragOver.set(true);
  }

  onDragLeave(event: DragEvent): void {
    event.preventDefault();
    this.dragOver.set(false);
  }

  clearSelection(): void {
    this.selectedFile.set(null);
    this.errorMessage.set(null);
  }

  upload(): void {
    const file = this.selectedFile();
    if (!file) {
      this.errorMessage.set('Selecciona un archivo PDF.');
      return;
    }

    const validationError = this.validateFile(file);
    if (validationError) {
      this.errorMessage.set(validationError);
      return;
    }

    this.uploading.set(true);
    this.errorMessage.set(null);

    this.documentApi.upload(file).subscribe({
      next: (response) => {
        this.session.setFromUpload(response);
        this.uploading.set(false);
        this.selectedFile.set(null);
      },
      error: (err) => {
        this.uploading.set(false);
        this.errorMessage.set(
          extractApiErrorMessage(err, 'No se pudo subir el documento. Revisa el backend y Ollama.')
        );
      },
    });
  }

  private setFile(file: File | null): void {
    this.errorMessage.set(null);
    if (!file) {
      this.selectedFile.set(null);
      return;
    }
    const validationError = this.validateFile(file);
    if (validationError) {
      this.selectedFile.set(null);
      this.errorMessage.set(validationError);
      return;
    }
    this.selectedFile.set(file);
  }

  private validateFile(file: File): string | null {
    const isPdfMime = file.type === 'application/pdf';
    const isPdfName = file.name.toLowerCase().endsWith('.pdf');
    if (!isPdfMime && !isPdfName) {
      return 'Solo se aceptan archivos PDF.';
    }
    if (file.size === 0) {
      return 'El archivo esta vacio.';
    }
    if (file.size > DocumentUploadComponent.MAX_BYTES) {
      return 'El archivo excede el tamano maximo de 10MB.';
    }
    return null;
  }
}
