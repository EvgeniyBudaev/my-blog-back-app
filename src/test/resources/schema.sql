drop table if exists post_tag;
drop table if exists comments;
drop table if exists posts;
drop table if exists tags;

-- Таблица с постами
create table if not exists posts(
    id             bigserial primary key,
    title          varchar(256) not null,
    text           varchar      not null,
    likes_count    integer      not null DEFAULT 0,
    comments_count integer      not null DEFAULT 0
);

-- Таблица с тегами
create table if not exists tags(
    id    bigserial primary key,
    title  varchar UNIQUE NOT NULL
);

-- Таблица промежуточная с постами и тегами
create table if not exists post_tag(
    id       bigserial primary key,
    post_id  bigint not null,
    tag_id   bigint not null,
    foreign key (post_id) references posts (id) on delete cascade,
    foreign key (tag_id) references tags (id) on delete cascade,
    unique (post_id, tag_id)
);

-- Таблица с комментариями
create table if not exists comments(
    id bigserial primary key,
    post_id bigint NOT NULL,
    text varchar NOT NULL,
    FOREIGN KEY (post_id) REFERENCES posts(id) ON DELETE CASCADE
);