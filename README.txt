The 'Survey' application manages Survey data, Contractors, Quotes and Application users.
The application uses:
    a Postgresql v16.15 database in production
    a Postgresql v19    database in the development environment
    JDBC (PgJDBC) v42.7.15
The application build stack is Jakarta Faces 4, Primefaces v16.0.3 and Java jdk-25.0.5.1 (LTS)
The application is deployed to TomEE v10.2.0 in both development and production environments.
The application is built using ant v1.10.17, all development is from the command line rather than using an IDE.
The Development environment is local PC, running Linux Mint 22.3
The Production environment is an Oracle Cloud Instance, running Ubuntu 24 LTS

The Postgresql database is called ntm, and it contains the following tables:

survey_report:
    item_id numeric NOT NULL,
    data_set_id integer NOT NULL,
    "Type" character varying COLLATE pg_catalog."default",
    "Element Type" character varying COLLATE pg_catalog."default" NOT NULL,
    "Location" character varying COLLATE pg_catalog."default" NOT NULL,
    "Description" character varying COLLATE pg_catalog."default" NOT NULL,
    "Maintenance Required" character varying COLLATE pg_catalog."default" NOT NULL,
    "Priority" boolean,
    "Tranche" character varying COLLATE pg_catalog."default",
    "Notes" character varying COLLATE pg_catalog."default",
    terms character varying COLLATE pg_catalog."default",
    organisation_id integer NOT NULL,
    CONSTRAINT survey_report_pkey PRIMARY KEY (data_set_id, item_id),
    CONSTRAINT survey_report_organisation_id_fkey FOREIGN KEY (organisation_id)
        REFERENCES public.organisation (organisation_id) MATCH SIMPLE
        ON UPDATE NO ACTION
        ON DELETE NO ACTION,
    CONSTRAINT survey_report_survey_data_set_id_fkey FOREIGN KEY (data_set_id)
        REFERENCES public.survey_data_set (data_set_id) MATCH SIMPLE
        ON UPDATE NO ACTION
        ON DELETE NO ACTION

usr:
    usr_id serial NOT NULL,
    account_name character varying COLLATE pg_catalog."default" NOT NULL,
    first_name character varying COLLATE pg_catalog."default" NOT NULL,
    last_name character varying COLLATE pg_catalog."default" NOT NULL,
    role character varying COLLATE pg_catalog."default" NOT NULL,
    password character varying COLLATE pg_catalog."default" NOT NULL,
    start_date date NOT NULL DEFAULT CURRENT_DATE,
    end_date date,
    organisation_id integer NOT NULL,
    CONSTRAINT usr_pkey PRIMARY KEY (usr_id),
    CONSTRAINT usr_account_name_organisation_id_key UNIQUE (account_name, organisation_id),
    CONSTRAINT usr_organisation_id_fkey FOREIGN KEY (organisation_id)
        REFERENCES public.organisation (organisation_id) MATCH SIMPLE
        ON UPDATE NO ACTION
        ON DELETE NO ACTION,
    CONSTRAINT usr_role_check CHECK (role::text = ANY (ARRAY['ADMIN'::character varying::text, 'EDITOR'::character varying::text, 'VIEWER'::character varying::text]))
--
-- because this already includes CONSTRAINT usr_account_name_organisation_id_key UNIQUE (account_name, organisation_id), PostgreSQL will
-- automatically creates an identical B-tree index on (account_name, organisation_id)
--

survey_data_set:
    data_set_id serial NOT NULL,
    data_set_name character varying(20) COLLATE pg_catalog."default",
    data_set_description text COLLATE pg_catalog."default" NOT NULL,
    start_date date NOT NULL DEFAULT CURRENT_DATE,
    end_date date,
    organisation_id integer,
    CONSTRAINT survey_data_set_pkey PRIMARY KEY (data_set_id),
    CONSTRAINT survey_data_set_organisation_id_fkey FOREIGN KEY (organisation_id)
        REFERENCES public.organisation (organisation_id) MATCH SIMPLE
        ON UPDATE NO ACTION
        ON DELETE NO ACTION

