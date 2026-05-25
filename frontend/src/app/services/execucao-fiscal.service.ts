import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import {
  ExecucaoFiscal,
  ExecucaoFiscalRequest,
  PagedResponse,
  SituacaoExecucao,
  TipoTributo,
} from '../models/execucao-fiscal';

export interface FiltroListagem {
  situacao?: SituacaoExecucao | null;
  documento?: string | null;
  tipoTributo?: TipoTributo | null;
  page?: number;
  size?: number;
}

@Injectable({ providedIn: 'root' })
export class ExecucaoFiscalService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiUrl}/api/execucoes-fiscais`;

  listar(filtro: FiltroListagem): Observable<PagedResponse<ExecucaoFiscal>> {
    let params = new HttpParams()
      .set('page', filtro.page ?? 0)
      .set('size', filtro.size ?? 10);
    if (filtro.situacao) {
      params = params.set('situacao', filtro.situacao);
    }
    if (filtro.documento) {
      params = params.set('documento', filtro.documento);
    }
    if (filtro.tipoTributo) {
      params = params.set('tipoTributo', filtro.tipoTributo);
    }
    return this.http.get<PagedResponse<ExecucaoFiscal>>(this.baseUrl, { params });
  }

  buscar(id: number): Observable<ExecucaoFiscal> {
    return this.http.get<ExecucaoFiscal>(`${this.baseUrl}/${id}`);
  }

  criar(req: ExecucaoFiscalRequest): Observable<ExecucaoFiscal> {
    return this.http.post<ExecucaoFiscal>(this.baseUrl, req);
  }

  editar(id: number, req: ExecucaoFiscalRequest): Observable<ExecucaoFiscal> {
    return this.http.put<ExecucaoFiscal>(`${this.baseUrl}/${id}`, req);
  }

  alterarSituacao(id: number, novaSituacao: SituacaoExecucao): Observable<ExecucaoFiscal> {
    return this.http.patch<ExecucaoFiscal>(`${this.baseUrl}/${id}/situacao`, { novaSituacao });
  }
}
