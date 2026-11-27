create table absence (
    id bigint generated always as identity primary key,
    public_id uuid not null unique,
    created_date timestamp not null,
    created_by varchar(120),
    last_modified_date timestamp,
    last_modified_by varchar(120),
    seance_id uuid not null references seance (public_id),
    etudiant_id uuid not null references utilisateur (public_id),
    jour date not null,
    present boolean not null,
    unique (seance_id, etudiant_id, jour)
);
