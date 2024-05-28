drop table if exists public."mqlib-status";
drop sequence if exists public."mqlib_id_seq";

create sequence if not exists public."mqlib_id_seq"
	INCREMENT BY 1
	MINVALUE 1
	MAXVALUE 9223372036854775807
	START 1
	CACHE 1
	NO CYCLE;

create table if not exists public."mqlib-status" (
	id int8 DEFAULT nextval('mqlib_id_seq'::regclass) NOT NULL,
	"messageId" varchar NOT NULL,
	"from" varchar NOT NULL,
	route varchar NULL,
	"userId" varchar NULL,
	status varchar NOT NULL,
	"statusMessage" varchar NULL,
	"timestamp" int8 NOT NULL
);
