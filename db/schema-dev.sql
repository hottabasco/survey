--
-- pgschema database dump
--

-- Dumped from database version PostgreSQL 19.0
-- Dumped by pgschema version 3.0.0


--
-- Name: app_metadata; Type: TABLE; Schema: -; Owner: -
--

CREATE TABLE IF NOT EXISTS app_metadata (
    id integer,
    last_db_modified timestamptz DEFAULT CURRENT_TIMESTAMP NOT NULL,
    last_db_backup timestamptz,
    CONSTRAINT app_metadata_pkey PRIMARY KEY (id),
    CONSTRAINT app_metadata_id_check CHECK (id = 1)
);

--
-- Name: organisation; Type: TABLE; Schema: -; Owner: -
--

CREATE TABLE IF NOT EXISTS organisation (
    organisation_id SERIAL,
    organisation_name varchar(30) NOT NULL,
    organisation_code varchar(4),
    address varchar(100),
    start_date date DEFAULT CURRENT_DATE NOT NULL,
    organisation_active boolean DEFAULT true,
    CONSTRAINT organisation_pkey PRIMARY KEY (organisation_id)
);

--
-- Name: contractor; Type: TABLE; Schema: -; Owner: -
--

CREATE TABLE IF NOT EXISTS contractor (
    contractor_id SERIAL,
    business_name varchar(20) NOT NULL,
    contact_name varchar(20),
    trade varchar(20),
    email_address varchar(100),
    phone varchar(20),
    address varchar(200),
    notes text,
    start_date date DEFAULT CURRENT_DATE NOT NULL,
    end_date date,
    sort_code character(8),
    account_number character(12),
    bank_account_name varchar(40),
    company_number varchar(10),
    mobile varchar(20),
    terms varchar(200),
    organisation_id integer NOT NULL,
    CONSTRAINT contractor_pkey PRIMARY KEY (contractor_id),
    CONSTRAINT contractor_business_name_key UNIQUE (business_name),
    CONSTRAINT contractor_organisation_id_fkey FOREIGN KEY (organisation_id) REFERENCES organisation (organisation_id)
);

--
-- Name: idx_contractor_organisation_id; Type: INDEX; Schema: -; Owner: -
--

CREATE INDEX IF NOT EXISTS idx_contractor_organisation_id ON contractor (organisation_id);

--
-- Name: quote; Type: TABLE; Schema: -; Owner: -
--

CREATE TABLE IF NOT EXISTS quote (
    quote_id SERIAL,
    contractor_id integer NOT NULL,
    contractor_name varchar(20) NOT NULL,
    quote_title varchar,
    quote_date date DEFAULT CURRENT_DATE NOT NULL,
    quote_option varchar,
    quote_body varchar,
    data_set_id integer,
    data_set_name varchar(20),
    tranche varchar(20),
    quote_active boolean DEFAULT true,
    quote_accepted boolean DEFAULT false,
    price numeric(10,2),
    organisation_id integer NOT NULL,
    CONSTRAINT quote_pkey PRIMARY KEY (quote_id),
    CONSTRAINT quote_contractor_id_fkey FOREIGN KEY (contractor_id) REFERENCES contractor (contractor_id),
    CONSTRAINT quote_contractor_name_fkey FOREIGN KEY (contractor_name) REFERENCES contractor (business_name),
    CONSTRAINT quote_organisation_id_fkey FOREIGN KEY (organisation_id) REFERENCES organisation (organisation_id)
);

--
-- Name: quote_photograph; Type: TABLE; Schema: -; Owner: -
--

CREATE TABLE IF NOT EXISTS quote_photograph (
    quote_photograph_id SERIAL,
    quote_id integer NOT NULL,
    organisation_id integer,
    original_filename varchar(255) NOT NULL,
    storage_filename varchar(100) NOT NULL,
    thumbnail_filename varchar(100) NOT NULL,
    content_type varchar(50) NOT NULL,
    file_size_bytes bigint NOT NULL,
    caption varchar(255),
    display_order integer DEFAULT 0 NOT NULL,
    uploaded_at timestamptz DEFAULT CURRENT_TIMESTAMP NOT NULL,
    CONSTRAINT quote_photograph_pkey PRIMARY KEY (quote_photograph_id),
    CONSTRAINT quote_photograph_storage_filename_key UNIQUE (storage_filename),
    CONSTRAINT quote_photograph_thumbnail_filename_key UNIQUE (thumbnail_filename),
    CONSTRAINT quote_photograph_organisation_id_fkey FOREIGN KEY (organisation_id) REFERENCES organisation (organisation_id),
    CONSTRAINT quote_photograph_quote_id_fkey FOREIGN KEY (quote_id) REFERENCES quote (quote_id) ON DELETE CASCADE
);

--
-- Name: idx_quote_photograph_quote_id; Type: INDEX; Schema: -; Owner: -
--

CREATE INDEX IF NOT EXISTS idx_quote_photograph_quote_id ON quote_photograph (quote_id);

--
-- Name: role; Type: TABLE; Schema: -; Owner: -
--

