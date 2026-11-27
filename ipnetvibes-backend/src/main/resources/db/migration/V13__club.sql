create table club (
    id bigint generated always as identity primary key,
    public_id uuid not null unique,
    created_date timestamp not null,
    created_by varchar(120),
    last_modified_date timestamp,
    last_modified_by varchar(120),
    nom varchar(120) not null unique,
    prive boolean not null
);

create table membre_club (
    id bigint generated always as identity primary key,
    public_id uuid not null unique,
    created_date timestamp not null,
    created_by varchar(120),
    last_modified_date timestamp,
    last_modified_by varchar(120),
    club_id uuid not null references club (public_id),
    utilisateur_id uuid not null references utilisateur (public_id),
    unique (club_id, utilisateur_id)
);

alter table publication add column club_id uuid references club (public_id);
