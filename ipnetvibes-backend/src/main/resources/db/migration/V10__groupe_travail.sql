create table groupe_travail (
    id bigint generated always as identity primary key,
    public_id uuid not null unique,
    created_date timestamp not null,
    created_by varchar(120),
    last_modified_date timestamp,
    last_modified_by varchar(120),
    cours_id uuid not null references cours (public_id),
    nom varchar(120) not null,
    unique (cours_id, nom)
);

create table membre_groupe_travail (
    id bigint generated always as identity primary key,
    public_id uuid not null unique,
    created_date timestamp not null,
    created_by varchar(120),
    last_modified_date timestamp,
    last_modified_by varchar(120),
    groupe_id uuid not null references groupe_travail (public_id),
    utilisateur_id uuid not null references utilisateur (public_id),
    unique (groupe_id, utilisateur_id)
);
