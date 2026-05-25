import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { ExecucaoFiscalService } from '../../services/execucao-fiscal.service';
import { dataNaoFuturaValidator, documentoValidator } from '../../validators/documento.validator';
import {
  ApiError,
  ExecucaoFiscalRequest,
  TIPOS_TRIBUTO,
  TipoTributo,
} from '../../models/execucao-fiscal';

const CNJ = /^(\d{7}-\d{2}\.\d{4}\.\d\.\d{2}\.\d{4})?$/;

@Component({
  selector: 'app-execucao-form',
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  templateUrl: './execucao-form.html',
  styleUrl: './execucao-form.css',
})
export class ExecucaoForm implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly service = inject(ExecucaoFiscalService);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);

  readonly tiposTributo = TIPOS_TRIBUTO;

  id: number | null = null;
  salvando = signal(false);
  erroGeral = signal<string | null>(null);

  form = this.fb.group({
    numeroCda: ['', [Validators.required, Validators.maxLength(50)]],
    numeroProcesso: ['', [Validators.pattern(CNJ), Validators.maxLength(30)]],
    contribuinte: ['', [Validators.required, Validators.maxLength(200)]],
    documento: ['', [Validators.required, documentoValidator()]],
    tipoTributo: ['IPTU' as TipoTributo, [Validators.required]],
    valorOriginal: [null as number | null, [Validators.required, Validators.min(0.01)]],
    dataInscricao: ['', [Validators.required, dataNaoFuturaValidator()]],
    observacoes: ['', [Validators.maxLength(1000)]],
  });

  ngOnInit(): void {
    const idParam = this.route.snapshot.paramMap.get('id');
    if (idParam) {
      this.id = Number(idParam);
      this.service.buscar(this.id).subscribe({
        next: (e) =>
          this.form.patchValue({
            numeroCda: e.numeroCda,
            numeroProcesso: e.numeroProcesso ?? '',
            contribuinte: e.contribuinte,
            documento: e.documento,
            tipoTributo: e.tipoTributo,
            valorOriginal: e.valorOriginal,
            dataInscricao: e.dataInscricao,
            observacoes: e.observacoes ?? '',
          }),
        error: () => this.erroGeral.set('Não foi possível carregar o registro.'),
      });
    }
  }

  get editando(): boolean {
    return this.id !== null;
  }

  salvar(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.salvando.set(true);
    this.erroGeral.set(null);

    const v = this.form.getRawValue();
    const req: ExecucaoFiscalRequest = {
      numeroCda: v.numeroCda!,
      numeroProcesso: v.numeroProcesso || null,
      contribuinte: v.contribuinte!,
      documento: v.documento!,
      tipoTributo: v.tipoTributo!,
      valorOriginal: Number(v.valorOriginal),
      dataInscricao: v.dataInscricao!,
      observacoes: v.observacoes || null,
    };

    const requisicao = this.editando
      ? this.service.editar(this.id!, req)
      : this.service.criar(req);

    requisicao.subscribe({
      next: () => this.router.navigate(['/']),
      error: (e) => this.tratarErro(e?.error as ApiError),
    });
  }

  private tratarErro(api: ApiError | undefined): void {
    this.salvando.set(false);
    if (api?.campos?.length) {
      for (const c of api.campos) {
        this.form.get(c.campo)?.setErrors({ api: c.mensagem });
      }
      this.erroGeral.set('Corrija os campos destacados.');
      return;
    }
    this.erroGeral.set(api?.mensagem ?? 'Erro ao salvar. Tente novamente.');
  }

  erroDoCampo(nome: string): string | null {
    const ctrl = this.form.get(nome);
    if (!ctrl || !(ctrl.touched || ctrl.dirty) || !ctrl.errors) {
      return null;
    }
    const e = ctrl.errors;
    if (e['api']) return e['api'];
    if (e['required']) return 'Campo obrigatório.';
    if (e['documento']) return 'Informe um CPF ou CNPJ válido.';
    if (e['min']) return 'O valor deve ser maior que zero.';
    if (e['dataFutura']) return 'A data de inscrição não pode ser futura.';
    if (e['pattern']) return 'Número de processo fora do padrão CNJ.';
    if (e['maxlength']) return 'Tamanho máximo excedido.';
    return 'Valor inválido.';
  }
}
