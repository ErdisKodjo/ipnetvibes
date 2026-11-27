create table filiere (
    id bigint generated always as identity primary key,
    public_id uuid not null unique,
    created_date timestamp not null,
    created_by varchar(120),
    last_modified_date timestamp,
    last_modified_by varchar(120),
    nom varchar(120) not null,
    niveau varchar(80) not null
);

create table groupe (
    id bigint generated always as identity primary key,
    public_id uuid not null unique,
    created_date timestamp not null,
    created_by varchar(120),
    last_modified_date timestamp,
    last_modified_by varchar(120),
    nom varchar(120) not null,
    filiere_id uuid not null references filiere (public_id)
);

create table utilisateur (
    id bigint generated always as identity primary key,
    public_id uuid not null unique,
    created_date timestamp not null,
    created_by varchar(120),
    last_modified_date timestamp,
    last_modified_by varchar(120),
    email varchar(180) not null unique,
    password_hash varchar(100) not null,
    nom varchar(120) not null,
    prenom varchar(120) not null,
    role varchar(32) not null,
    statut varchar(32) not null,
    filiere_id uuid references filiere (public_id),
    groupe_id uuid references groupe (public_id),
    tentatives_echec integer not null default 0,
    verrouille_jusqua timestamp,
    cree_le timestamp not null,
    derniere_connexion timestamp
);

create table invitation (
    id bigint generated always as identity primary key,
    public_id uuid not null unique,
    created_date timestamp not null,
    created_by varchar(120),
    last_modified_date timestamp,
    last_modified_by varchar(120),
    email varchar(180) not null,
    role varchar(32) not null,
    token_hash varchar(64) not null unique,
    filiere_id uuid references filiere (public_id),
    groupe_id uuid references groupe (public_id),
    expire_le timestamp not null,
    utilisee_le timestamp,
    cree_le timestamp not null
);

create table jeton_refresh (
    id bigint generated always as identity primary key,
    public_id uuid not null unique,
    created_date timestamp not null,
    created_by varchar(120),
    last_modified_date timestamp,
    last_modified_by varchar(120),
    utilisateur_id uuid not null references utilisateur (public_id),
    token_hash varchar(64) not null unique,
    expire_le timestamp not null,
    revoque boolean not null default false
);

create table jeton_reinitialisation (
    id bigint generated always as identity primary key,
    public_id uuid not null unique,
    created_date timestamp not null,
    created_by varchar(120),
    last_modified_date timestamp,
    last_modified_by varchar(120),
    utilisateur_id uuid not null references utilisateur (public_id),
    token_hash varchar(64) not null unique,
    expire_le timestamp not null,
    utilise boolean not null default false
);
