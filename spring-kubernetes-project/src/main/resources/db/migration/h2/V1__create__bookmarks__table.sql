create table bookmarks (
    id bigint not null primary key,
    created_at timestamp,
    title varchar(255) not null ,
    url varchar(255) not null

)