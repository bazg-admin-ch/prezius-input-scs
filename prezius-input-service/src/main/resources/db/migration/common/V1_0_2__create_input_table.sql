create table input
(
    id uuid not null primary key,
    entity_type varchar not null,
    entity_id varchar not null,
    file_name varchar not null,
    file_size bigint not null,
    deep_link varchar
);
