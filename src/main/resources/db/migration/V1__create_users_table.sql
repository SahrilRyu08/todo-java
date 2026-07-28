create table users (
    id bigserial primary key,
    email varchar(255) not null unique,
    password_hash varchar(255) not null,
    full_name varchar(255) not null,
    created_at timestamp not null default CURRENT_TIMESTAMP,
    update_at timestamp not null default current_timestamp
);

create index idx_user_email on users(email);