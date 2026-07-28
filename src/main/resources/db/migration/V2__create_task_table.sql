create table tasks (
    id bigserial primary key,
    user_id bigint null references users(id) on delete cascade,
    title varchar(255) not null,
    descriptipn text,
    status varchar(20) not null default 'PENDING',
    due_date date,
    created_at timestamp not null default current_timestamp,
    updated_at timestamp not null default current_timestamp
);

create index idx_tasks_user_id on tasks(user_id);
create index idx_tasks_status on tasks(status);
create index idx_tasks_title on tasks(title);

