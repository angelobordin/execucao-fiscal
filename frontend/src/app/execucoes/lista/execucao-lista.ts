import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { ExecucaoFiscalService } from '../../services/execucao-fiscal.service';
import {
  ExecucaoFiscal,
  SITUACOES,
  SituacaoExecucao,
  TIPOS_TRIBUTO,
  TipoTributo,
  TRANSICOES,
} from '../../models/execucao-fiscal';

@Component({
  selector: 'app-execucao-lista',
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './execucao-lista.html',
  styleUrl: './execucao-lista.css',
})
export class ExecucaoLista implements OnInit {
  private readonly service = inject(ExecucaoFiscalService);

  readonly situacoes = SITUACOES;
  readonly tiposTributo = TIPOS_TRIBUTO;
  readonly transicoes = TRANSICOES;

  itens = signal<ExecucaoFiscal[]>([]);
  carregando = signal(false);
  erro = signal<string | null>(null);

  filtroSituacao: SituacaoExecucao | '' = '';
  filtroDocumento = '';
  filtroTipo: TipoTributo | '' = '';

  pagina = 0;
  tamanho = 10;
  totalPaginas = 0;
  totalElementos = 0;

  ngOnInit(): void {
    this.carregar();
  }

  carregar(): void {
    this.carregando.set(true);
    this.erro.set(null);
    this.service
      .listar({
        situacao: this.filtroSituacao || null,
        documento: this.filtroDocumento || null,
        tipoTributo: this.filtroTipo || null,
        page: this.pagina,
        size: this.tamanho,
      })
      .subscribe({
        next: (resp) => {
          this.itens.set(resp.content);
          this.totalPaginas = resp.page.totalPages;
          this.totalElementos = resp.page.totalElements;
          this.carregando.set(false);
        },
        error: () => {
          this.erro.set('Não foi possível carregar a lista. Verifique se a API está no ar.');
          this.carregando.set(false);
        },
      });
  }

  aplicarFiltros(): void {
    this.pagina = 0;
    this.carregar();
  }

  limparFiltros(): void {
    this.filtroSituacao = '';
    this.filtroDocumento = '';
    this.filtroTipo = '';
    this.pagina = 0;
    this.carregar();
  }

  paginaAnterior(): void {
    if (this.pagina > 0) {
      this.pagina--;
      this.carregar();
    }
  }

  proximaPagina(): void {
    if (this.pagina < this.totalPaginas - 1) {
      this.pagina++;
      this.carregar();
    }
  }

  mudarSituacao(item: ExecucaoFiscal, nova: string): void {
    if (!nova) {
      return;
    }
    this.erro.set(null);
    this.service.alterarSituacao(item.id, nova as SituacaoExecucao).subscribe({
      next: () => this.carregar(),
      error: (e) => this.erro.set(e?.error?.mensagem ?? 'Não foi possível alterar a situação.'),
    });
  }

  formatarDocumento(doc: string): string {
    if (doc?.length === 11) {
      return doc.replace(/(\d{3})(\d{3})(\d{3})(\d{2})/, '$1.$2.$3-$4');
    }
    if (doc?.length === 14) {
      return doc.replace(/(\d{2})(\d{3})(\d{3})(\d{4})(\d{2})/, '$1.$2.$3/$4-$5');
    }
    return doc;
  }
}
