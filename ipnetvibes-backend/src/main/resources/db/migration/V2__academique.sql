create table cours (
    id bigint generated always as identity primary key,
    public_id uuid not null unique,
    created_date timestamp not null,
    created_by varchar(120),
    last_modified_date timestamp,
    last_modified_by varchar(120),
    nom varchar(160) not null,
    code varchar(40) not null,
    filiere_id uuid not null references filiere (public_id),
    enseignant_id uuid not null references utilisateur (public_id),
    annee varchar(20) not null
);

create table inscription_cours (
    cours_id uuid not null references cours (public_id),
    etudiant_id uuid not null references utilisateur (public_id),
    id bigint generated always as identity primary key,
    public_id uuid not null unique,
    created_date timestamp not null,
    created_by varchar(120),
    last_modified_date timestamp,
    last_modified_by varchar(120),
    unique (cours_id, etudiant_id)
);

create table chapitre (
    id bigint generated always as identity primary key,
    public_id uuid not null unique,
    created_date timestamp not null,
    created_by varchar(120),
    last_modified_date timestamp,
    last_modified_by varchar(120),
    cours_id uuid not null references cours (public_id),
    titre varchar(160) not null,
    ordre integer not null
);

create table ressource (
    id bigint generated always as identity primary key,
    public_id uuid not null unique,
    created_date timestamp not null,
    created_by varchar(120),
    last_modified_date timestamp,
    last_modified_by varchar(120),
    chapitre_id uuid not null references chapitre (public_id),
    titre varchar(160) not null,
    nom_fichier varchar(255) not null,
    cle_stockage varchar(400) not null
);

create table devoir (
    id bigint generated always as identity primary key,
    public_id uuid not null unique,
    created_date timestamp not null,
    created_by varchar(120),
    last_modified_date timestamp,
    last_modified_by varchar(120),
    cours_id uuid not null references cours (public_id),
    titre varchar(160) not null,
    consigne varchar(4000) not null,
    date_limite timestamp not null,
    bareme numeric(5, 2) not null,
    autorise_retard boolean not null
);

create table rendu (
    id bigint generated always as identity primary key,
    public_id uuid not null unique,
    created_date timestamp not null,
    created_by varchar(120),
    last_modified_date timestamp,
    last_modified_by varchar(120),
    devoir_id uuid not null references devoir (public_id),
    etudiant_id uuid not null references utilisateur (public_id),
    nom_fichier varchar(255) not null,
    cle_stockage varchar(400) not null,
    date_rendu timestamp not null,
    statut varchar(20) not null,
    unique (devoir_id, etudiant_id)
);

create table note (
    id bigint generated always as identity primary key,
    public_id uuid not null unique,
    created_date timestamp not null,
    created_by varchar(120),
    last_modified_date timestamp,
    last_modified_by varchar(120),
    cours_id uuid not null references cours (public_id),
    etudiant_id uuid not null references utilisateur (public_id),
    devoir_id uuid references devoir (public_id),
    valeur numeric(5, 2) not null,
    bareme numeric(5, 2) not null,
    appreciation varchar(2000),
    publiee boolean not null,
    date_saisie timestamp not null
);

create table seance (
    id bigint generated always as identity primary key,
    public_id uuid not null unique,
    created_date timestamp not null,
    created_by varchar(120),
    last_modified_date timestamp,
    last_modified_by varchar(120),
    filiere_id uuid not null references filiere (public_id),
    cours_id uuid not null references cours (public_id),
    enseignant_id uuid not null references utilisateur (public_id),
    salle varchar(80) not null,
    jour varchar(12) not null,
    heure_debut time not null,
    heure_fin time not null
);

create table quiz (
    id bigint generated always as identity primary key,
    public_id uuid not null unique,
    created_date timestamp not null,
    created_by varchar(120),
    last_modified_date timestamp,
    last_modified_by varchar(120),
    cours_id uuid not null references cours (public_id),
    titre varchar(160) not null,
    tentatives_max integer not null,
    duree_min integer not null
);

create table question (
    id bigint generated always as identity primary key,
    public_id uuid not null unique,
    created_date timestamp not null,
    created_by varchar(120),
    last_modified_date timestamp,
    last_modified_by varchar(120),
    quiz_id uuid not null references quiz (public_id),
    type varchar(20) not null,
    enonce varchar(2000) not null,
    bareme numeric(5, 2) not null,
    contenu_json varchar(4000) not null,
    position integer not null
);

create table tentative (
    id bigint generated always as identity primary key,
    public_id uuid not null unique,
    created_date timestamp not null,
    created_by varchar(120),
    last_modified_date timestamp,
    last_modified_by varchar(120),
    quiz_id uuid not null references quiz (public_id),
    etudiant_id uuid not null references utilisateur (public_id),
    reponses_json varchar(4000) not null,
    score numeric(6, 2) not null,
    statut varchar(20) not null,
    date_soumission timestamp not null
);
