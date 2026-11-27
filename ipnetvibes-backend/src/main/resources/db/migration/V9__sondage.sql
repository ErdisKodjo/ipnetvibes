create table sondage (
    id bigint generated always as identity primary key,
    public_id uuid not null unique,
    created_date timestamp not null,
    created_by varchar(120),
    last_modified_date timestamp,
    last_modified_by varchar(120),
    publication_id uuid not null unique references publication (public_id),
    question varchar(300) not null,
    cloture timestamp not null
);

create table option_sondage (
    id bigint generated always as identity primary key,
    public_id uuid not null unique,
    created_date timestamp not null,
    created_by varchar(120),
    last_modified_date timestamp,
    last_modified_by varchar(120),
    sondage_id uuid not null references sondage (public_id),
    libelle varchar(160) not null,
    ordre integer not null
);

create table vote (
    id bigint generated always as identity primary key,
    public_id uuid not null unique,
    created_date timestamp not null,
    created_by varchar(120),
    last_modified_date timestamp,
    last_modified_by varchar(120),
    sondage_id uuid not null references sondage (public_id),
    option_id uuid not null references option_sondage (public_id),
    auteur_id uuid not null references utilisateur (public_id),
    unique (sondage_id, auteur_id)
);
