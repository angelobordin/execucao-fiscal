import { AbstractControl, ValidationErrors, ValidatorFn } from '@angular/forms';

function somenteDigitos(valor: string): string {
  return (valor ?? '').replace(/\D/g, '');
}

function cpfValido(cpf: string): boolean {
  if (cpf.length !== 11 || /^(\d)\1{10}$/.test(cpf)) {
    return false;
  }
  const digito = (ate: number, pesoInicial: number) => {
    let soma = 0;
    let peso = pesoInicial;
    for (let i = 0; i < ate; i++) {
      soma += Number(cpf[i]) * peso--;
    }
    const resto = soma % 11;
    return resto < 2 ? 0 : 11 - resto;
  };
  return digito(9, 10) === Number(cpf[9]) && digito(10, 11) === Number(cpf[10]);
}

function cnpjValido(cnpj: string): boolean {
  if (cnpj.length !== 14 || /^(\d)\1{13}$/.test(cnpj)) {
    return false;
  }
  const calc = (pesos: number[]) => {
    const soma = pesos.reduce((acc, peso, i) => acc + Number(cnpj[i]) * peso, 0);
    const resto = soma % 11;
    return resto < 2 ? 0 : 11 - resto;
  };
  const dv1 = calc([5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2]);
  const dv2 = calc([6, 5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2]);
  return dv1 === Number(cnpj[12]) && dv2 === Number(cnpj[13]);
}

export function documentoValidator(): ValidatorFn {
  return (control: AbstractControl): ValidationErrors | null => {
    const valor = somenteDigitos(control.value);
    if (!valor) {
      return null; // obrigatoriedade fica com o required
    }
    const ok = valor.length === 11 ? cpfValido(valor) : valor.length === 14 ? cnpjValido(valor) : false;
    return ok ? null : { documento: true };
  };
}

export function dataNaoFuturaValidator(): ValidatorFn {
  return (control: AbstractControl): ValidationErrors | null => {
    if (!control.value) {
      return null;
    }
    const informada = new Date(control.value);
    const hoje = new Date();
    hoje.setHours(23, 59, 59, 999);
    return informada > hoje ? { dataFutura: true } : null;
  };
}
