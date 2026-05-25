create table execucao_fiscal (
    id              bigserial primary key,
    numero_cda      varchar(50)   not null,
    numero_processo varchar(30),
    contribuinte    varchar(200)  not null,
    documento       varchar(14)   not null,
    tipo_tributo    varchar(20)   not null,
    valor_original  numeric(15,2) not null,
    data_inscricao  date          not null,
    situacao        varchar(20)   not null,
    observacoes     varchar(1000),
    criado_em       timestamp     not null,
    atualizado_em   timestamp     not null
);

create index idx_execucao_fiscal_situacao on execucao_fiscal (situacao);
create index idx_execucao_fiscal_documento on execucao_fiscal (documento);
