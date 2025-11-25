--script.sql

create table member (
    username VARCHAR2(50) PRIMARY key,
    password VARCHAR2(100) not null,
    role VARCHAR2(50) not null
);

select * from member;

commit;