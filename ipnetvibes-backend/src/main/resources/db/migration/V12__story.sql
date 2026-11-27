create table story (
    id bigint generated always as identity primary key,
    public_id uuid not null unique,
    created_date timestamp not null,
    created_by varchar(120),
    last_modified_date timestamp,
    last_modified_by varchar(120),
    auteur_id uuid not null references utilisateur (public_id),
    texte varchar(500) not null,
    expire_le timestamp not null
);
