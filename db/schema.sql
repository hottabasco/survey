--
-- PostgreSQL database dump
--

\restrict yy9BJm1YkPhAa7P2I4NFvuEggtV8qPs3Zz81ZZqG1fxmDTiHFrJDBx0SMYrRJJz

-- Dumped from database version 16.15 (Ubuntu 16.15-0ubuntu0.24.04.1)
-- Dumped by pg_dump version 16.15 (Ubuntu 16.15-0ubuntu0.24.04.1)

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
    organisation_id integer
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
    qoute_date date DEFAULT CURRENT_DATE NOT NULL,
    quote_option character varying,
    quote_body character varying,
    data_set_id integer,
    data_set_name character varying(20),
    tranche character varying(20),
    quote_active boolean DEFAULT true,
    quote_accepted boolean DEFAULT false,
    price numeric(10,2),
    organisation_id integer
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
    organisation_id integer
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
    item_id numeric NOT NULL,
    "Type" character varying,
    "Element Type" character varying NOT NULL,
    "Location" character varying NOT NULL,
    "Description" character varying NOT NULL,
    "Maintenance Required" character varying NOT NULL,
    "Priority" boolean,
    "Tranche" character varying,
    "Notes" character varying,
    data_set_id integer NOT NULL,
    terms character varying,
    organisation_id integer
);


--
-- Name: usr; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.usr (
    usr_id numeric NOT NULL,
    account_name character varying,
    first_name character varying NOT NULL,
    last_name character varying NOT NULL,
    role character varying NOT NULL,
    password character varying NOT NULL,
    start_date date DEFAULT CURRENT_DATE NOT NULL,
    end_date date,
    organisation_id integer
);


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

\unrestrict yy9BJm1YkPhAa7P2I4NFvuEggtV8qPs3Zz81ZZqG1fxmDTiHFrJDBx0SMYrRJJz