contractor:
    contractor_id serial NOT NULL,
    business_name character varying(20) COLLATE pg_catalog."default" NOT NULL,
    contact_name character varying(20) COLLATE pg_catalog."default",
    trade character varying(20) COLLATE pg_catalog."default",
    email_address character varying(100) COLLATE pg_catalog."default",
    phone character varying(20) COLLATE pg_catalog."default",
    address character varying(200) COLLATE pg_catalog."default",
    notes text COLLATE pg_catalog."default",
    start_date date NOT NULL DEFAULT CURRENT_DATE,
    end_date date,
    sort_code character(8) COLLATE pg_catalog."default",
    account_number character(12) COLLATE pg_catalog."default",
    bank_account_name character varying(40) COLLATE pg_catalog."default",
    company_number character varying(10) COLLATE pg_catalog."default",
    mobile character varying(20) COLLATE pg_catalog."default",
    terms character varying(200) COLLATE pg_catalog."default",
    organisation_id integer,
    CONSTRAINT contractor_pkey PRIMARY KEY (contractor_id),
    CONSTRAINT contractor_business_name_key UNIQUE (business_name),
    CONSTRAINT contractor_organisation_id_fkey FOREIGN KEY (organisation_id)
        REFERENCES public.organisation (organisation_id) MATCH SIMPLE
        ON UPDATE NO ACTION
        ON DELETE NO ACTION

quote:
    quote_id serial NOT NULL,
    contractor_id integer NOT NULL,
    contractor_name character varying(20) COLLATE pg_catalog."default" NOT NULL,
    quote_title character varying COLLATE pg_catalog."default",
    qoute_date date NOT NULL DEFAULT CURRENT_DATE,
    quote_option character varying COLLATE pg_catalog."default",
    quote_body character varying COLLATE pg_catalog."default",
    data_set_id integer,
    data_set_name character varying(20) COLLATE pg_catalog."default",
    tranche character varying(20) COLLATE pg_catalog."default",
    quote_active boolean DEFAULT true,
    quote_accepted boolean DEFAULT false,
    price numeric(10,2),
    organisation_id integer,
    CONSTRAINT quote_pkey PRIMARY KEY (quote_id),
    CONSTRAINT quote_contractor_id_fkey FOREIGN KEY (contractor_id)
        REFERENCES public.contractor (contractor_id) MATCH SIMPLE
        ON UPDATE NO ACTION
        ON DELETE NO ACTION,
    CONSTRAINT quote_contractor_name_fkey FOREIGN KEY (contractor_name)
        REFERENCES public.contractor (business_name) MATCH SIMPLE
        ON UPDATE NO ACTION
        ON DELETE NO ACTION,
    CONSTRAINT quote_organisation_id_fkey FOREIGN KEY (organisation_id)
        REFERENCES public.organisation (organisation_id) MATCH SIMPLE
        ON UPDATE NO ACTION
        ON DELETE NO ACTION

quote_photograph:
    quote_photograph_id serial NOT NULL,
    quote_id integer NOT NULL,
    organisation_id integer,
    original_filename character varying(255) COLLATE pg_catalog."default" NOT NULL,
    storage_filename character varying(100) COLLATE pg_catalog."default" NOT NULL,
    thumbnail_filename character varying(100) COLLATE pg_catalog."default" NOT NULL,
    content_type character varying(50) COLLATE pg_catalog."default" NOT NULL,
    file_size_bytes bigint NOT NULL,
    caption character varying(255) COLLATE pg_catalog."default",
    display_order integer NOT NULL DEFAULT 0,
    uploaded_at timestamp with time zone NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT quote_photograph_pkey PRIMARY KEY (quote_photograph_id),
    CONSTRAINT quote_photograph_storage_filename_key UNIQUE (storage_filename),
    CONSTRAINT quote_photograph_thumbnail_filename_key UNIQUE (thumbnail_filename),
    CONSTRAINT quote_photograph_quote_id_fkey FOREIGN KEY (quote_id)
        REFERENCES public.quote (quote_id) MATCH SIMPLE
        ON UPDATE NO ACTION
        ON DELETE CASCADE,
    CONSTRAINT quote_photograph_organisation_id_fkey FOREIGN KEY (organisation_id)
        REFERENCES public.organisation (organisation_id) MATCH SIMPLE
        ON UPDATE NO ACTION
        ON DELETE NO ACTION