CREATE TABLE IF NOT EXISTS role (
    role_name varchar(30),
    description varchar(100),
    display_order integer DEFAULT 0 NOT NULL,
    active boolean DEFAULT true NOT NULL,
    can_edit boolean DEFAULT false NOT NULL,
    is_admin boolean DEFAULT false NOT NULL,
    CONSTRAINT role_pkey PRIMARY KEY (role_name),
    CONSTRAINT role_name_uppercase_check CHECK (role_name::text = upper(TRIM(BOTH FROM role_name)))
);

--
-- Name: role_quote_field_permission; Type: TABLE; Schema: -; Owner: -
--

CREATE TABLE IF NOT EXISTS role_quote_field_permission (
    role_name varchar(30),
    field_key varchar(40),
    table_visible boolean DEFAULT true NOT NULL,
    form_visible boolean DEFAULT true NOT NULL,
    CONSTRAINT role_quote_field_permission_pkey PRIMARY KEY (role_name, field_key),
    CONSTRAINT role_quote_field_permission_role_fkey FOREIGN KEY (role_name) REFERENCES role (role_name) ON DELETE CASCADE,
    CONSTRAINT role_quote_field_permission_not_admin_check CHECK (role_name::text <> 'ADMIN'::text)
);

--
-- Name: survey_data_set; Type: TABLE; Schema: -; Owner: -
--

CREATE TABLE IF NOT EXISTS survey_data_set (
    data_set_id SERIAL,
    data_set_name varchar(20),
    data_set_description text NOT NULL,
    start_date date DEFAULT CURRENT_DATE NOT NULL,
    end_date date,
    organisation_id integer NOT NULL,
    CONSTRAINT survey_data_set_pkey PRIMARY KEY (data_set_id),
    CONSTRAINT survey_data_set_organisation_id_fkey FOREIGN KEY (organisation_id) REFERENCES organisation (organisation_id)
);

--
-- Name: survey_report; Type: TABLE; Schema: -; Owner: -
--

CREATE TABLE IF NOT EXISTS survey_report (
    item_id SERIAL,
    data_set_id integer,
    survey_ref varchar(20) NOT NULL,
    "Type" varchar,
    "Element Type" varchar NOT NULL,
    "Location" varchar NOT NULL,
    "Description" varchar NOT NULL,
    "Maintenance Required" varchar NOT NULL,
    "Priority" boolean,
    "Tranche" varchar,
    "Notes" varchar,
    terms varchar,
    organisation_id integer NOT NULL,
    CONSTRAINT survey_report_pkey PRIMARY KEY (data_set_id, item_id),
    CONSTRAINT survey_report_organisation_id_fkey FOREIGN KEY (organisation_id) REFERENCES organisation (organisation_id),
    CONSTRAINT survey_report_survey_data_set_id_fkey FOREIGN KEY (data_set_id) REFERENCES survey_data_set (data_set_id)
);

--
-- Name: system_storage_log; Type: TABLE; Schema: -; Owner: -
--

CREATE TABLE IF NOT EXISTS system_storage_log (
    log_id SERIAL,
    recorded_at timestamptz DEFAULT CURRENT_TIMESTAMP NOT NULL,
    total_file_count integer NOT NULL,
    full_dir_bytes bigint NOT NULL,
    thumbs_dir_bytes bigint NOT NULL,
    total_photos_bytes bigint NOT NULL,
    partition_total_bytes bigint NOT NULL,
    partition_usable_bytes bigint NOT NULL,
    partition_used_bytes bigint NOT NULL,
    org_usage_json jsonb NOT NULL,
    top_files_json jsonb NOT NULL,
    tomee_logs_file_count integer DEFAULT 0 NOT NULL,
    tomee_logs_dir_bytes bigint DEFAULT 0 NOT NULL,
    top_log_files_json jsonb DEFAULT '[]' NOT NULL,
    CONSTRAINT system_storage_log_pkey PRIMARY KEY (log_id)
);

--
-- Name: idx_system_storage_log_recorded_at; Type: INDEX; Schema: -; Owner: -
--

CREATE INDEX IF NOT EXISTS idx_system_storage_log_recorded_at ON system_storage_log (recorded_at DESC);

--
-- Name: usr; Type: TABLE; Schema: -; Owner: -
--

CREATE TABLE IF NOT EXISTS usr (
    usr_id SERIAL,
    account_name varchar NOT NULL,
    first_name varchar NOT NULL,
    last_name varchar NOT NULL,
    role varchar NOT NULL,
    password varchar NOT NULL,
    start_date date DEFAULT CURRENT_DATE NOT NULL,
    end_date date,
    organisation_id integer NOT NULL,
    email_address varchar(255),
    status varchar DEFAULT 'ACTIVE' NOT NULL,
    table_column_widths text,
    CONSTRAINT usr_pkey PRIMARY KEY (usr_id),
    CONSTRAINT usr_account_name_organisation_id_key UNIQUE (account_name, organisation_id),
    CONSTRAINT usr_organisation_id_fkey FOREIGN KEY (organisation_id) REFERENCES organisation (organisation_id),
    CONSTRAINT usr_role_fkey FOREIGN KEY (role) REFERENCES role (role_name),
    CONSTRAINT usr_status_check CHECK (status::text IN ('REQUESTED'::character varying, 'ACTIVE'::character varying, 'DEACTIVATED'::character varying))
);

