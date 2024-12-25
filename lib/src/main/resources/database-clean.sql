create schema if not exists mqlib;
SET search_path TO mqlib;

drop table if exists "mqlib_status";
drop index if exists "mqlib_status_pkey";
drop sequence if exists "mqlib_status_sequence_id";


create sequence if not exists "mqlib_status_sequence_id"
	INCREMENT BY 1
	MINVALUE 1
	MAXVALUE 9223372036854775807
	START 1
	CACHE 1
	NO CYCLE;

create table if not exists "mqlib_status" (
	"id" int8 DEFAULT nextval('mqlib_status_sequence_id'::regclass) NOT NULL,
	"message_id" UUID NOT NULL,
    "action" varchar(32) DEFAULT 'BASE' not null,
    "module_name_author" varchar NOT NULL,
	"module_name" varchar NOT NULL,
    "module_position" int4 NOT NULL,
	"status" varchar NOT NULL,
    "status_message" varchar NULL,
	"timestamp" timestamp NOT NULL,
    CONSTRAINT mqlib_status_pkey PRIMARY KEY (id)
);

COMMENT ON TABLE "mqlib_status" IS 'Статусы сообщений';
COMMENT ON COLUMN mqlib_status.id IS 'Primary Uniq Key';
COMMENT ON COLUMN mqlib_status.message_id IS 'UUID сообщения';
COMMENT ON COLUMN mqlib_status.action IS 'BASE (по-умолчанию), STATISTICS или GET_CLIENT_SYSTEM';
COMMENT ON COLUMN mqlib_status.module_name_author IS 'Имя модуля, создавшего сообщение';
COMMENT ON COLUMN mqlib_status.module_name IS 'Имя модуля';
COMMENT ON COLUMN mqlib_status.module_position IS 'Номер модуля';
COMMENT ON COLUMN mqlib_status.status IS 'Статус сообщения: SENDED, RECEIVED & ERROR';
COMMENT ON COLUMN mqlib_status.status_message IS 'Сообщение об ошибке для ERROR';
COMMENT ON COLUMN mqlib_status.timestamp IS 'Время присвоения статуса';


drop table if exists "mqlib_status_statistics";
drop index if exists "mqlib_status_statistics_pkey";
drop sequence if exists "mqlib_status_statistics_sequence_id";

create sequence if not exists "mqlib_status_statistics_sequence_id"
	INCREMENT BY 1
	MINVALUE 1
	MAXVALUE 9223372036854775807
	START 1
	CACHE 1
	NO CYCLE;

create table if not exists "mqlib_status_statistics" (
	"id" int8 DEFAULT nextval('mqlib_status_statistics_sequence_id'::regclass) NOT NULL,
	"date" date NOT NULL,
	"module_name" varchar NOT NULL,
    "status" varchar NOT NULL,
	"count" int8 NOT NULL,
    CONSTRAINT mqlib_status_statistics_pkey PRIMARY KEY (id),
    CONSTRAINT mqlib_status_statistics_unique UNIQUE ("date", "module_name","status")
);

COMMENT ON TABLE "mqlib_status_statistics" IS 'Статистика сообщений';
COMMENT ON COLUMN mqlib_status_statistics.id IS 'Primary Uniq Key';
COMMENT ON COLUMN mqlib_status_statistics."date" IS 'День';
COMMENT ON COLUMN mqlib_status_statistics.module_name IS 'Имя модуля, создавшего сообщение';
COMMENT ON COLUMN mqlib_status_statistics.status IS 'Статус сообщения: SENDED, RECEIVED & ERROR';
COMMENT ON COLUMN mqlib_status_statistics."count" IS 'Счетчик сообщений';