CREATE INDEX idx_quote_photograph_quote_id
    ON public.quote_photograph USING btree (quote_id);

organisation:
    organisation_id serial NOT NULL,
    organisation_name character varying(30) COLLATE pg_catalog."default" NOT NULL,
    organisation_code character varying(4) COLLATE pg_catalog."default",
    address character varying(100) COLLATE pg_catalog."default",
    start_date date NOT NULL DEFAULT CURRENT_DATE,
    organisation_active boolean DEFAULT true,
    CONSTRAINT organisation_pkey PRIMARY KEY (organisation_id)

The Application implements the following functionality: 
1. User Login
2. User Managment: CRUD for users
3. Survey Data Set Managment: CRUD for survey data sets
4. Can load csv files of survey data into the database where csv data is structured as per the survey_report table,
    except that the csv data is not expected to contain a 'data_set_id' field. 
    The csv loader works as follows:
    a. prompt for a filename and path for a csv file that contains survey data set to be loaded.
    b. Prompt for a name for the data set to be loaded
    c. Prompt for a description for the data set to be loaded
    d. Reads the csv file
    e. If the file cannot be read, display an error message then abandon the data load.
    f. Create a new record in the survey_data_set database table, using the name and description input by the user. 
    g. Load CSV data into the survey_report table, setting survey_report.data_set_id to the id from survey_data_set table
5. Display, Filter, Search, Sort, Edit and Add Survey Records
6. Copy button, makes survey data available for pasting into LibreOffice Writer document.
7. Contractor Management, CRUD for contractors
8. Organisations: CRUD for organisations. The intention is for multiple organisations to be able to use the application,
   and each organisation only sees its own users, surveys, contractors and quotes.
9. Quote management: CRUD for quotes, with the ability to filter on quote title.
    default sort is by Contractor, Quote Title and Option. Copy data for pasting into LibreOffice Writer document
10. Button on the quotes page that copies quote information to a copy/paste buffer, such that the copied quote information can be pasted into a LibreOffice writer document. 
11. Image handling within the quotes page, to enable uploading & management of photographs that may accompany quotes.
    Supports unlimited number of photos, is only limited by server dis space.
12. Disk Space usage monitoring, important for the Oracle Cloud Instance, to stay within the free tier.
    Monitoring includes:
    - Total number of stored images (full + thumbnails)
    - Filesystem usage for photographs:
    - list the top 15 largest image files
    - List database space usage, for photos, listed by organisation:
    - Free space remaining on the disk/partition hosting /opt/survey-data
      The application itself automatically runs monitoring each day at 2:00am, and logs the results of each monitoring run to a database table, system_storage_log, so that you can query disk space usage using SQL, and you can do that for the Oracle Cloud Instance from the local machine, 

SQL Query to check the daily summary row(s):
PGPASSWORD='<database password>' psql -h 127.0.0.1 -U appuser -d ntm -c "
SELECT log_id,
       recorded_at,
       total_file_count,
       pg_size_pretty(full_dir_bytes) AS full_size,
       pg_size_pretty(thumbs_dir_bytes) AS thumbs_size,
       pg_size_pretty(total_photos_bytes) AS total_photos,
       pg_size_pretty(partition_usable_bytes) AS disk_free,
       ROUND((partition_used_bytes::numeric / NULLIF(partition_total_bytes, 0)) * 100, 1) AS disk_used_pct
