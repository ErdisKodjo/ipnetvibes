create table conversation (
    id bigint generated always as identity primary key,
    public_id uuid not null unique,
    created_date timestamp not null,
    created_by varchar(120),
    last_modified_date timestamp,
    last_modified_by varchar(120),
    type_conversation varchar(20) not null,
    titre varchar(160),
    cree_le timestamp not null,
    maj_le timestamp not null
);

create table participant (
    conversation_id uuid not null references conversation (public_id),
    utilisateur_id uuid not null references utilisateur (public_id),
    dernier_lu timestamp,
    id bigint generated always as identity primary key,
    public_id uuid not null unique,
    created_date timestamp not null,
    created_by varchar(120),
    last_modified_date timestamp,
    last_modified_by varchar(120),
    unique (conversation_id, utilisateur_id)
);

create table message (
    id bigint generated always as identity primary key,
    public_id uuid not null unique,
    created_date timestamp not null,
    created_by varchar(120),
    last_modified_date timestamp,
    last_modified_by varchar(120),
    conversation_id uuid not null references conversation (public_id),
    auteur_id uuid not null references utilisateur (public_id),
    texte varchar(4000),
    nom_fichier varchar(255),
    cle_stockage varchar(400),
    envoye_le timestamp not null,
    check (texte is not null or cle_stockage is not null)
);

create table saisie (
    conversation_id uuid not null references conversation (public_id),
    utilisateur_id uuid not null references utilisateur (public_id),
    jusqua timestamp not null,
    id bigint generated always as identity primary key,
    public_id uuid not null unique,
    created_date timestamp not null,
    created_by varchar(120),
    last_modified_date timestamp,
    last_modified_by varchar(120),
    unique (conversation_id, utilisateur_id)
);
