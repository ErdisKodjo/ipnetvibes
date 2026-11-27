create table etablissement (
    id bigint generated always as identity primary key,
    public_id uuid not null unique,
    created_date timestamp not null,
    created_by varchar(120),
    last_modified_date timestamp,
    last_modified_by varchar(120),
    nom varchar(160) not null,
    fuseau varchar(64) not null,
    annee varchar(20) not null
);
