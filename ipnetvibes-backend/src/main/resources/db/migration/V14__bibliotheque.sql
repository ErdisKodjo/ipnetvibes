create table document_bibliotheque (
    id bigint generated always as identity primary key,
    public_id uuid not null unique,
    created_date timestamp not null,
    created_by varchar(120),
    last_modified_date timestamp,
    last_modified_by varchar(120),
    filiere_id uuid not null references filiere (public_id),
    auteur_id uuid not null references utilisateur (public_id),
    titre varchar(160) not null,
    nom_fichier varchar(255) not null,
    cle_stockage varchar(400) not null
);
