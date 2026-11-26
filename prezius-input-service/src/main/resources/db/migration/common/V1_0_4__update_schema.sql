create table document
(
    id uuid not null primary key,
    document_type varchar(255) not null,
    business_partner_id varchar(255) not null,
    correlation_id varchar(255) not null
);
drop table input;
create table file
(
    id uuid not null primary key,
    document_id uuid not null,
    file_name varchar(255) not null,
    file_size bigint not null
);