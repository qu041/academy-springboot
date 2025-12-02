--script.sql

create table member (
    username VARCHAR2(50) PRIMARY key,
    password VARCHAR2(100) not null,
    role VARCHAR2(50) not null
);

select * from member;

commit;

create table refreshtoken (
    username varchar2(50) primary key,
    token varchar2(500) not null,
    constraint fk_refreshtoken_member foreign key (username)
        references member (username) on delete cascade
);

commit;

SELECT * from REFRESHTOKEN;

delete from REFRESHTOKEN;

commit;
