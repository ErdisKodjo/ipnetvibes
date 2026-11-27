create table question_forum (
    id bigint generated always as identity primary key,
    public_id uuid not null unique,
    created_date timestamp not null,
    created_by varchar(120),
    last_modified_date timestamp,
    last_modified_by varchar(120),
    cours_id uuid not null references cours (public_id),
    auteur_id uuid not null references utilisateur (public_id),
    titre varchar(160) not null,
    texte varchar(4000) not null,
    cree_le timestamp not null
);

create table reponse_forum (
    id bigint generated always as identity primary key,
    public_id uuid not null unique,
    created_date timestamp not null,
    created_by varchar(120),
    last_modified_date timestamp,
    last_modified_by varchar(120),
    question_id uuid not null references question_forum (public_id),
    auteur_id uuid not null references utilisateur (public_id),
    texte varchar(4000) not null,
    cree_le timestamp not null
);