--
-- Name: usr_account_name_organisation_id_idx; Type: INDEX; Schema: -; Owner: -
--

CREATE INDEX IF NOT EXISTS usr_account_name_organisation_id_idx ON usr (account_name, organisation_id);

--
-- Name: password_reset_token; Type: TABLE; Schema: -; Owner: -
--

CREATE TABLE IF NOT EXISTS password_reset_token (
    token_id SERIAL,
    usr_id integer NOT NULL,
    token_hash varchar(64) NOT NULL,
    expires_at timestamptz NOT NULL,
    used_at timestamptz,
    created_at timestamptz DEFAULT CURRENT_TIMESTAMP NOT NULL,
    CONSTRAINT password_reset_token_pkey PRIMARY KEY (token_id),
    CONSTRAINT password_reset_token_hash_key UNIQUE (token_hash),
    CONSTRAINT password_reset_token_usr_id_fkey FOREIGN KEY (usr_id) REFERENCES usr (usr_id) ON DELETE CASCADE
);

--
-- Name: idx_password_reset_token_usr_id; Type: INDEX; Schema: -; Owner: -
--

CREATE INDEX IF NOT EXISTS idx_password_reset_token_usr_id ON password_reset_token (usr_id);

--
-- Name: update_last_db_modified(); Type: FUNCTION; Schema: -; Owner: -
--

CREATE OR REPLACE FUNCTION update_last_db_modified()
RETURNS trigger
LANGUAGE plpgsql
VOLATILE
AS $$
BEGIN
    UPDATE public.app_metadata
    SET last_db_modified = CURRENT_TIMESTAMP
    WHERE id = 1;
    RETURN NULL;
END;
$$;

--
-- Name: trg_contractor_mod; Type: TRIGGER; Schema: -; Owner: -
--

CREATE OR REPLACE TRIGGER trg_contractor_mod
    AFTER INSERT OR UPDATE ON contractor
    FOR EACH STATEMENT
    EXECUTE FUNCTION update_last_db_modified();

--
-- Name: trg_organisation_mod; Type: TRIGGER; Schema: -; Owner: -
--

CREATE OR REPLACE TRIGGER trg_organisation_mod
    AFTER INSERT OR UPDATE ON organisation
    FOR EACH STATEMENT
    EXECUTE FUNCTION update_last_db_modified();

--
-- Name: trg_password_reset_token_mod; Type: TRIGGER; Schema: -; Owner: -
--

CREATE OR REPLACE TRIGGER trg_password_reset_token_mod
    AFTER INSERT OR UPDATE ON password_reset_token
    FOR EACH STATEMENT
    EXECUTE FUNCTION update_last_db_modified();

--
-- Name: trg_quote_mod; Type: TRIGGER; Schema: -; Owner: -
--

CREATE OR REPLACE TRIGGER trg_quote_mod
    AFTER INSERT OR UPDATE ON quote
    FOR EACH STATEMENT
    EXECUTE FUNCTION update_last_db_modified();

--
-- Name: trg_quote_photograph_mod; Type: TRIGGER; Schema: -; Owner: -
--

CREATE OR REPLACE TRIGGER trg_quote_photograph_mod
    AFTER INSERT OR UPDATE ON quote_photograph
    FOR EACH STATEMENT
    EXECUTE FUNCTION update_last_db_modified();

--
-- Name: trg_role_mod; Type: TRIGGER; Schema: -; Owner: -
--

CREATE OR REPLACE TRIGGER trg_role_mod
    AFTER INSERT OR UPDATE ON role
    FOR EACH STATEMENT
    EXECUTE FUNCTION update_last_db_modified();

--
-- Name: trg_role_quote_field_permission_mod; Type: TRIGGER; Schema: -; Owner: -
--

CREATE OR REPLACE TRIGGER trg_role_quote_field_permission_mod
    AFTER INSERT OR UPDATE ON role_quote_field_permission
    FOR EACH STATEMENT
    EXECUTE FUNCTION update_last_db_modified();

--
-- Name: trg_survey_data_set_mod; Type: TRIGGER; Schema: -; Owner: -
--

CREATE OR REPLACE TRIGGER trg_survey_data_set_mod
    AFTER INSERT OR UPDATE ON survey_data_set
    FOR EACH STATEMENT
    EXECUTE FUNCTION update_last_db_modified();

--
-- Name: trg_survey_report_mod; Type: TRIGGER; Schema: -; Owner: -
--

CREATE OR REPLACE TRIGGER trg_survey_report_mod
    AFTER INSERT OR UPDATE ON survey_report
    FOR EACH STATEMENT
    EXECUTE FUNCTION update_last_db_modified();

--
-- Name: trg_usr_mod; Type: TRIGGER; Schema: -; Owner: -
--

CREATE OR REPLACE TRIGGER trg_usr_mod
    AFTER INSERT OR UPDATE ON usr
    FOR EACH STATEMENT
    EXECUTE FUNCTION update_last_db_modified();

