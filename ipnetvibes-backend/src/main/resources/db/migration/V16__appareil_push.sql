create table appareil_push (
    id bigint generated always as identity primary key,
    public_id uuid not null unique,
    created_date timestamp not null,
    created_by varchar(120),
    last_modified_date timestamp,
    last_modified_by varchar(120),
    utilisateur_id uuid not null references utilisateur (public_id),
    jeton varchar(512) not null unique,
    plateforme varchar(20) not null,
    derniere_vue timestamp not null
);

create index idx_appareil_push_utilisateur on appareil_push (utilisateur_id);