FROM public.system_storage_log
ORDER BY recorded_at DESC
LIMIT 10;
"

SQL Query to check  the per-organisation breakdown from the latest run:
PGPASSWORD='<database password>' psql -h 127.0.0.1 -U appuser -d ntm -c "
SELECT elem->>'organisation' AS organisation,
       (elem->>'photo_count')::int AS photo_count,
       pg_size_pretty((elem->>'full_size_bytes')::bigint) AS full_size
FROM public.system_storage_log,
     jsonb_array_elements(org_usage_json) AS elem
WHERE log_id = (SELECT MAX(log_id) FROM public.system_storage_log);
"

The folder structure for development purposes is:
./src
./src/survey.properties.example
./src/com
./src/com/survey
./src/com/survey/controller
./src/com/survey/controller/OrganisationController.java
./src/com/survey/controller/LoginController.java
./src/com/survey/controller/DataSetController.java
./src/com/survey/controller/QuoteController.java
./src/com/survey/controller/ImportController.java
./src/com/survey/controller/UserController.java
./src/com/survey/controller/SurveyController.java
./src/com/survey/controller/UserImportController.java
./src/com/survey/controller/ContractorController.java
./src/com/survey/model
./src/com/survey/model/SurveyReport.java
./src/com/survey/model/Contractor.java
./src/com/survey/model/Organisation.java
./src/com/survey/model/User.java
./src/com/survey/model/Utility.java
./src/com/survey/model/QuotePhotograph.java
./src/com/survey/model/DataSet.java
./src/com/survey/model/Quote.java
./src/com/survey/config
./src/com/survey/config/StorageMonitoringScheduler.java
./src/com/survey/config/LoggingInitializer.java
./src/com/survey/config/QuotePhotoServlet.java
./src/com/survey/config/AuthFilter.java
./src/com/survey/service
./src/com/survey/service/StorageMonitoringService.java
./src/com/survey/service/SurveyReportService.java
./src/com/survey/service/ContractorService.java
./src/com/survey/service/UserService.java
./src/com/survey/service/OrganisationService.java
./src/com/survey/service/BaseDatabaseService.java
./src/com/survey/service/DataSetService.java
./src/com/survey/service/QuoteService.java
./src/com/survey/service/QuotePhotographService.java
./src/survey.properties
./src/META-INF
./src/META-INF/services
./db
./db/ntm_backup.sql
./web
./web/organisations.xhtml
./web/contractors.xhtml
./web/datasets.xhtml
./web/resources
./web/resources/css
./web/resources/css/style.css
./web/resources/js
./web/resources/js/clipboard.js
./web/resources/js/quoteClipboard.js
./web/WEB-INF
./web/WEB-INF/includes
./web/WEB-INF/includes/quoteForm.xhtml
./web/WEB-INF/includes/subPageFooter.xhtml
./web/WEB-INF/includes/surveyForm.xhtml
./web/WEB-INF/includes/surveyFooter.xhtml
./web/WEB-INF/includes/surveyTable.xhtml
./web/WEB-INF/includes/quoteTable.xhtml
./web/WEB-INF/includes/quotePhotoDialog.xhtml
./web/WEB-INF/lib
./web/WEB-INF/lib/primefaces-16.0.3.jar
./web/WEB-INF/lib/postgresql-42.7.15.jar
./web/WEB-INF/lib/jbcrypt-0.4.jar
./web/WEB-INF/beans.xml
./web/WEB-INF/faces-config.xml
./web/WEB-INF/web.xml
./web/users.xhtml
./web/index.xhtml
./web/import.xhtml
./web/quotes.xhtml
./web/login.xhtml
./README.txt
./.ant-targets-build.xml

