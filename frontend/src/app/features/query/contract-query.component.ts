import { CommonModule } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { TimeoutError } from 'rxjs';

import { ContractQueryResponse } from '../../core/models/contract-query';
import { extractApiErrorMessage } from '../../core/models/api-error';
import { QueryApiService } from '../../core/services/query-api.service';
import { SessionService } from '../../core/services/session.service';

@Component({
  selector: 'app-contract-query',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './contract-query.component.html',
  styleUrl: './contract-query.component.scss',
})
export class ContractQueryComponent {
  private readonly queryApi = inject(QueryApiService);
  readonly session = inject(SessionService);

  question = '';
  readonly asking = signal(false);
  readonly errorMessage = signal<string | null>(null);
  readonly response = signal<ContractQueryResponse | null>(null);

  readonly maxLength = 2000;

  ask(): void {
    const trimmed = this.question.trim();
    if (!trimmed) {
      this.errorMessage.set('Escribe una pregunta sobre el contrato.');
      return;
    }
    if (!this.session.hasDocument()) {
      this.errorMessage.set('Primero sube e indexa un PDF en el paso 1.');
      return;
    }

    this.asking.set(true);
    this.errorMessage.set(null);
    this.response.set(null);

    this.queryApi
      .ask({
        question: trimmed,
        documentId: this.session.documentId(),
      })
      .subscribe({
        next: (result) => {
          this.response.set(result);
          this.asking.set(false);
        },
        error: (err) => {
          this.asking.set(false);
          if (err instanceof TimeoutError || err?.name === 'TimeoutError') {
            this.errorMessage.set(
              'La consulta tardo demasiado. Ollama puede seguir procesando; aumenta el timeout o usa un modelo mas ligero.'
            );
            return;
          }
          this.errorMessage.set(
            extractApiErrorMessage(err, 'No se pudo completar la consulta. Revisa Ollama y el backend.')
          );
        },
      });
  }
}
