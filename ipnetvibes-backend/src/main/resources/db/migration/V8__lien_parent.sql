create table lien_parent (
    id bigint generated always as identity primary key,
    public_id uuid not null unique,
    created_date timestamp not null,
    created_by varchar(120),
    last_modified_date timestamp,
    last_modified_by varchar(120),
    parent_id uuid not null references utilisateur (public_id),
    etudiant_id uuid not null references utilisateur (public_id),
    unique (parent_id, etudiant_id)
);
