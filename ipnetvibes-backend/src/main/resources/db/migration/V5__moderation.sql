create table signalement (
    id bigint generated always as identity primary key,
    public_id uuid not null unique,
    created_date timestamp not null,
    created_by varchar(120),
    last_modified_date timestamp,
    last_modified_by varchar(120),
    rapporteur_id uuid not null references utilisateur (public_id),
    cible_type varchar(20) not null,
    cible_id uuid not null,
    motif varchar(2000) not null,
    statut varchar(20) not null,
    cree_le timestamp not null
);

create table sanction (
    id bigint generated always as identity primary key,
    public_id uuid not null unique,
    created_date timestamp not null,
    created_by varchar(120),
    last_modified_date timestamp,
    last_modified_by varchar(120),
    signalement_id uuid not null references signalement (public_id),
    type_sanction varchar(32) not null,
    debut timestamp not null,
    fin timestamp,
    detail varchar(2000)
);

create table annonce (
    id bigint generated always as identity primary key,
    public_id uuid not null unique,
    created_date timestamp not null,
    created_by varchar(120),
    last_modified_date timestamp,
    last_modified_by varchar(120),
    auteur_id uuid not null references utilisateur (public_id),
    titre varchar(160) not null,
    message varchar(4000) not null,
    prioritaire boolean not null,
    role_cible varchar(32),
    filiere_id uuid references filiere (public_id),
    groupe_id uuid references groupe (public_id),
    cree_le timestamp not null
);

create table journal_audit (
    id bigint generated always as identity primary key,
    public_id uuid not null unique,
    created_date timestamp not null,
    created_by varchar(120),
    last_modified_date timestamp,
    last_modified_by varchar(120),
    acteur_id uuid,
    action varchar(60) not null,
    entite varchar(60) not null,
    reference varchar(80),
    ip varchar(64),
    date_action timestamp not null
);
