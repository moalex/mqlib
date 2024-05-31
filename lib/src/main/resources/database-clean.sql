create schema if not exists mqlib;
SET search_path TO mqlib;


drop table if exists "mqlib_status";
drop sequence if exists "mqlib_status_id_seq";

create sequence if not exists "mqlib_status_id_seq"
	INCREMENT BY 1
	MINVALUE 1
	MAXVALUE 9223372036854775807
	START 1
	CACHE 1
	NO CYCLE;

create table if not exists  "mqlib_status" (
	"id" int8 DEFAULT nextval('mqlib_status_id_seq'::regclass) NOT NULL,
	"messageId" varchar NOT NULL,
	"from" varchar NOT NULL,
	"route" varchar NULL,
	"userId" varchar NULL,
	"status" varchar NOT NULL,
	"statusMessage" varchar NULL,
	"timestamp" timestamp NOT NULL
);
