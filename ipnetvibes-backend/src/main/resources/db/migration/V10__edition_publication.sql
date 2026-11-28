-- A5 — édition de ses publications : fenêtre de 15 minutes, horodatage visible.
alter table publication add column modifie_le timestamp;

create index idx_publication_cree_le on publication (cree_le desc);
