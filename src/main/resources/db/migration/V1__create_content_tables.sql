create table articles (
    id uuid primary key,
    header varchar(150) not null check (btrim(header) <> ''),
    text text not null check (btrim(text) <> ''),
    publication_date timestamp not null
);

create table article_authors (
    article_id uuid not null references articles (id),
    author_name varchar(150) not null check  (btrim(author_name) <> ''),
    primary key (article_id, author_name)
);


create table podcasts (
    id uuid primary key,
    header varchar(150) not null check (btrim(header) <> '')
);

create table episodes (
    id uuid primary key,
    number integer not null check (number > 0),
    header varchar(150) not null check (btrim(header) <> ''),
    url text not null check (btrim(url) <> ''),
    duration numeric(21) not null,
    podcast_id uuid not null references podcasts(id),
    unique (podcast_id, number)
);

create table videos (
    id uuid primary key,
    header varchar(150) not null check (btrim(header) <> ''),
    url text not null check (btrim(url) <> ''),
    duration numeric(21) not null
);