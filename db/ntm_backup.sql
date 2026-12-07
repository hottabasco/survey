--
-- PostgreSQL database dump
--


-- Dumped from database version 19.0 (Ubuntu 19.0-2.pgdg24.04+1)
-- Dumped by pg_dump version 19.0 (Ubuntu 19.0-2.pgdg24.04+1)

SET statement_timeout = 0;
SET lock_timeout = 0;
SET idle_in_transaction_session_timeout = 0;
SET client_encoding = 'UTF8';
SET standard_conforming_strings = on;
SELECT pg_catalog.set_config('search_path', '', false);
SET check_function_bodies = false;
SET xmloption = content;
SET client_min_messages = warning;
SET row_security = off;

ALTER TABLE IF EXISTS ONLY public.usr DROP CONSTRAINT IF EXISTS usr_organisation_id_fkey;
ALTER TABLE IF EXISTS ONLY public.survey_report DROP CONSTRAINT IF EXISTS survey_report_survey_data_set_id_fkey;
ALTER TABLE IF EXISTS ONLY public.survey_report DROP CONSTRAINT IF EXISTS survey_report_organisation_id_fkey;
ALTER TABLE IF EXISTS ONLY public.survey_data_set DROP CONSTRAINT IF EXISTS survey_data_set_organisation_id_fkey;
ALTER TABLE IF EXISTS ONLY public.quote DROP CONSTRAINT IF EXISTS quote_organisation_id_fkey;
ALTER TABLE IF EXISTS ONLY public.quote DROP CONSTRAINT IF EXISTS quote_contractor_name_fkey;
ALTER TABLE IF EXISTS ONLY public.quote DROP CONSTRAINT IF EXISTS quote_contractor_id_fkey;
ALTER TABLE IF EXISTS ONLY public.contractor DROP CONSTRAINT IF EXISTS contractor_organisation_id_fkey;
DROP INDEX IF EXISTS public.idx_contractor_organisation_id;
ALTER TABLE IF EXISTS ONLY public.usr DROP CONSTRAINT IF EXISTS usr_pkey;
ALTER TABLE IF EXISTS ONLY public.survey_report DROP CONSTRAINT IF EXISTS survey_report_pkey;
ALTER TABLE IF EXISTS ONLY public.survey_data_set DROP CONSTRAINT IF EXISTS survey_data_set_pkey;
ALTER TABLE IF EXISTS ONLY public.quote DROP CONSTRAINT IF EXISTS quote_pkey;
ALTER TABLE IF EXISTS ONLY public.organisation DROP CONSTRAINT IF EXISTS organisation_pkey;
ALTER TABLE IF EXISTS ONLY public.contractor DROP CONSTRAINT IF EXISTS contractor_pkey;
ALTER TABLE IF EXISTS ONLY public.contractor DROP CONSTRAINT IF EXISTS contractor_business_name_key;
ALTER TABLE IF EXISTS public.usr ALTER COLUMN usr_id DROP DEFAULT;
ALTER TABLE IF EXISTS public.survey_report ALTER COLUMN item_id DROP DEFAULT;
ALTER TABLE IF EXISTS public.survey_data_set ALTER COLUMN data_set_id DROP DEFAULT;
ALTER TABLE IF EXISTS public.quote ALTER COLUMN quote_id DROP DEFAULT;
ALTER TABLE IF EXISTS public.organisation ALTER COLUMN organisation_id DROP DEFAULT;
ALTER TABLE IF EXISTS public.contractor ALTER COLUMN contractor_id DROP DEFAULT;
DROP SEQUENCE IF EXISTS public.usr_usr_id_seq;
DROP TABLE IF EXISTS public.usr;
DROP SEQUENCE IF EXISTS public.survey_report_item_id_seq;
DROP TABLE IF EXISTS public.survey_report;
DROP SEQUENCE IF EXISTS public.survey_data_set_data_set_id_seq;
DROP TABLE IF EXISTS public.survey_data_set;
DROP SEQUENCE IF EXISTS public.quote_quote_id_seq;
DROP TABLE IF EXISTS public.quote;
DROP SEQUENCE IF EXISTS public.organisation_organisation_id_seq;
DROP TABLE IF EXISTS public.organisation;
DROP SEQUENCE IF EXISTS public.contractor_contractor_id_seq;
DROP TABLE IF EXISTS public.contractor;
-- *not* dropping schema, since initdb creates it
--
-- Name: public; Type: SCHEMA; Schema: -; Owner: -
--

-- *not* creating schema, since initdb creates it


SET default_tablespace = '';

SET default_table_access_method = heap;

--
-- Name: contractor; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.contractor (
    contractor_id integer NOT NULL,
    business_name character varying(20) NOT NULL,
    contact_name character varying(20),
    trade character varying(20),
    email_address character varying(100),
    phone character varying(20),
    address character varying(200),
    notes text,
    start_date date DEFAULT CURRENT_DATE NOT NULL,
    end_date date,
    sort_code character(8),
    account_number character(12),
    bank_account_name character varying(40),
    company_number character varying(10),
    mobile character varying(20),
    terms character varying(200),
    organisation_id integer NOT NULL
);


--
-- Name: contractor_contractor_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.contractor_contractor_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: contractor_contractor_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.contractor_contractor_id_seq OWNED BY public.contractor.contractor_id;


--
-- Name: organisation; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.organisation (
    organisation_id integer NOT NULL,
    organisation_name character varying(30) NOT NULL,
    organisation_code character varying(4),
    address character varying(100),
    start_date date DEFAULT CURRENT_DATE NOT NULL,
    organisation_active boolean DEFAULT true
);


--
-- Name: organisation_organisation_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.organisation_organisation_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: organisation_organisation_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.organisation_organisation_id_seq OWNED BY public.organisation.organisation_id;


--
-- Name: quote; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.quote (
    quote_id integer NOT NULL,
    contractor_id integer NOT NULL,
    contractor_name character varying(20) NOT NULL,
    quote_title character varying,
    quote_date date DEFAULT CURRENT_DATE NOT NULL,
    quote_option character varying,
    quote_body character varying,
    data_set_id integer,
    data_set_name character varying(20),
    tranche character varying(20),
    quote_active boolean DEFAULT true,
    quote_accepted boolean DEFAULT false,
    price numeric(10,2),
    organisation_id integer NOT NULL
);


--
-- Name: quote_quote_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.quote_quote_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: quote_quote_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.quote_quote_id_seq OWNED BY public.quote.quote_id;


--
-- Name: survey_data_set; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.survey_data_set (
    data_set_id integer NOT NULL,
    data_set_name character varying(20),
    data_set_description text NOT NULL,
    start_date date DEFAULT CURRENT_DATE NOT NULL,
    end_date date,
    organisation_id integer NOT NULL
);


--
-- Name: survey_data_set_data_set_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.survey_data_set_data_set_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: survey_data_set_data_set_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.survey_data_set_data_set_id_seq OWNED BY public.survey_data_set.data_set_id;


--
-- Name: survey_report; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.survey_report (
    item_id integer NOT NULL,
    data_set_id integer NOT NULL,
    survey_ref character varying(20) NOT NULL,
    "Type" character varying,
    "Element Type" character varying NOT NULL,
    "Location" character varying NOT NULL,
    "Description" character varying NOT NULL,
    "Maintenance Required" character varying NOT NULL,
    "Priority" boolean,
    "Tranche" character varying,
    "Notes" character varying,
    terms character varying,
    organisation_id integer NOT NULL
);


--
-- Name: survey_report_item_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.survey_report_item_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: survey_report_item_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.survey_report_item_id_seq OWNED BY public.survey_report.item_id;


--
-- Name: usr; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.usr (
    usr_id integer NOT NULL,
    account_name character varying,
    first_name character varying NOT NULL,
    last_name character varying NOT NULL,
    role character varying NOT NULL,
    password character varying NOT NULL,
    start_date date DEFAULT CURRENT_DATE NOT NULL,
    end_date date,
    organisation_id integer NOT NULL,
    CONSTRAINT usr_role_check CHECK (((role)::text = ANY (ARRAY[('ADMIN'::character varying)::text, ('EDITOR'::character varying)::text, ('VIEWER'::character varying)::text])))
);


--
-- Name: usr_usr_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.usr_usr_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: usr_usr_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.usr_usr_id_seq OWNED BY public.usr.usr_id;


--
-- Name: contractor contractor_id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.contractor ALTER COLUMN contractor_id SET DEFAULT nextval('public.contractor_contractor_id_seq'::regclass);


--
-- Name: organisation organisation_id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.organisation ALTER COLUMN organisation_id SET DEFAULT nextval('public.organisation_organisation_id_seq'::regclass);


--
-- Name: quote quote_id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.quote ALTER COLUMN quote_id SET DEFAULT nextval('public.quote_quote_id_seq'::regclass);


--
-- Name: survey_data_set data_set_id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.survey_data_set ALTER COLUMN data_set_id SET DEFAULT nextval('public.survey_data_set_data_set_id_seq'::regclass);


--
-- Name: survey_report item_id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.survey_report ALTER COLUMN item_id SET DEFAULT nextval('public.survey_report_item_id_seq'::regclass);


--
-- Name: usr usr_id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.usr ALTER COLUMN usr_id SET DEFAULT nextval('public.usr_usr_id_seq'::regclass);


--
-- Data for Name: contractor; Type: TABLE DATA; Schema: public; Owner: -
--

INSERT INTO public.contractor (contractor_id, business_name, contact_name, trade, email_address, phone, address, notes, start_date, end_date, sort_code, account_number, bank_account_name, company_number, mobile, terms, organisation_id) VALUES (1, 'Ranson Roofing', 'Daniel Ranson', 'Builder', 'info@ransonroofingandbuilding.co.uk', '01740 669153', 'Unit 7, Chilton Industrial Estate, Avenue 3, Chilton, County Durham. DL17 0PB', '', '2018-05-30', NULL, '23-69-72', '08110813    ', 'RANSON ROOFING AND BUILDING LTD', '11387505', '07511 533 654', 'deposit on acceptance, balance on completion.', 1);


--
-- Data for Name: organisation; Type: TABLE DATA; Schema: public; Owner: -
--

