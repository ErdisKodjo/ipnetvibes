create table publication (
    id bigint generated always as identity primary key,
    public_id uuid not null unique,
    created_date timestamp not null,
    created_by varchar(120),
    last_modified_date timestamp,
    last_modified_by varchar(120),
    auteur_id uuid not null references utilisateur (public_id),
    contenu varchar(4000) not null,
    visibilite varchar(20) not null,
    filiere_id uuid references filiere (public_id),
    groupe_id uuid references groupe (public_id),
    cree_le timestamp not null
);

create table commentaire (
    id bigint generated always as identity primary key,
    public_id uuid not null unique,
    created_date timestamp not null,
    created_by varchar(120),
    last_modified_date timestamp,
    last_modified_by varchar(120),
    publication_id uuid not null references publication (public_id),
    auteur_id uuid not null references utilisateur (public_id),
    parent_id uuid references commentaire (public_id),
    texte varchar(2000) not null,
    cree_le timestamp not null
);

create table reaction (
    id bigint generated always as identity primary key,
    public_id uuid not null unique,
    created_date timestamp not null,
    created_by varchar(120),
    last_modified_date timestamp,
    last_modified_by varchar(120),
    publication_id uuid not null references publication (public_id),
    auteur_id uuid not null references utilisateur (public_id),
    type_reaction varchar(20) not null,
    unique (publication_id, auteur_id)
);

create table media (
    id bigint generated always as identity primary key,
    public_id uuid not null unique,
    created_date timestamp not null,
    created_by varchar(120),
    last_modified_date timestamp,
    last_modified_by varchar(120),
    publication_id uuid not null references publication (public_id),
    nom_fichier varchar(255) not null,
    cle_stockage varchar(400) not null,
    type_mime varchar(80) not null
);

create table evenement (
    id bigint generated always as identity primary key,
    public_id uuid not null unique,
    created_date timestamp not null,
    created_by varchar(120),
    last_modified_date timestamp,
    last_modified_by varchar(120),
    organisateur_id uuid not null references utilisateur (public_id),
    titre varchar(160) not null,
    description varchar(4000) not null,
    lieu varchar(160) not null,
    debut timestamp not null,
    fin timestamp not null,
    capacite integer not null,
    statut varchar(20) not null,
    rappel_envoye boolean not null
);

create table inscription_evenement (
    evenement_id uuid not null references evenement (public_id),
    participant_id uuid not null references utilisateur (public_id),
    id bigint generated always as identity primary key,
    public_id uuid not null unique,
    created_date timestamp not null,
    created_by varchar(120),
    last_modified_date timestamp,
    last_modified_by varchar(120),
    unique (evenement_id, participant_id)
);

create table notification (
    id bigint generated always as identity primary key,
    public_id uuid not null unique,
    created_date timestamp not null,
    created_by varchar(120),
    last_modified_date timestamp,
    last_modified_by varchar(120),
    destinataire_id uuid not null references utilisateur (public_id),
    type_notification varchar(40) not null,
    titre varchar(160) not null,
    corps varchar(2000) not null,
    lue boolean not null,
    cree_le timestamp not null
);

create table preference_notification (
    id bigint generated always as identity primary key,
    public_id uuid not null unique,
    created_date timestamp not null,
    created_by varchar(120),
    last_modified_date timestamp,
    last_modified_by varchar(120),
    utilisateur_id uuid not null unique references utilisateur (public_id),
    email boolean not null,
    push boolean not null,
    digest boolean not null
);

create table digest_en_attente (
    id bigint generated always as identity primary key,
    public_id uuid not null unique,
    created_date timestamp not null,
    created_by varchar(120),
    last_modified_date timestamp,
    last_modified_by varchar(120),
    destinataire_id uuid not null references utilisateur (public_id),
    titre varchar(160) not null,
    corps varchar(2000) not null,
    cree_le timestamp not null
);

create table rappel_envoye (
    id bigint generated always as identity primary key,
    public_id uuid not null unique,
    created_date timestamp not null,
    created_by varchar(120),
    last_modified_date timestamp,
    last_modified_by varchar(120),
    cle varchar(120) not null unique
);
