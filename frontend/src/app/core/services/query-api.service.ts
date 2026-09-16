import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { timeout } from 'rxjs/operators';

import { environment } from '../../../environments/environment';
import { ContractQueryRequest, ContractQueryResponse } from '../models/contract-query';

@Injectable({ providedIn: 'root' })
export class QueryApiService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = environment.apiBaseUrl;

  ask(request: ContractQueryRequest): Observable<ContractQueryResponse> {
    return this.http
      .post<ContractQueryResponse>(`${this.baseUrl}/queries`, request)
      .pipe(timeout(environment.queryTimeoutMs));
  }
}