INSERT INTO public.organisation (organisation_id, organisation_name, organisation_code, address, start_date, organisation_active) VALUES (1, 'Darlington Quaker Meeting', 'DQM', 'Friends Meeting House,
6 Skinnergate,
Darlington. DL3 7NB', '2026-11-29', true);


--
-- Data for Name: quote; Type: TABLE DATA; Schema: public; Owner: -
--

INSERT INTO public.quote (quote_id, contractor_id, contractor_name, quote_title, quote_date, quote_option, quote_body, data_set_id, data_set_name, tranche, quote_active, quote_accepted, price, organisation_id) VALUES (1, 1, 'Ranson Roofing', 'ESTIMATES FOR WORKS, QUAKER MEETING ROOMS, SKINNERGATE, DARLINGTON', '2026-11-28', 'OPTION 1- MAIN HALL ROOF & GUTTER REPAIRS', '* Erect tube and fitting scaffolding to front & rear elevations of main hall to health & safety standards.
* Carefully lift all original clay ridge tiles, cleaning down and setting aside. Some replacements may be required. Top slates may need re-bedding.
* Re-bed original ridge tiles using architectural white cement mortar mix. 3:1 yellow sand/ white cement.
* Carefully replace broken/ damaged roof slates using reclaimed Welsh slates. Fixed using alloy nails and copper wire tingles. 40 slates provisionally allowed for. Highlighted in RED in attached drone images.
* Clean and wire brush existing original eave guttering to car park elevation. Inspecting for decay.
* Re-seal gutter joints in-situ using traditional Black Jack bitumen.
* Supply and apply primer and black gloss paints in 2 coats.
* Licensed rubbish disposal included.', 1, 'Default Data Set', NULL, true, false, 6125.01, 1);
INSERT INTO public.quote (quote_id, contractor_id, contractor_name, quote_title, quote_date, quote_option, quote_body, data_set_id, data_set_name, tranche, quote_active, quote_accepted, price, organisation_id) VALUES (3, 1, 'Ranson Roofing', 'ESTIMATES FOR WORKS, QUAKER MEETING ROOMS, SKINNERGATE, DARLINGTON', '2026-11-28', 'OPTION 3- TUNNEL ASBESTOS TESTING', 'Provide asbestos sample test to tunnel ', 1, 'Dafault Data Set', NULL, true, false, 120.00, 1);
INSERT INTO public.quote (quote_id, contractor_id, contractor_name, quote_title, quote_date, quote_option, quote_body, data_set_id, data_set_name, tranche, quote_active, quote_accepted, price, organisation_id) VALUES (2, 1, 'Ranson Roofing', 'ESTIMATES FOR WORKS, QUAKER MEETING ROOMS, SKINNERGATE, DARLINGTON', '2026-11-28', 'OPTION 2- SKINNERGATE ELEVATION ROOF & CHIMNEY WORKS', '* Erect tube and fitting tower and chimney access scaffolding to health and safety standards. Highlighted in RED. Pavement license included.
* Carefully remove existing failed mortar flaunching around chimney pots.
* Inspect pots and brick tops.
* Re-flaunch using architectural white cement mortar.
* Inspect all chimney flashings.
* Carefully replace broken/ damaged roof slates using reclaimed Welsh slates. Fixed using alloy nails and copper wire tingles. 40no slates provisionally allowed for.
* Clean all gutters.
* Cart away all rubbish', 1, 'Initial Survey', NULL, true, false, 3426.00, 1);


--
-- Data for Name: survey_data_set; Type: TABLE DATA; Schema: public; Owner: -
--

INSERT INTO public.survey_data_set (data_set_id, data_set_name, data_set_description, start_date, end_date, organisation_id) VALUES (1, 'Initial Survey', 'Imported baseline survey report data', '2026-12-03', NULL, 1);


--
-- Data for Name: survey_report; Type: TABLE DATA; Schema: public; Owner: -
--

INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (240, 1, '2.095', 'LM', 'Ceiling', 'Main Meeting House - Entrance Lobby', 'Plastered and painted.  ', 'Generally good.  Undertake cyclical decoration. ', false, 'No action', '', NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (241, 1, '2.096', 'LM', 'Walls', 'Main Meeting House - Entrance Lobby', 'Plastered and painted.', 'Undertake cyclical decoration.  ', NULL, 'No action', NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (242, 1, '2.097', 'LM', 'Floor', 'Main Meeting House - Entrance Lobby', 'Solid concrete floor with carpet floor covering.  ', 'Undertake clean.  ', NULL, NULL, 'not correct; timber ', NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (243, 1, '2.098', 'LM', 'Floor', 'Main Meeting House - Entrance Lobby', 'Solid concrete floor with carpet floor covering.  ', 'Consider replacement with new.  ', NULL, NULL, 'not correct; timber ', NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (244, 1, '2.099', 'LM', 'Door', 'Main Meeting House - Entrance Lobby', 'Timber panelled entranced door with full height locking mechanism and shoot bolts and new Era locking latch.', 'Breaking down of paint finish.  Redecorate.  ', NULL, NULL, NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (245, 1, '2.1', 'LM', 'Door', 'Main Meeting House - Entrance Lobby', 'Timber panelled entranced door with full height locking mechanism and shoot bolts and new Era locking latch.', 'Isolated areas of timber decay adjacent to the deadlock.  Undertake repairs. ', NULL, 'No action', NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (246, 1, '2.101', 'LM', 'Door', 'Main Meeting House - Entrance Lobby', 'Timber panelled entranced door with full height locking mechanism and shoot bolts and new Era locking latch.', 'Missing holder for letterbox.  Replace with new. ', NULL, 'No action', NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (247, 1, '2.102', 'LM', 'Barrier Matting', 'Main Meeting House - Entrance Lobby', 'Walk on barrier matting adjacent to entrance doors. ', 'Soiled and stained.  Replace with new.  ', NULL, 'No action', NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (248, 1, '2.103', 'LM', 'Entrance Screen', 'Main Meeting House - Entrance Lobby', 'Georgian wired timber entrance screen with associated staining; double door set and 2 No. single door sets with lever handle ironmongery; overhead door closers and locking mechanism.  ', 'Generally fair condition.  Allow for cyclical decoration work.  ', NULL, 'No action', NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (249, 1, '2.104', 'LM', 'Windows', 'Main Meeting House - Entrance Lobby', '2 No. single glazed sliding sash units.  ', 'The windows have been painted shut.  Ease; adjust; overhaul and leave fully operational.  ', NULL, 'No action', NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (250, 1, '2.105', 'LM', 'Ceiling', 'Institute Room', 'Plastered and papered with a paint finish applied.  ', 'Cracking noted through ceiling surface front to rear.  Cut out and carry out redecoration work.  ', NULL, 'No action', NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (251, 1, '2.106', 'LM', 'Ceiling', 'Institute Room', 'Plastered and papered with a paint finish applied.  ', 'Damp staining noted to central ceiling surface.  Thoroughly rub down and redecorate applying stain block as works proceed. ', NULL, NULL, NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (252, 1, '2.107', 'LM', 'Walls', 'Institute Room', 'Plastered and papered with a paint finish applied.  ', 'Undertake cyclical decoration.  ', NULL, 'No action', NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (253, 1, '2.108', 'LM', 'Windows', 'Institute Room', 'Timber single glazed sliding sash windows with timber framed single glazed secondary glazing ', 'The opening sashes have been painted shut.  Ease; adjust; overhaul and leave fully operational.  ', NULL, 'No action', 'look at ventilation units ', NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (254, 1, '2.109', 'LM', 'Windows', 'Institute Room', 'Timber single glazed sliding sash windows with timber framed single glazed secondary glazing ', 'Secondary glazing frames catch on frames when operated.  Ease; adjust; overhaul and leave fully operational.  ', NULL, 'No action', NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (255, 1, '2.11', 'LM', 'Floor', 'Institute Room', 'Solid concrete floor with laminate floor covering.  ', 'Acceptable condition.  General maintenance only.  ', NULL, 'No action', NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (256, 1, '2.111', 'LM', 'Entrance Door', 'Institute Room', 'Six panelled solid core timber entrance door with overhead door closer; digi lock and handle.  ', 'The door catches on the frame when operated.  Ease; adjust; overhaul and leave fully operational.  ', NULL, NULL, 'plane door', NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (257, 1, '2.112', 'LM', 'Entrance Door', 'Institute Room', 'Six panelled solid core timber entrance door with overhead door closer; digi lock and handle.  ', 'Excessive gap to base of door.  Replace with new in accordance with fire strategy requirements.  ', NULL, NULL, 'not a fire door', NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (258, 1, '2.113', 'LM', 'Heating', 'Institute Room', 'Wall mounted double panel radiators and gas fire.  ', 'Not tested at the time of inspection.  Ensure adequate test records and certification is in place.  ', NULL, 'No action', 'testing up to date', NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (259, 1, '2.114', 'LM', 'Ceiling', 'Library', 'Plastered and papered with a paint finish applied.  ', 'Cracking noted through ceiling surface front to rear.  Cut out and carry out redecoration work.  ', NULL, 'No action', NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (260, 1, '2.115', 'LM', 'Ceiling', 'Library', 'Plastered and papered with a paint finish applied.  ', 'Undertake cyclical decoration.  ', NULL, 'No action', NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (261, 1, '2.116', 'LM', 'Walls', 'Library', 'Plastered and papered with a paint finish applied.  ', 'Undertake cyclical decoration.  ', NULL, 'No action', NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (262, 1, '2.117', 'LM', 'Windows', 'Library', 'Timber single glazed sliding sash windows with timber framed single glazed secondary glazing ', 'The opening sashes have been painted shut.  Ease; adjust; overhaul and leave fully operational.  ', NULL, 'No action', NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (263, 1, '2.118', 'LM', 'Windows', 'Library', 'Timber single glazed sliding sash windows with timber framed single glazed secondary glazing ', 'Secondary glazing frames catch on frames when operated.  Ease; adjust; overhaul and leave fully operational.  ', NULL, 'No action', NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (264, 1, '2.119', 'LM', 'Floor', 'Library', 'Solid concrete floor with carpet floor covering.  ', 'Acceptable condition.  General maintenance only.  ', NULL, NULL, 'not correct; timber ', NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (265, 1, '2.12', 'LM', 'Door', 'Library, Entrance Door', 'Six panelled solid core timber entrance door with overhead door closer; digi lock and handle.  ', 'The door catches on the frame when operated.  Ease; adjust; overhaul and leave fully operational.  ', NULL, 'No action', NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (266, 1, '2.121', 'LM', 'Door', 'Library, Entrance Door', 'Six panelled solid core timber entrance door with overhead door closer; digi lock and handle.  ', 'Excessive gap to base of door.  Replace with new in accordance with fire strategy requirements.  ', NULL, NULL, 'not a fire door', NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (267, 1, '2.122', 'LM', 'Heating', 'Library', 'Wall mounted double panel radiators and gas fire.  ', 'Not tested at the time of inspection.  Ensure adequate test records and certification is in place.  ', NULL, 'No action', 'testing up to date', NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (268, 1, '2.123', 'LM', 'Ceiling', 'Toilet Accommodation adjacent to Entrance Lobby', 'Hygienic panelling fitted. ', 'Good condition; no work required. ', NULL, 'No action', NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (269, 1, '2.124', 'LM', 'Walls', 'Toilet Accommodation adjacent to Entrance Lobby', 'Hygienic panelling fitted. ', 'Good condition; no work required. ', NULL, 'No action', NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (270, 1, '2.125', 'LM', 'Floor', 'Toilet Accommodation adjacent to Entrance Lobby', 'Safety vinyl floor covering with coved upstand.', 'Soiled and stained.  Undertake deep clean.  ', NULL, 'No action', NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (271, 1, '2.126', 'LM', 'Floor', 'Toilet Accommodation adjacent to Entrance Lobby', 'Safety vinyl floor covering with coved upstand.', 'Strip out and replace with new.  ', NULL, 'No action', NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (272, 1, '2.127', 'LM', 'Heating', 'Toilet Accommodation adjacent to Entrance Lobby', 'Wall mounted radiator to the left hand cubicle with metal grille. ', 'Corrosion staining noted to grille.  Strip out and replace with new.  ', NULL, 'No action', NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (273, 1, '2.128', 'LM', 'Sanitary ware', 'Toilet Accommodation adjacent to Entrance Lobby', 'Close coupled WCs with associated grab rails; wall mounted wash hand basins with associated mixer tap and disabled WC.', 'Generally fair but missing indicator cover to the cold tap on the left hand side unit.  Replace with new.  ', NULL, NULL, '? - consider further ', NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (274, 1, '2.129', 'LM', 'Sanitary ware', 'Toilet Accommodation adjacent to Entrance Lobby', 'MX 3 Sensa Flow hot water boiler.', 'Fully operational.  ', NULL, 'No action', NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (275, 1, '2.13', 'LM', 'Entrance Door', 'Toilet Accommodation adjacent to Entrance Lobby', 'Hollow core timber entrance doors with closed fist operation indicator bolts and grab rails and disabled WC.', 'Fully operational but corrosion staining noted to grab rails.  Replace with new.  ', NULL, NULL, NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (276, 1, '2.131', 'LM', 'Accessibility', 'Toilet Accommodation adjacent to Entrance Lobby', 'Grab rails and associated handle units in the disabled WC.', 'Consider replacement with new with a more appropriately coloured and contrasting units.  ', NULL, NULL, 'research needed', NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (277, 1, '2.132', 'LM', 'Ceiling', 'Entrance Lobby', 'Plastered and painted ', 'Good condition.  Undertake cyclical decoration. ', NULL, 'No action', NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (278, 1, '2.133', 'LM', 'Walls', 'Entrance Lobby', 'Plastered and papered with a paint finish.  ', 'Damage noted to boxing.  Replace. ', NULL, 'No action', NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (279, 1, '2.134', 'LM', 'Walls', 'Entrance Lobby', 'Plastered and papered with a paint finish.  ', 'Breaking down of paint finish.  Undertake cyclical decoration. ', NULL, 'No action', NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (280, 1, '2.135', 'LM', 'Floor', 'Entrance Lobby', 'Solid concrete floor with carpet.  ', 'General wear and staining noted.  Undertake deep clean.  ', NULL, NULL, 'carpet clean', NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (281, 1, '2.136', 'LM', 'Floor', 'Entrance Lobby', 'Solid concrete floor with carpet.  ', 'Replace carpet with new.  ', NULL, 'No action', NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (282, 1, '2.137', 'LM', 'Entrance Door', 'Entrance Lobby', 'Aluminium framed automatic double glazed entrance door.  ', 'Fully operational.  General maintenance only.  ', NULL, 'No action', 'Servicing up to date ', NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (283, 1, '2.138', 'LM', 'Ceiling', 'Female WC', 'Hygienic panelling.  ', 'No work required.  ', NULL, 'No action', NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (284, 1, '2.139', 'LM', 'Walls', 'Female WC', 'Plastered and painted.', 'Generally good condition.  Undertake cyclical decoration work.  ', NULL, 'No action', NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (285, 1, '2.14', 'LM', 'Floor', 'Female WC', 'Solid concrete floor with vinyl floor covering.  ', 'Soiled and stained.  Undertake deep clean.  ', NULL, 'No action', NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (286, 1, '2.141', 'LM', 'Floor', 'Female WC', 'Solid concrete floor with vinyl floor covering.  ', 'Consider replacement with new.  ', NULL, 'No action', NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (287, 1, '2.142', 'LM', 'Vanity Unit', 'Female WC', 'Vanity unit with inset wash hand basins; hot and cold pillar taps; push operated with single tiled splashback.  ', 'Good condition.  Allow for general maintenance only. ', NULL, 'No action', NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (288, 1, '2.143', 'LM', 'Entrance Door', 'Female WC', 'Solid core timber entrance door with overhead door closer; push plate; pull handle and kickplate. ', 'Fully operational.  General maintenance only.  ', NULL, 'No action', NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (289, 1, '2.144', 'LM', 'Sanitary ware', 'Female WC', 'Close coupled WCs with associated laminate finished toilet cubicles.  ', 'Good condition.  Allow for general maintenance only. ', NULL, 'No action', NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (290, 1, '2.145', 'LM', 'Windows', 'Female WC', 'Single glazed aluminium framed units with opening casements and frosted glass.  ', 'Fair condition. ', NULL, 'No action', NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (291, 1, '2.146', 'LM', 'Windows', 'Female WC', 'Single glazed aluminium framed units with opening casements and frosted glass.  ', 'Consider replacement with new double glazed units.  ', NULL, 'No action', NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (292, 1, '2.147', 'LM', 'Ceiling', 'Meeting Room & Associated Lobby Area', 'Ceiling tiled finish with surface mounted LED light fittings.  ', 'Breaking down of paint finish.  Undertake cyclical decoration. ', NULL, 'No action', 'Not sure what this is ', NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (293, 1, '2.148', 'LM', 'Walls', 'Meeting Room & Associated Lobby Area', 'Plastered and painted.', 'Historic damp staining to the external wall to the left hand side.  Cut out defective plaster and reinstate with new. ', NULL, NULL, 'paint only required', NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (294, 1, '2.149', 'LM', 'Entrance Door', 'Meeting Room & Associated Lobby Area', 'Timber paint grade door with one pair hinges; lever handle ironmongery and deadlock.  ', 'The door catches on the frame when operated.  Ease; adjust; overhaul and leave fully operational.  ', NULL, 'No action', NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (295, 1, '2.15', 'LM', 'Windows', 'Meeting Room & Associated Lobby Area', 'Timber single glazed casement windows. ', 'Fair condition.  Fully operational. ', NULL, 'No action', NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (296, 1, '2.151', 'LM', 'Windows', 'Meeting Room & Associated Lobby Area', 'Timber single glazed casement windows. ', 'Consider replacement with new double glazed units.  ', NULL, 'No action', NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (297, 1, '2.152', 'LM', 'Ceiling', 'Entrance Lobby', 'Plastered and painted.  ', 'Good condition.  Undertake cyclical decoration. ', NULL, 'No action', NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (298, 1, '2.153', 'LM', 'Walls', 'Entrance Lobby', 'Plastered and painted.  ', 'Good condition.  Undertake cyclical decoration. ', NULL, 'No action', NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (299, 1, '2.154', 'LM', 'Floor', 'Entrance Lobby', 'Suspended timber floor with carpet finish.  ', 'Soiled and stained with breaking down in various areas.  Undertake deep clean. ', NULL, 'No action', NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (300, 1, '2.155', 'LM', 'Floor', 'Entrance Lobby', 'Suspended timber floor with carpet finish.  ', 'Consider replacement with new.  ', NULL, 'No action', NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (301, 1, '2.156', 'LM', 'Door', 'Entrance Lobby Main Entrance Area', 'Double doorset with perspex vision panels.  Six panel units with pull handles; floor mounted door closers and digi lock. ', 'The doors bind on each other when closed with evidence of previous repairs completed.  Ease; adjust; overhaul doors and leave fully operational. ', NULL, NULL, NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (302, 1, '2.157', 'LM', 'Ceiling', 'Left Hand Side Meeting Room', '600 x 1200 ceiling with exposed grid.  ', 'Soiled and stained through use.  Thoroughly clean.  ', NULL, 'No action', NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (303, 1, '2.158', 'LM', 'Ceiling', 'Left Hand Side Meeting Room', '601 x 1200 ceiling with exposed grid.  ', 'Strip out and replace with new.  ', NULL, 'No action', NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (304, 1, '2.159', 'LM', 'Ceiling', 'Left Hand Side Meeting Room', 'Plastered ceiling to the left hand side. ', 'Allow for cyclical decoration.', NULL, 'No action', NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (305, 1, '2.16', 'LM', 'Walls', 'Left Hand Side Meeting Room', 'Plastered and papered with a paint finish applied. ', 'Good condition.  Allow for cyclical decoration.  ', NULL, 'No action', NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (306, 1, '2.161', 'LM', 'Timber Panelling', 'Left Hand Side Meeting Room', 'Decorative timber panelling around the perimeter of the area.  ', 'Minor areas of breaking down of finish; splitting and cracking of joints etc.  Undertake repairs as required and redecorate.  ', NULL, 'No action', NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (307, 1, '2.162', 'LM', 'Floor', 'Left Hand Side Meeting Room', 'Suspended timber floor with floorboards with a stained finish.  ', 'Generally sound although some loose floorboards adjacent to the front of the area.  Resecure boards as required.  ', NULL, 'No action', NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (308, 1, '2.163', 'LM', 'Floor', 'Left Hand Side Meeting Room', 'Suspended timber floor with floorboards with a stained finish.  ', 'Restain all flooring. ', NULL, 'No action', NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (309, 1, '2.164', 'LM', 'Door', 'Left Hand Side Meeting Room Entrance', 'Double timber doorset with perspex glazed panels; pull handle; push plate; shute bolts and rubber seals.  ', 'The doors bind on each other when operated. Ease; adjust; overhaul and leave fully operational.', NULL, 'No action', NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (310, 1, '2.165', 'LM', 'Heating', 'Left Hand Side Meeting Room', '4 No. wall mounted double panel radiators with exposed pipework.  ', 'The radiators were not tested at the time of our inspection. ', NULL, 'No action', NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (311, 1, '2.166', 'LM', 'Windows', 'Left Hand Side Meeting Room', 'Single glazed timber sliding sash units with associated ventilation grilles.  ', 'The windows have been painted shut.  Ease; adjust; overhaul and leave fully operational.  ', NULL, 'No action', NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (312, 1, '2.167', 'LM', 'Windows', 'Left Hand Side Meeting Room', 'Single glazed timber sliding sash units with associated ventilation grilles.  ', 'Breaking down of paint finish.  Redecorate.  ', NULL, 'No action', NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (313, 1, '2.168', 'LM', 'Door', 'Door between LHS and RHS Meeting Rooms', 'Solid core timber paint grade door with one and half pair hinges and push pad escape ironmonery.  ', 'The door catches on the floor slightly when operated.  Ease; adjust; overhaul and leave fully operational.  ', NULL, 'No action', NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (314, 1, '2.169', 'LM', 'Ceiling', 'Right Hand Side Meeting Room', 'Tiled finish with 4 No. surface mounted tubular fluorescent fittings.  ', 'Soiled and stained through use.  Thoroughly clean.  ', NULL, 'No action', NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (315, 1, '2.17', 'LM', 'Ceiling', 'Right Hand Side Meeting Room', 'Tiled finish with 4 No. surface mounted tubular fluorescent fittings.  ', 'Strip out and replace with new.  ', NULL, NULL, 'consider professional spray paint', NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (316, 1, '2.171', 'LM', 'Ceiling', 'Right Hand Side Meeting Room', 'Plastered ceiling to the left hand side. ', 'Allow for cyclical decoration.', NULL, 'No action', NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (317, 1, '2.172', 'LM', 'Walls', 'Right Hand Side Meeting Room', 'Plastered and papered with a paint finish applied. ', 'Good condition.  Allow for cyclical decoration.  ', NULL, 'No action', NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (318, 1, '2.173', 'LM', 'Timber Panelling', 'Right Hand Side Meeting Room', 'Decorative timber panelling around the perimeter of the area.  ', 'Minor areas of breaking down of finish; splitting and cracking of joints etc.  Undertake repairs as required and redecorate.  ', NULL, NULL, 'budget for full paint ', NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (319, 1, '2.174', 'LM', 'Floor', 'Right Hand Side Meeting Room', 'Suspended timber floor with floorboards with a stained finish.  ', 'Generally sound although some loose floorboards adjacent to the front of the area.  Resecure boards as required.  ', NULL, NULL, '? - consider further ', NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (320, 1, '2.175', 'LM', 'Floor', 'Right Hand Side Meeting Room', 'Suspended timber floor with floorboards with a stained finish.  ', 'Restain all flooring. ', NULL, 'No action', NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (321, 1, '2.176', 'LM', 'Door', 'Right Hand Side Meeting Room Entrance', 'Double timber doorset with perspex glazed panels; pull handle; push plate; shute bolts and rubber seals.  ', 'The doors bind on each other when operated. Ease; adjust; overhaul and leave fully operational.', NULL, 'No action', NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (322, 1, '2.177', 'LM', 'Heating', 'Right Hand Side Meeting Room', '6 No. wall mounted double panel radiators with exposed pipework.  ', 'The radiators were not tested at the time of our inspection. ', NULL, 'No action', NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (323, 1, '2.178', 'LM', 'Heating', 'Right Hand Side Meeting Room', '6 No. wall mounted double panel radiators with exposed pipework.  ', 'Breaking down of paint finish noted throughout.  Redecorate.  ', NULL, NULL, '? - consider further ', NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (324, 1, '2.179', 'LM', 'Windows', 'Right Hand Side Meeting Room', 'Single glazed timber sliding sash units with associated ventilation grilles.  ', 'The windows have been painted shut.  Ease; adjust; overhaul and leave fully operational.  ', NULL, 'No action', NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (325, 1, '2.18', 'LM', 'Windows', 'Right Hand Side Meeting Room', 'Single glazed timber sliding sash units with associated ventilation grilles.  ', 'Breaking down of paint finish.  Redecorate.  ', NULL, 'No action', NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (326, 1, '2.181', 'LM', 'Door', 'Door between LHS and RHS Meeting Rooms', 'Solid core timber paint grade door with one and half pair hinges and push pad escape ironmongery  ', 'The door catches on the floor slightly when operated; with excessive tension to door closer.  Ease; adjust; overhaul and leave fully operational.  ', NULL, NULL, NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (327, 1, '2.182', 'LM', 'Ceiling', 'Store Room', 'Suspended ceiling tiles with exposed grid.  ', 'Missing tiles and staining present.  Strip out and replace with new.  ', NULL, 'No action', NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (328, 1, '2.183', 'LM', 'Ceiling', 'Store Room', 'Plastered and painted soffit above suspended ceiling.  ', 'Evidence of water penetration and flaking paintwork.  Undertake remedial work prior to replacement of ceiling. ', NULL, 'No action', NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (329, 1, '2.184', 'LM', 'Door', 'Store Room', 'Hollow core paint grade door with lever  handle ironmongery and deadlock and one pair hinges.  ', 'The door was fully operational.  Allow for general maintenance.', NULL, 'No action', NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (330, 1, '2.185', 'LM', 'Floor', 'Store Room', 'Suspended timber floor with exposed floorboards. ', 'Slightly unever in a number of areas.  Relevel floorboards. ', NULL, 'No action', NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (331, 1, '2.186', 'LM', 'Walls', 'Store Room', 'Plastered and painted.  ', 'A full inspection was not possible.  Allow for cyclical decoration.  ', NULL, 'No action', NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (332, 1, '2.187', 'LM', 'Walls', 'Store Room', 'Plastered and painted.  ', 'Missing plasterboard lining to internal face of partition wall.  Consider replacement with new.  ', NULL, 'No action', NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (333, 1, '2.188', 'LM', 'Ceiling', 'Kitchen', 'Hygienic ceiling tiles with exposed grid.  ', 'Good condition.  No further work required.  ', NULL, 'No action', NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (334, 1, '2.189', 'LM', 'Walls', 'Kitchen', 'Plastered and painted.  ', 'Generally good condition with breaking down and staining present.  Allow for cyclical decoration. ', NULL, 'No action', NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (335, 1, '2.19', 'LM', 'Floor', 'Kitchen', 'Suspended timber floor with vinyl flooring.  ', 'Soiled and stained undertake cleaning.  ', NULL, 'No action', NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (336, 1, '2.191', 'LM', 'Kitchen Units', 'Kitchen', 'Laminate based worktops and floor mounted door and drawer units.  ', 'Generally good condition and appears to have been relatively recently replaced.  ', NULL, 'No action', NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (337, 1, '2.192', 'LM', 'Kitchen Units', 'Kitchen', 'Laminate based worktops and floor mounted door and drawer units.  ', 'Allow for general cleaning of the shelving units to remove all areas of staining as required. ', NULL, 'No action', NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (338, 1, '2.193', 'LM', 'Entrance Door', 'Kitchen', 'Solid core paint grade entrance door with lever handle ironmongery and deadlock; one and half pair hinges. ', 'Fully operational.  ', NULL, 'No action', NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (339, 1, '2.195', 'LM', 'Roof', 'Roof void', 'Timber roof construction; with bitumen based felt liner', 'Timber decay to ventilated door to flat roof area. Replace with new', NULL, NULL, 'Possibly paint. No sign of decay! ', NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (340, 1, '2.196', 'LM', 'Ceiling', 'Ceiling Void Area above right meeting room', 'Plastered soffit and wall surfaces; with insulation above suspended ceiling', 'Cracking through ceiling surface.  Not priced due uneconomic repairing situation', NULL, 'No action', NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (341, 1, '2.197', 'AM', 'Ceiling', 'Artist''s Studio', 'Plastered and painted with coving', 'Cut out excessive damp staining adjacent to the front coving.  ', NULL, NULL, NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (342, 1, '2.198', 'AM', 'Sanitary ware', 'Artist''s Studio', 'Close coupled WC''s; urinals; with cubicles and wash hand basins', 'Overhaul sanitary ware to leave fully operational', NULL, NULL, NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (343, 1, '2.199', 'AM', 'Windows', 'Artist''s Studio', 'Timber framed casements with paint finish', 'Rear windows have been painted shut. Ease and adjust and leave fully operational', NULL, NULL, NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (344, 1, '2.2', 'AM', 'Windows', 'Artist''s Studio', 'Timber framed sliding sash units with paint finish', 'Sliding sash windows to rear area have been painted shut with missing sash cords.  ', NULL, NULL, NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (345, 1, '2.201', 'AM', 'Floor', 'Artist''s Studio', 'Suspended floor with carpet', 'Excessivelyt soiled and stained.  Strip out and replace with new', NULL, NULL, NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (346, 1, '2.202', 'AM', 'Doors', 'Artist''s Studio', 'Solid core doors with paint finish', 'Doors need to be eased and adjusted.  ', NULL, NULL, NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (347, 1, '2.204', 'AM', 'Ceiling', 'Rear Studio', 'Plastered and painted. ', 'Fair condition; allow for cyclical decoration. ', NULL, NULL, NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (348, 1, '2.205', 'AM', 'Walls', 'Rear Studio', 'Fair faced brickwork with a paint finish.  ', 'Damp staining at high level adjacent to the flashing detail.  Undertake remedial work to the flashing detail and repoint and clean brickwork.', NULL, NULL, NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (349, 1, '2.206', 'AM', 'Walls', 'Rear Studio', 'Plasterboard applied to internal face of external walls.  ', 'Scuffed and stained.  Allow for cyclical decoration.  ', NULL, NULL, NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (350, 1, '2.207', 'AM', 'Walls', 'Rear Studio', 'Plasterboard applied to internal face of external walls.  ', 'Evidence of rising dampness to right hand side of rear WC.  Consider new chemically injected damp proof course.', NULL, NULL, NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (351, 1, '2.208', 'AM', 'Glazing', 'Rear Studio', 'Single glazed timber sliding sash windows. ', '1 No. broken pane of glass.  Reglaze.  ', NULL, NULL, NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (352, 1, '2.209', 'AM', 'Glazing', 'Rear Studio', 'Single glazed timber sliding sash windows. ', 'The windows have been painted shut.  Ease; adjust; overhaul and leave fully operational.  ', NULL, NULL, NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (353, 1, '2.21', NULL, 'Sanitary ware', 'Rear Studio - WC', 'Close coupled WC with associated seat and lid.  ', 'Acceptable condition but requires cleaning.  ', NULL, NULL, NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (354, 1, '2.211', 'AM', 'Sink and drainer', 'Rear Studio - WC', 'Stainless steel sink and drainers with Red Ring WS7 over sink hot water boiler.  ', 'Soiled and stained.  Undertake deep clean.  ', NULL, NULL, NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (355, 1, '2.212', 'AM', 'Internal Doors', 'Rear Studio - WC', 'Hollow core timber doors with one pair hinges and lever handle ironmongery.  ', 'Loose sections of panelling to doors and doors generally catch on frames when operated.  Ease; adjust; overhaul and leave fully operational.  ', NULL, NULL, NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (356, 1, '2.213', 'AM', 'Floor', 'Rear Studio - WC', 'Solid concrete floor with vinyl floor covering.  ', 'Undertake deep clean.  ', NULL, NULL, NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (357, 1, '2.214', 'AM', 'Heating', 'Rear Studio - WC', '1 No. wall mounted electric radiator.  ', 'The radiator was not tested at the time of inspection. ', NULL, NULL, NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (358, 1, '2.215', 'AM', 'Lighting', 'Rear Studio - WC', '1 No. surface mounted LED fluorescent fitting. ', 'Fully operational.  ', NULL, NULL, NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (359, 1, '2.216', 'AM', 'Ceiling', 'External WC', 'Plastered and painted.', 'Damp staining noted to ceiling surface above entrance door.  Hack off defective ceiling plaster and resinstate with new.  Leave ready to receive redecoration.  ', NULL, NULL, NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (360, 1, '2.217', 'AM', 'Walls', 'External WC', 'Plastered and painted.', 'Excessive damp staining adjacent to the WC.  Corresponding dampness noted externally adjacent to the outside tap.  Hack off wall plaster and reinstate with new.  ', NULL, NULL, NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (361, 1, '4.001', 'LM', 'Paving Flags', 'Stone Flagged Paving Area', 'Stone flagged paving area.  ', 'Generally uneven with moss and vegetation growth noted throughout.  Apply weedkiller and repoint all joints.  ', NULL, 'No action', NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (362, 1, '4.002', 'LM', 'Paving Flags', 'Stone Flagged Paving Area', 'Stone flagged paving area.  ', 'Various missing paving flags.  Reinstate with new ', NULL, 'No action', NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (363, 1, '4.003', 'LM', 'Paving Flags', 'Stone Flagged Paving Area', 'Stone flagged paving area.  ', 'Isolated cracked and defective paving flags.  Replace with new. ', NULL, 'No action', NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (364, 1, '4.004', 'LM', 'Paving Flags', 'Stone Flagged Paving Area', 'Stone flagged paving area.  ', 'Paving flags particularly to the right hand side of the rear elevation are particularly uneven.  Consider uplifting and relaying to the entire area.  ', NULL, NULL, 'Re-position', NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (365, 1, '6.001', 'LM', 'Roof', 'Main Hall Roof slopes and rainwater goods', 'Pitched slated roof slopes above main meeting hall; with associated ridge tiles and stone water tabling.', 'Replace isolated cracked; cornered and defective slates', NULL, NULL, NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (366, 1, '6.002', 'LM', 'Roof', 'Main Hall Roof slopes and rainwater goods', 'Pitched slated roof slopes above main meeting hall; with associated ridge tiles and stone water tabling.', 'Open joints to ridge tiles.  Rake out and replace ', NULL, 'No action', NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (367, 1, '6.003', 'LM', 'Roof', 'Main Hall Roof slopes and rainwater goods', 'Pitched slated roof slopes above main meeting hall; with associated ridge tiles and stone water tabling.', 'Open joints to stone copings; with temporary repairs completed. Replace defective copings stones with new.', NULL, NULL, '? - consider further ', NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (368, 1, '6.004', 'LM', 'Roof', 'Main Hall Roof slopes and rainwater goods', 'Half round cast iron guttering and associated downpipes.', 'Corrosion to internal face of guttering. Redecorate and line internal face.', NULL, NULL, NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (369, 1, '6.005', 'LM', 'Roof', 'Roof slopes to Skinnergate elevation', 'Pitched slated roof slopes with associated parapet guttering and clay ridge tiles', 'Debris in guttering. Clear', NULL, NULL, NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (370, 1, '6.006', 'LM', 'Roof', 'Roof slopes to Skinnergate elevation', 'Pitched slated roof slopes with associated parapet guttering and clay ridge tiles', 'Replace isolated cracked; cornered and defective slates', NULL, NULL, NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (371, 1, '6.007', 'LM', 'Roof', 'Roof slopes to Skinnergate elevation', 'Pitched slated roof slopes with associated parapet guttering and clay ridge tiles', 'Open joints to ridge tiles. Rake out and repoint', NULL, NULL, NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (372, 1, '6.008', 'LM', 'Roof', 'Roof slopes to Skinnergate elevation, Chimney Stacks', 'Brick built chimney stacks with associated clay pots.', 'Loose lead flashings.  Repair', NULL, NULL, NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (373, 1, '6.009', 'LM', 'Roof', 'Roof slopes to Skinnergate elevation, Chimney Stacks', 'Brick built chimney stacks with associated clay pots.', 'Loose cement pointing to haunching to top of stacks.  Cut out and reinstate with new.', NULL, NULL, NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (374, 1, '6.01', 'LM', 'Roof', 'Roof slopes to Skinnergate elevation, Flat roof', 'Proprietary single ply covering with roof lights', 'Good Condition', NULL, 'No action', NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (375, 1, '6.011', 'AM', 'Roof', 'Roof slopes to Skinnergate elevation, Flat roof', 'Felt covered section with chippings and rooflights', 'Strip off and replace with new', NULL, NULL, NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (376, 1, '6.012', 'AM', 'Roof', 'Roof slopes to Skinnergate elevation, Flat roof', 'Felt covered section with chippings and rooflights', 'Strip out roof lights and replace with new.', NULL, NULL, NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (377, 1, '6.013', 'AM', 'Roof', 'Flat roof to rear of Area 5', 'Felt covered section with ventilation flue', 'Strip and recover', NULL, NULL, NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (378, 1, '6.014', 'AM', 'Soffits & Fascias', 'Skinnergate Elevation - No.4/5', 'Painted timber soffits and fascias adjacent to rainwater goods.  ', 'Timber decay and breaking down of paint finish noted at high level.  Cut out defective timber work and reinstate with new.', NULL, NULL, NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (379, 1, '6.015', 'AM', 'Soffits & Fascias', 'Skinnergate Elevation - No.4/5', 'Painted timber soffits and fascias adjacent to rainwater goods.  ', 'Decoration required to the fascia and soffit boards.  Undertake redecoration work.  ', NULL, NULL, NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (380, 1, '6.016', 'AM', 'Roof Guttering', 'Skinnergate Elevation - No.4/5', 'Lead lined parapet gutters and cast iron downpipes', 'Redecorate downpipes', NULL, NULL, NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (381, 1, '6.017', 'LM', 'Roof Guttering', 'Main Meeting House', 'Integral gutter detail adjacent to the stone string course and leadlined detail at eaves level discharging into circular cast iron down pipe and associated hopper.', 'Breaking down of paint finish particularly at base.  Allow for redecoration work.  ', NULL, 'No action', NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (382, 1, '6.018', 'LM', 'Roof Guttering', 'Main Meeting House', 'Integral gutter detail adjacent to the stone string course and leadlined detail at eaves level discharging into circular cast iron down pipe and associated hopper.', 'Consider replacement of downpipe with new.  ', NULL, NULL, 'D – decorate', NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (383, 1, '7.001', 'LM', 'Stone Cornice', 'Main Meeting House', 'Stone cornice with associated lead cover across the head of the wall at eaves level.  ', 'Evidence of weathering and spalling of the stonework in various area.  Monitor for signs of further disrepair and complete remedial work as required. ', NULL, 'No action', 'stone stablised at last QQ', NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (384, 1, '7.002', 'LM', 'Stone Cornice', 'Main Meeting House', 'Stone cornice with associated lead cover across the head of the wall at eaves level.  ', 'Excessive soiling and staining noted to stonework due to atomospheric polution.  Undertake deep clean and complete remedial work as required.  ', NULL, 'No action', NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (385, 1, '7.003', 'LM', 'Walls', 'Main Meeting House', 'Fair faced brickwork laid in a header and stretcher bond pattern.  ', 'Generally good condition with no significant defects noted at the time of inspection.  Monitor for further opening of the mortar joints.  ', NULL, 'No action', NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (386, 1, '7.004', 'LM', 'Walls', 'Main Meeting House', 'Fair faced brickwork laid in a header and stretcher bond pattern.  ', 'Stepped cracking above the right hand side ground floor window extending to the underside of the stone string course.  Rake out cracking and repoint.  Allow for replacement of lintel brickwork. ', NULL, 'No action', NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (387, 1, '7.005', 'LM', 'Stonework', 'Main Meeting House', 'Stonework across the base of the wall.  ', 'Weathering noted to individual stone; particularly to the right hand side.  Monitor for signs of further disrepair.  Undertake repairs as required. ', NULL, 'No action', NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (388, 1, '7.006', 'LM', 'Stonework', 'Main Meeting House', 'Stonework across the base of the wall.  ', 'Atmospheric polution and staining noted to stonework.  Thoroughly clean.', NULL, 'No action', NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (389, 1, '7.007', 'LM', 'Stonework', 'Main Meeting House', 'Stonework across the base of the wall.  ', 'Spalling and weathering of brickwork at low level across the base of the stonework; particularly to the right hand side.  Cut out spalled and defective sections of brickwork and replace with new.  ', NULL, 'No action', NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (390, 1, '7.008', 'LM', 'Stonework', 'Main Meeting House', 'Stonework across the base of the wall.  ', 'Repointing work undertaken with sand and cement rather than a lime mortar mix.  Rake out defective sections particularly to the left hand side and reinstate with appropriate mix. ', NULL, 'No action', NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (391, 1, '7.009', 'LM', 'Stone Steps', 'Main Meeting House', 'Stone steps to main entrance area.  ', 'Excessive weathering of the top step.  Monitor for signs of further disrepair and undertake refacing cosmestic repairs as required.  ', NULL, 'No action', NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (392, 1, '7.01', 'LM', 'Stone Steps', 'Main Meeting House', 'Stone steps to main entrance area.  ', 'Breaking down of bedding detail to the first step from the top landing.  Undertake remedial work to rebed stone and leave in good order. ', NULL, NULL, '? - consider further ', NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (393, 1, '7.011', 'LM', 'Stone Columns', 'Main Meeting House', '2 No. stone columns adjacent to the front entrance.  ', 'Breaking down of stonework at base.  Undertake refacing work.  ', NULL, 'No action', 'stone stablised at last QQ', NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (394, 1, '7.012', 'LM', 'Stone Walls', 'Main Meeting House', 'Stone walls to entrance lobby area.  ', 'Excessive weathering of the stones to either side of the main entrance doors.  Cut out defective stonework and indent with new.  ', NULL, 'No action', NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (395, 1, '7.013', 'LM', 'Stone Flagged Area', 'Main Landing Area', 'Stone flagged covered landing area.  ', 'Uneven surfaces and breaking down of top surface of stonework.  Undertake appropriate remedial repairs to ensure level landing area and to remove trip hazards.  ', NULL, 'No action', NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (396, 1, '7.014', 'LM', 'Stone Flagged Area', 'Main Landing Area', 'Stone flagged covered landing area.  ', 'Breaking down of the stone finish to the right hand side of the main entrance adjacent to the railings.  Undertake cosmetic repairs and leave in good order.  ', NULL, 'No action', NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (397, 1, '7.015', 'LM', 'Railings', 'Main Landing Area', 'Metal railings with associated paint finish; entrance gates and associated hand rails.  ', 'Allow for cyclical decoration.  ', NULL, 'No action', NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (398, 1, '7.016', 'AM', 'Soffits & Fascias', 'Friends Community Hub', 'Painted timber soffits and fascias.', 'Fair decorative paint finish.  Allow for cyclical decoration. ', NULL, 'No action', NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (399, 1, '7.017', 'AM', 'Roof Guttering', 'Friends Community Hub', 'Ogee section rainwater goods.  ', 'Breaking down of paint finish.  Allow for cyclical decoration', NULL, 'No action', NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (400, 1, '7.018', 'AM', 'Walls', 'Friends Community Hub', 'Painted masonry with decorative stonework also noted.  ', 'Generally fair condition.  Allow for cyclical decoration.  ', NULL, NULL, NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (401, 1, '7.019', 'AM', 'Windows', 'Friends Community Hub', 'Single glazed timber casement windows was noted internally.  ', 'Allow for easing; adjusting and cyclical decoration.  ', NULL, 'No action', NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (402, 1, '7.02', 'AM', 'External Walls', 'Indulgence Hair & Beauty', 'External walls with a painted rendered finish.', 'Generally fair condition.  Allow for cyclical decoration.  ', NULL, NULL, NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (403, 1, '7.021', 'AM', 'Roof', 'Indugence Hair & Beauty, Canopy above Shop Front', 'Felt covered canopy above shop front. ', 'The felt has reached end of life expectancy.  Strip out and replace with new.  ', NULL, NULL, 'TCAM', NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (404, 1, '7.022', 'AM', 'Shop Front', 'Indugence Hair & Beauty, Shop front', 'Timber shop front with associated tiled upstand to base.  ', 'Breaking down of paint finish throughout.  Undertake redecoration works. ', NULL, NULL, 'TCAM', NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (405, 1, '7.023', 'AM', 'Shop Front', 'Indugence Hair & Beauty, Shop front', 'Timber shop front with associated tiled upstand to base.  ', 'Missing tiles and loose tiles at low level to right hand side.  Strip out and replace with new.  ', NULL, NULL, NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (406, 1, '7.024', 'LM', 'Walls', 'Right Elevation to Friends School Yard', 'External masonry with newly infilled section of modern brickwork in a header and stretcher bond pattern ', 'Excessive weathering and spalling of masonry. Cut out and replace with new.', NULL, NULL, NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (407, 1, '7.025', 'LM', 'Walls', 'Right Elevation to Friends School Yard', 'External masonry with newly infilled section of modern brickwork in a header and stretcher bond pattern ', 'Weathering of brickwork adjacent to Skinnergate at low level.  Cut out defective bricks and replace with new.  ', NULL, NULL, NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (408, 1, '7.026', 'LM', 'Walls', 'Right Elevation to Friends School Yard', 'External masonry with newly infilled section of modern brickwork in a header and stretcher bond pattern ', 'Isolated open and defective mortar joints.  Rake out and repoint.  ', NULL, NULL, NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (409, 1, '7.027', 'LM', 'Walls', 'Right Elevation to Friends School Yard', 'External masonry with newly infilled section of modern brickwork in a header and stretcher bond pattern ', 'Historic settlement cracking adjacent to the front beam within the area.  Rake out; repoint and monitor for signs of movement.  ', NULL, NULL, NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (410, 1, '7.028', 'LM', 'Windows', 'Right Elevation to Friends School Yard', 'Timber sliding sash windows with associated metal security grilles.  ', 'The windows have been painted shut but are in fair decorative paint finish.  Allow for cyclical decoration. ', NULL, NULL, NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (411, 1, '7.029', 'LM', 'Roof Guttering', 'Right Elevation to Friends School Yard', 'Cast iron downpipe with associated hopper.  ', 'Breaking down of paint finish.  Redecorate. ', NULL, NULL, NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (412, 1, '7.03', 'LM', 'Asbestos', 'Right Elevation to Friends School Yard', 'Assumed asbestos boarding to underside of ceiling surface.  ', 'Undertake testing and confirm accordingly.  ', NULL, NULL, 'check', NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (413, 1, '7.031', 'LM', 'Timber Beams', 'Right Elevation to Friends School Yard', 'Timber painted beams supporting the roof construction.  ', 'Acceptable condition. ', NULL, NULL, NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (414, 1, '7.032', 'LM', 'Timber Beams', 'Right Elevation to Friends School Yard', 'Metal plates have been fitted to the timber work  ', 'Evidence of corrosion staining.  Allow for redecoration and rubbing down. ', NULL, NULL, NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (415, 1, '7.033', 'LM', 'Brickwork', 'Rear Elevation adjacent to Alleyway', 'Fair faced masonry laid in a header and stretcher bond pattern indicative of a solid wall construction.  ', 'Isolated open mortar joints.  Rake out and repoint.  ', NULL, NULL, NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (416, 1, '7.034', 'LM', 'Brickwork', 'Rear Elevation adjacent to Alleyway', 'Fair faced masonry laid in a header and stretcher bond pattern indicative of a solid wall construction.  ', 'General weathering and spalling of masonry at low level to the left hand side of red fire escape door.  Consider replacement of brickwork in due course.  ', NULL, NULL, NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (417, 1, '7.035', 'LM', 'Brickwork', 'Rear Elevation adjacent to Alleyway', 'Fair faced masonry laid in a header and stretcher bond pattern indicative of a solid wall construction.  ', 'Excessive weathering and staining of masonry adjacent to the external tap.  Thoroughly clean masonry to remove all areas of staining.  Rake out and repoint open and defective mortar joints.  ', NULL, NULL, NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (418, 1, '7.036', 'LM', 'Brickwork', 'Rear Elevation adjacent to Alleyway', 'Fair faced masonry laid in a header and stretcher bond pattern indicative of a solid wall construction.  ', 'Excessive weathering of brickwork at high level to the right handside of the double windows above the mono-pitched roof.  Cut out defective sections of mortar pointing and brickwork and reinstate with new. ', NULL, NULL, NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (419, 1, '7.037', 'LM', 'Brickwork', 'Rear Elevation adjacent to Alleyway', 'Fair faced masonry laid in a header and stretcher bond pattern indicative of a solid wall construction.  ', 'Investigate potential for corrosion to the security grilles where they bed into the wall and undertake treatment works as required.  ', NULL, NULL, NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (420, 1, '7.038', 'LM', 'Brickwork', 'Rear Elevation adjacent to Alleyway', 'Fair faced masonry laid in a header and stretcher bond pattern indicative of a solid wall construction.  ', 'Excessively weathered brickwork to the brick upstand wall to the right hand side of the mono-pitched roof slope.  Replace defective bricks with new.  ', NULL, NULL, NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (421, 1, '7.039', 'LM', 'Rendered Finish', 'Rear Elevation adjacent to Alleyway', 'Rendered finish to walls to the right hand side of the mono-pitched roof slope and then at high level adjacent to the wardens flat.', 'Cracked and defective sections of render noted particularly given the damp penetration identified within the rear toilets. Consider hacking off render and reinstate with new.  ', NULL, NULL, NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (422, 1, '7.04', 'LM', 'Rendered Finish', 'Rear Elevation adjacent to Alleyway', 'Rendered finish to walls to the right hand side of the mono-pitched roof slope and then at high level adjacent to the wardens flat.', 'Breaking down of decorative paint finish to rendered finish.  Consider redecoration work.  ', NULL, NULL, NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (423, 1, '7.041', 'LM', 'Roof', 'Warden''s Flat Flat Roof', 'Felt covered flat roof with associated paint finish applied. ', 'Breaking down of felt finish around perimeter with water penetration noted internally. Strip of and replace with new.', NULL, NULL, NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (424, 1, '7.042', 'LM', 'Roof', 'Warden''s Flat Flat Roof', 'Felt covered flat roof with associated paint finish applied. ', 'Splitting noted to individual joints to the proprietary covering.  Undertake remedial works in accordance with manufacturer''s recommendations.  ', NULL, NULL, NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (425, 1, '7.043', 'LM', 'Roof', 'Warden''s Flat Flat Roof', 'Felt covered flat roof with associated paint finish applied. ', 'Lifting of the proprietary covering around the perimeter of the area particularly adjacent to the guttering.  Readhere and complete repairs in accordance with manufacturer''s recommendations.  ', NULL, NULL, NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (426, 1, '7.044', 'LM', 'Facia Boards', 'Warden''s Flat, Soffit & Fascia adjacent to Warden''s Flat', 'Painted timber soffit and fascia board. ', 'Redecorate.  ', NULL, NULL, 'replaced Jan 2026', NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (427, 1, '7.045', 'LM', 'External metal work', 'Metal Staircase to rear Studio', 'Painted metal staircase to rear studio with checker plate treads; etc.  ', 'Breaking down of paint finish.  Redecorate.  ', NULL, NULL, NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (428, 1, '7.046', 'LM', 'Handrail', 'Studio', 'Metal handrail around the perimeter of the area with mesh in place and vertical uprights.', 'Corrosion staining noted in various area with breaking down of paint finish.  Redecorate. ', NULL, NULL, NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (429, 1, '7.047', 'LM', 'Roof', 'Main Staircase to Flat Roof Area', 'Steel staircase with a paint finish and associated handrails.  ', 'Breaking down of paint finish noted to the nosing.  Redecorate.  ', NULL, NULL, NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (430, 1, '7.048', 'LM', 'Roof', 'Main Staircase to Flat Roof Area', 'Steel staircase with a paint finish and associated handrails.  ', 'General soiling and staining present.  Thoroughly clean. ', NULL, NULL, NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (431, 1, '7.049', 'LM', 'Walls', 'Right Elevation to Meeting Hall', 'Fair faced masonry in a header and stretcher bond pattern.  ', 'Generally good condition.  Monitor for signs of further open and defective mortar joints.  ', NULL, NULL, NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (432, 1, '7.05', 'LM', 'Rendered Finish', 'Right Elevation to Meeting Hall', 'Decorated rendered finish to the elevation.  ', 'Generally good condition.  Allow for cyclical decoration of painted element.', NULL, NULL, NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (433, 1, '7.051', 'LM', 'Windows', 'Right Elevation to Meeting Hall', 'Single glazed timber sliding sash windows which have been painted shut.  ', 'Ease; adjust; overhaul and leave fully operational.  ', NULL, NULL, NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (434, 1, '7.052', 'LM', 'Windows', 'Right Elevation to Meeting Hall', 'Single glazed timber sliding sash windows which have been painted shut.  ', 'Minor shrinkage cracking noted to the cement fillet to either side of the window frames.  Rake out and replace with new.  ', NULL, NULL, NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (435, 1, '7.053', 'LM', 'Entrance Door to WC', 'External Elevation to WCs', 'Timber framed ledged and braced entrance door to WC area.  ', 'Generally good.  Allow for cyclical decoration. ', NULL, NULL, NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (436, 1, '7.054', 'LM', 'Soffit & Fascia', 'External Elevation to WCs', 'Concrete soffit to underside of roof construction with part paint finish.  ', 'Redecorate. ', NULL, NULL, NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (437, 1, '7.055', 'LM', 'Roof Guttering', 'External Elevation to WCs', 'Half round plastic gutters discharging into cast iron downpipe.  ', 'Generally good condition.  Allow for cyclical cleaning.  ', NULL, NULL, NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (438, 1, '7.056', 'AM', 'External elevation', 'Timber First Floor Extension', 'Timber first floor extension to rear of Studio with sliding sash single glazed timber windows and a paint finish provided throughout.  ', 'Breaking down of paint finish with evidence of timber decay noted to the panelling to the rear elevation.  Strip out and replace rear timber panelling. ', NULL, NULL, NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (439, 1, '7.057', 'AM', 'External elevation', 'Timber First Floor Extension', 'Timber first floor extension to rear of Studio with sliding sash single glazed timber windows and a paint finish provided throughout.  ', 'Thoroughly rub down and complete external redecoration works to all areas. ', NULL, NULL, NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (440, 1, '7.058', 'AM', 'Boundary Wall', 'Beauty Studio - Rear Boundary Wall', 'Fair faced brickwork with associated coping detail to rear of area.  ', 'Damp staining noted around perimeter.  Thoroughly clean masonry and rub down to remove all areas of staining.', NULL, NULL, NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (441, 1, '7.059', 'AM', 'Boundary Wall', 'Beauty Studio - Rear Boundary Wall', 'Fair faced brickwork with associated coping detail to rear of area.  ', 'Spalled and defective sections of brickwork to the head of wall.  Replace defective bricks with new.  ', NULL, NULL, NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (442, 1, '7.06', 'AM', 'Wall', 'Alleyway - Right Elevation', 'Fair faced masonry laid in a header and stretcher bond pattern indicative of a solid wall construction with a number of openings in filled  ', 'Excessive salt staining and delamination of the external face of the masonry towards the rear of the area.  Cut out defective sections of brickwork and reinstate with new.  ', NULL, NULL, NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (443, 1, '7.061', 'AM', 'Entrance Gate', 'Rear Yard', 'Timber framed ledged and braced gate with a paint finish.  ', 'Breaking down of paint finish throughout. Redecorate.  ', NULL, NULL, NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (444, 1, '7.062', 'AM', 'Entrance Gate', 'Rear Yard', 'Timber framed ledged and braced gate with a paint finish.  ', 'Consider replacement with new metal unit.  ', NULL, NULL, NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (445, 1, '7.063', 'LM', 'Walls', 'Rear Elevation to Meeting Hall', 'Fair faced masonry with a header and stretcher bond pattern with soldier course detail above the rear windows.  ', 'Spalled and defective brickwork above ventilation panel to the roof void.  Replace defective bricks with new.  ', NULL, NULL, NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (446, 1, '7.064', 'LM', 'Walls', 'Rear Elevation to Meeting Hall', 'Fair faced masonry with a header and stretcher bond pattern with soldier course detail above the rear windows.  ', 'Ivy growth noted to elevation.  Remove.  ', NULL, NULL, NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (447, 1, '7.065', 'LM', 'Walls', 'Rear Elevation to Meeting Hall', 'Fair faced masonry with a header and stretcher bond pattern with soldier course detail above the rear windows.  ', 'Isolated areas of open and defective mortar joints to masonry.  Rake out and repoint', NULL, NULL, NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (448, 1, '7.066', 'LM', 'Walls', 'Rear Elevation to Meeting Hall', 'Fair faced masonry with a header and stretcher bond pattern with soldier course detail above the rear windows.  ', 'Slightly displaced water table to the left hand side roof slope.  Undertake further investigations and secure.  ', NULL, NULL, NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (449, 1, '7.067', 'LM', 'Walls', 'Right Elevation to Meeting Hall', 'Fair faced masonry with a header and stretcher bond pattern with soldier course detail above the rear windows.  ', 'Spalling and weathering noted to the soldier course detail above the windows.  Allow for replacement of defective sections of masonry as required.  ', NULL, NULL, NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (450, 1, '7.068', 'LM', 'Walls', 'Right Elevation to Meeting Hall', 'Fair faced masonry with a header and stretcher bond pattern with soldier course detail above the rear windows.  ', 'Isolated areas of open and defective mortar joints.  Rake out and repoint.', NULL, NULL, NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (451, 1, '7.069', 'LM', 'Walls', 'Right Elevation to Meeting Hall', 'Fair faced masonry with a header and stretcher bond pattern with soldier course detail above the rear windows.  ', 'Salt staining noted to masonry at low level to the right hand side of the elevation.  Thoroughly clean masonry and replace spalled and defective sections of brickwork.  ', NULL, NULL, NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (452, 1, '7.07', 'LM', 'Windows', 'Right Elevation to Meeting Hall', 'Single glazed timber sliding sash windows. ', 'The windows have been painted shut.  Ease; adjust; overhaul and leave fully operational.  ', NULL, NULL, NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (453, 1, '7.071', 'LM', 'Windows', 'Right Elevation to Meeting Hall - Ground Floor', 'Single glazed timber sliding sash windows. ', 'Minor timber decay to to base of right hand side.  Undertake splice repairs and redecorate.  ', NULL, NULL, NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (454, 1, '7.072', 'LM', 'Doors', 'Right Elevation to Meeting Hall - Ground Floor', 'Part wired glazed door set with associated pull handle; 2 No. deadlocks and associated side panels and one and half pair hinges. ', 'Thoroughly rub down; prepare and decorate.  ', NULL, NULL, NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (455, 1, '7.073', 'LM', 'Doors', 'Right Elevation to Meeting Hall - Ground Floor', 'Part wired glazed doorset with associated pull handle; 2 No. deadlocks and associated side panels and one and half pair hinges. ', 'Ease; adjust; overhaul and leave fully operational.', NULL, NULL, NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (456, 1, '7.074', 'LM', 'Walls', 'Rear Elevation', 'Fair faced masonry with a header and stretcher bond pattern with soldier course detail above the rear windows.  ', 'Damp staining running around perimeter of rear elevation and associated left hand side return.  Thoroughly clean masonry to removal all areas of salt staining.  ', NULL, NULL, NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (457, 1, '7.075', 'LM', 'Walls', 'Rear Elevation', 'Fair faced masonry with a header and stretcher bond pattern with soldier course detail above the rear windows.  ', 'Spalled and defective sections of brickwork noted at low level to the left hand side wall.  Cut out defective sections of masonry and reinstate with new. ', NULL, NULL, NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (458, 1, '7.076', 'LM', 'Walls', 'Left Elevation', 'Fair faced masonry with a header and stretcher bond pattern indicative of a solid wall construction', 'Good condition with no significant defects noted.', NULL, NULL, NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (459, 1, '7.077', 'AM', 'Windows', 'Left Elevation', 'Timber single glazed sliding sash windows with a paint finish.  ', 'Undertake redecoration work as required.  ', NULL, NULL, NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (460, 1, '7.078', 'AM', 'Walls', 'Left Elevation, Single Storey', 'Fair faced brickwork laid in a stretcher bond pattern; indicative of cavity wall construction.  ', 'No significant defects noted at the time of the inspection. ', NULL, NULL, NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (461, 1, '7.079', 'AM', 'Walls', 'Rear Elevation to Mono-Pitched Extension.', 'Fair faced brickwork laid in a stretcher bond pattern with a brick on edge detail above the original section of the masonry.  ', 'Significant movement away from the adjacent boundary wall and associated property.  Cut out cracking; undertake stitch repair work and leave in good order.  ', NULL, NULL, NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (462, 1, '7.08', 'AM', 'Walls', 'Rear Elevation to Mono-Pitched Extension.', 'Fair faced brickwork laid in a stretcher bond pattern with a brick on edge detail above the original section of the masonry.  ', 'Cracked and defective sections of morter joints adjacent to extraction vents.  Rake out and repoint. ', NULL, NULL, NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (463, 1, '8.001', NULL, 'Ceilings', 'Building wide', 'Plastered and painted.', 'Redecorate in line with lifespan expiry.', NULL, NULL, NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (464, 1, '8.002', NULL, 'Walls', 'Building wide', 'Plastered and painted.', 'Redecorate in line with lifespan expiry.', NULL, NULL, NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (465, 1, '8.003', NULL, 'Windows', 'Building wide', 'Internal painted timber window frames', 'Redecorate in line with lifespan expiry.', NULL, NULL, NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (466, 1, '8.004', NULL, 'Doors', 'Building wide', 'Painted timber doorsets; being panelled and framed and braced units; with a combination of ironmongery', 'Redecorate in line with lifespan expiry.', NULL, NULL, NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (467, 1, '8.005', NULL, 'Skirting Board', 'Building wide, Skirtings and architraves', 'Painted timber skirting boards', 'Redecorate in line with lifespan expiry.', NULL, NULL, NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (468, 1, '8.006', NULL, 'Windows', 'Building wide', 'External painted timber window frames', 'Redecorate in line with lifespan expiry.', NULL, NULL, NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (469, 1, '8.007', NULL, 'Doors', 'Building wide', 'External painted timber doors and frames', 'Redecorate in line with lifespan expiry.', NULL, NULL, NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (470, 1, '8.008', NULL, 'Carpet Flooring', 'Building wide', 'Eventual reach of end of lifespan.', 'Replace in line with lifespan expiry.', NULL, NULL, NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (471, 1, '8.009', NULL, 'Vinyl Flooring', 'Building wide', 'Eventual reach of end of lifespan.', 'Replace in line with lifespan expiry.', NULL, NULL, NULL, NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (472, 1, '9.001', NULL, 'Electrical', 'Electrical Supply and Distribution', 'Incoming electrical supply; with distribution via LV cabling to surface mounted sockets. ', 'Conduct 5 year fixed wiring testing.  ', NULL, NULL, 'EICR 2025', NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (473, 1, '9.002', NULL, 'Electrical', 'Electrical Equipment', 'Various electrical fittings and fixtures throughout the building served from LV supplies. ', 'Conduct annual PAT testing.  ', NULL, NULL, 'last test 2024', NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (474, 1, '9.003', NULL, 'Electrical', 'Electrical Equipment', 'Ongoing service of heating systems ', 'Gas safe registered engineer to undertake services annually', NULL, NULL, 'due May 2026 ', NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (475, 1, '9.004', NULL, 'Electrical', 'Electrical Equipment', 'Various bulkhead emergency light fittings and integral emergency fittings within internal areas; with battery packs. ', 'Conduct annual emergency light testing.  ', NULL, NULL, 'tested Jan 2026', NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (476, 1, '9.005', NULL, 'Fire Safety Order', 'Statutory Duties', 'Fire Risk Assessments', 'Commission an update/review of the Fire Risk Assessments for the buildings.  ', NULL, NULL, 'To check', NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (477, 1, '9.006', NULL, 'Legionella', 'Statutory Duties', 'Entire water and heating systems', 'Conduct annual legionella testing.', NULL, NULL, '??', NULL, 1);
INSERT INTO public.survey_report (item_id, data_set_id, survey_ref, "Type", "Element Type", "Location", "Description", "Maintenance Required", "Priority", "Tranche", "Notes", terms, organisation_id) VALUES (478, 1, '9.007', NULL, 'Asbestos', 'Statutory Duties', 'Control of Asbestos Regulations 2012 duties.  ', 'Provide asbestos register/ undertake asbestos management survey as appropriate to identify all potential ACM''s and complete remedial work as required', NULL, NULL, 'Asbestos report on file', NULL, 1);


--
-- Data for Name: usr; Type: TABLE DATA; Schema: public; Owner: -
--

INSERT INTO public.usr (usr_id, account_name, first_name, last_name, role, password, start_date, end_date, organisation_id) VALUES (1, 'nwilson', 'Nicholas', 'Wilson', 'ADMIN', '$2a$10$B9Qk4YY3GP2Vtc1sh/i9w.Lg7gRW41zWcgGTbpaaRIJzMwBYvBbBq', '2026-11-21', NULL, 1);
INSERT INTO public.usr (usr_id, account_name, first_name, last_name, role, password, start_date, end_date, organisation_id) VALUES (2, 'guest', 'Guest', 'guest', 'VIEWER', '$2a$10$pjRglVeJAwT73blpbm4aq.97GZQSZJZWn/Z046.AIsYPyWQyUZePi', '2026-11-21', NULL, 1);
INSERT INTO public.usr (usr_id, account_name, first_name, last_name, role, password, start_date, end_date, organisation_id) VALUES (3, 'hwhittington', 'Helen', 'Whittington', 'EDITOR', '$2a$10$dM4OONktE5swCjzcGRNdie9KhmoFz10kTbbRQ1v3JH1PBA87Ea83G', '2026-12-05', NULL, 1);


--
-- Name: contractor_contractor_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.contractor_contractor_id_seq', 1, true);


--
-- Name: organisation_organisation_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.organisation_organisation_id_seq', 1, true);


--
-- Name: quote_quote_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.quote_quote_id_seq', 3, true);


--
-- Name: survey_data_set_data_set_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.survey_data_set_data_set_id_seq', 1, true);


--
-- Name: survey_report_item_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.survey_report_item_id_seq', 478, true);


--
-- Name: usr_usr_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.usr_usr_id_seq', 3, true);


--
-- Name: contractor contractor_business_name_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.contractor
    ADD CONSTRAINT contractor_business_name_key UNIQUE (business_name);


--
-- Name: contractor contractor_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.contractor
    ADD CONSTRAINT contractor_pkey PRIMARY KEY (contractor_id);


--
-- Name: organisation organisation_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.organisation
    ADD CONSTRAINT organisation_pkey PRIMARY KEY (organisation_id);


--
-- Name: quote quote_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.quote
    ADD CONSTRAINT quote_pkey PRIMARY KEY (quote_id);


--
-- Name: survey_data_set survey_data_set_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.survey_data_set
    ADD CONSTRAINT survey_data_set_pkey PRIMARY KEY (data_set_id);


--
-- Name: survey_report survey_report_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.survey_report
    ADD CONSTRAINT survey_report_pkey PRIMARY KEY (data_set_id, item_id);


--
-- Name: usr usr_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.usr
    ADD CONSTRAINT usr_pkey PRIMARY KEY (usr_id);


--
-- Name: idx_contractor_organisation_id; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_contractor_organisation_id ON public.contractor USING btree (organisation_id);


--
-- Name: contractor contractor_organisation_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.contractor
    ADD CONSTRAINT contractor_organisation_id_fkey FOREIGN KEY (organisation_id) REFERENCES public.organisation(organisation_id);


--
-- Name: quote quote_contractor_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.quote
    ADD CONSTRAINT quote_contractor_id_fkey FOREIGN KEY (contractor_id) REFERENCES public.contractor(contractor_id);


--
-- Name: quote quote_contractor_name_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.quote
    ADD CONSTRAINT quote_contractor_name_fkey FOREIGN KEY (contractor_name) REFERENCES public.contractor(business_name);


--
-- Name: quote quote_organisation_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.quote
    ADD CONSTRAINT quote_organisation_id_fkey FOREIGN KEY (organisation_id) REFERENCES public.organisation(organisation_id);


--
-- Name: survey_data_set survey_data_set_organisation_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.survey_data_set
    ADD CONSTRAINT survey_data_set_organisation_id_fkey FOREIGN KEY (organisation_id) REFERENCES public.organisation(organisation_id);


--
-- Name: survey_report survey_report_organisation_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.survey_report
    ADD CONSTRAINT survey_report_organisation_id_fkey FOREIGN KEY (organisation_id) REFERENCES public.organisation(organisation_id);


--
-- Name: survey_report survey_report_survey_data_set_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.survey_report
    ADD CONSTRAINT survey_report_survey_data_set_id_fkey FOREIGN KEY (data_set_id) REFERENCES public.survey_data_set(data_set_id);


--
-- Name: usr usr_organisation_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.usr
    ADD CONSTRAINT usr_organisation_id_fkey FOREIGN KEY (organisation_id) REFERENCES public.organisation(organisation_id);


--
-- PostgreSQL database dump complete
--


