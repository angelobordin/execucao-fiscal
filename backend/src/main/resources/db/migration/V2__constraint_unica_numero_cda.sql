-- garante unicidade do numero da CDA no banco (a checagem no codigo nao basta sob concorrencia)
alter table execucao_fiscal
    add constraint uq_execucao_fiscal_numero_cda unique (numero_cda);
