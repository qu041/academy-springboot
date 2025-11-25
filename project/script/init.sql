-- project > init.sql

-- 먼저 PDB로 전환
ALTER SESSION SET CONTAINER=XEPDB1;

-- 그 다음 스키마 설정
ALTER SESSION SET CURRENT_SCHEMA=springboot;


create TABLE tblProject (
    seq number PRIMARY key,
    data VARCHAR2(100) not null,
    num number not null
);

create sequence seqProject;

insert into tblProject values (seqProject.nextVal, '강아지', 100);
insert into tblProject values (seqProject.nextVal, '고양이', 200);
insert into tblProject values (seqProject.nextVal, '호랑이', 300);

commit;
