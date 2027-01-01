-- Read models of the common and user modules. Flyway owns every table and JPA uses ddl-auto validate.
-- Audit columns are the standard AuditedEntity columns.

CREATE TABLE IF NOT EXISTS views.username_view (
    id                 uuid         NOT NULL,
    username           varchar(64)  NOT NULL,
    owner_type         varchar(16)  NOT NULL,
    owner_id           uuid         NOT NULL,
    verification_state varchar(32)  NOT NULL,
    expires_at         timestamp with time zone,
    created_by         varchar(255) NOT NULL,
    created_at         timestamp with time zone NOT NULL,
    last_modified_by   varchar(255) NOT NULL,
    last_modified_at   timestamp with time zone NOT NULL,
    deleted_by         varchar(255),
    deleted_at         timestamp with time zone,
    version            bigint       NOT NULL,
    CONSTRAINT pk_username_view PRIMARY KEY (id)
);
CREATE INDEX IF NOT EXISTS idx_username_view_username ON views.username_view (username);
CREATE INDEX IF NOT EXISTS idx_username_view_owner ON views.username_view (owner_type, owner_id);

CREATE TABLE IF NOT EXISTS views.contact_view (
    id                 uuid         NOT NULL,
    contact_value      varchar(320) NOT NULL,
    contact_type       varchar(16)  NOT NULL,
    owner_type         varchar(16)  NOT NULL,
    owner_id           uuid         NOT NULL,
    verification_state varchar(32)  NOT NULL,
    expires_at         timestamp with time zone,
    created_by         varchar(255) NOT NULL,
    created_at         timestamp with time zone NOT NULL,
    last_modified_by   varchar(255) NOT NULL,
    last_modified_at   timestamp with time zone NOT NULL,
    deleted_by         varchar(255),
    deleted_at         timestamp with time zone,
    version            bigint       NOT NULL,
    CONSTRAINT pk_contact_view PRIMARY KEY (id)
);
CREATE INDEX IF NOT EXISTS idx_contact_view_value ON views.contact_view (contact_value);
CREATE INDEX IF NOT EXISTS idx_contact_view_owner ON views.contact_view (owner_type, owner_id);

CREATE TABLE IF NOT EXISTS views.address_view (
    id                   uuid          NOT NULL,
    address_key          varchar(128)  NOT NULL,
    owner_type           varchar(16)   NOT NULL,
    owner_id             uuid          NOT NULL,
    geographical_unit_id uuid          NOT NULL,
    line1                varchar(255),
    line2                varchar(255),
    postal_code          varchar(32),
    city                 varchar(128),
    verification_state   varchar(32)   NOT NULL,
    created_by           varchar(255)  NOT NULL,
    created_at           timestamp with time zone NOT NULL,
    last_modified_by     varchar(255)  NOT NULL,
    last_modified_at     timestamp with time zone NOT NULL,
    deleted_by           varchar(255),
    deleted_at           timestamp with time zone,
    version              bigint        NOT NULL,
    CONSTRAINT pk_address_view PRIMARY KEY (id)
);
CREATE INDEX IF NOT EXISTS idx_address_view_key ON views.address_view (address_key);
CREATE INDEX IF NOT EXISTS idx_address_view_owner ON views.address_view (owner_type, owner_id);

CREATE TABLE IF NOT EXISTS views.geographical_unit_view (
    id                 uuid         NOT NULL,
    parent_id          uuid,
    type               varchar(32)  NOT NULL,
    code               varchar(64)  NOT NULL,
    name               varchar(255) NOT NULL,
    country_code       varchar(8)   NOT NULL,
    verification_state varchar(32)  NOT NULL,
    created_by         varchar(255) NOT NULL,
    created_at         timestamp with time zone NOT NULL,
    last_modified_by   varchar(255) NOT NULL,
    last_modified_at   timestamp with time zone NOT NULL,
    deleted_by         varchar(255),
    deleted_at         timestamp with time zone,
    version            bigint       NOT NULL,
    CONSTRAINT pk_geographical_unit_view PRIMARY KEY (id),
    CONSTRAINT uk_geographical_unit_code UNIQUE (country_code, code)
);
CREATE INDEX IF NOT EXISTS idx_geographical_unit_parent ON views.geographical_unit_view (parent_id);

CREATE TABLE IF NOT EXISTS views.account_view (
    id                 uuid         NOT NULL,
    status             varchar(16)  NOT NULL,
    default_profile_id uuid,
    default_username   varchar(64),
    default_contact    varchar(320),
    default_address    varchar(128),
    created_by         varchar(255) NOT NULL,
    created_at         timestamp with time zone NOT NULL,
    last_modified_by   varchar(255) NOT NULL,
    last_modified_at   timestamp with time zone NOT NULL,
    deleted_by         varchar(255),
    deleted_at         timestamp with time zone,
    version            bigint       NOT NULL,
    CONSTRAINT pk_account_view PRIMARY KEY (id)
);

CREATE TABLE IF NOT EXISTS views.profile_view (
    id              uuid         NOT NULL,
    account_id      uuid         NOT NULL,
    display_name    varchar(255),
    bio             varchar(1024),
    status          varchar(16)  NOT NULL,
    default_profile boolean      NOT NULL DEFAULT false,
    created_by      varchar(255) NOT NULL,
    created_at      timestamp with time zone NOT NULL,
    last_modified_by varchar(255) NOT NULL,
    last_modified_at timestamp with time zone NOT NULL,
    deleted_by      varchar(255),
    deleted_at      timestamp with time zone,
    version         bigint       NOT NULL,
    CONSTRAINT pk_profile_view PRIMARY KEY (id)
);
CREATE INDEX IF NOT EXISTS idx_profile_view_account ON views.profile_view (account_id);

CREATE TABLE IF NOT EXISTS views.user_registration_view (
    id             uuid         NOT NULL,
    account_id     uuid         NOT NULL,
    status         varchar(16)  NOT NULL,
    failed_step    varchar(64),
    failure_reason varchar(1024),
    created_by     varchar(255) NOT NULL,
    created_at     timestamp with time zone NOT NULL,
    last_modified_by varchar(255) NOT NULL,
    last_modified_at timestamp with time zone NOT NULL,
    deleted_by     varchar(255),
    deleted_at     timestamp with time zone,
    version        bigint       NOT NULL,
    CONSTRAINT pk_user_registration_view PRIMARY KEY (id)
);
CREATE INDEX IF NOT EXISTS idx_user_registration_account ON views.user_registration_view (account_id);
