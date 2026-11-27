create table badge (
    id bigint generated always as identity primary key,
    public_id uuid not null unique,
    created_date timestamp not null,
    created_by varchar(120),
    last_modified_date timestamp,
    last_modified_by varchar(120),
    nom varchar(80) not null unique,
    description varchar(300) not null
);

create table badge_obtenu (
    id bigint generated always as identity primary key,
    public_id uuid not null unique,
    created_date timestamp not null,
    created_by varchar(120),
    last_modified_date timestamp,
    last_modified_by varchar(120),
    badge_id uuid not null references badge (public_id),
    utilisateur_id uuid not null references utilisateur (public_id),
    unique (badge_id, utilisateur_id)
);
