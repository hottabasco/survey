The 'Survey' application

The 'Survey' application manages Building Survey data, Contractors, Quotes and Application users and implements the following functionality: 
1. User Login, requires user select an Organisation, Account Name and Password,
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
      The application itself automatically runs monitoring each day at 2:00am, and logs the results of each monitoring run to a database table, system_storage_log, 
      so that you can query disk space usage using SQL, and you can do that for the Oracle Cloud Instance from the local machine.
13. Self service password reset, accessible from the user login screen.
   Uses email-based reset, users enter their Organisation and Account Name and receives a time-limited, single-use reset link/token via email. 
   Using an Email-based reset token, using Gmail SMTP hostname https://gmail.com with STARTTLS in the production environment and Mailpit in the development environment
   The Java code uses standard Jakarta Mail SMTP in both environments.

The application uses:
    a Postgresql v16.15 database in production
    a Postgresql v19    database in the development environment
    JDBC (PgJDBC) v42.7.15
The application build stack is Jakarta Faces 4, Primefaces v16.0.3 and Java jdk-25.0.5.1 (LTS)
The application is deployed to TomEE v10.2.0 in both development and production environments.
The application is built using ant v1.10.17, all development is from the command line rather than using an IDE.
The Development environment exists on a local PC running Linux Mint 22.3, where Tomcat is configured to serve https directly.
The Production environment is an Oracle Cloud Instance, running Ubuntu 24 LTS, where Tomcat is proxied via ngx to deal with https and SSL certificates.
The Oracle Cloud Instance has DNS provided via duckdns.

The folder structure for development purposes is:
./docs/user_csv_spec.txt
./docs/Housekeeping.txt
./docs/Database.txt
./docs/Infrastructure.txt
./docs/Credentials.txt
./build.xml
./sql
./sql/full_dump.sql
./build.properties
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
./src/com/survey/controller/PasswordResetController.java
./src/com/survey/controller/UserController.java
./src/com/survey/controller/SurveyController.java
./src/com/survey/controller/StorageMonitoringController.java
./src/com/survey/controller/UserImportController.java
./src/com/survey/controller/ContractorController.java
./src/com/survey/model
./src/com/survey/model/StorageLogEntry.java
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
./src/com/survey/service/EmailService.java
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
./web/WEB-INF/lib/jakarta.mail-api-2.1.3.jar
./web/WEB-INF/lib/angus-mail-2.0.3.jar
./web/WEB-INF/lib/postgresql-42.7.15.jar
./web/WEB-INF/lib/jbcrypt-0.4.jar
./web/WEB-INF/beans.xml
./web/WEB-INF/faces-config.xml
./web/WEB-INF/web.xml
./web/users.xhtml
./web/index.xhtml
./web/reset-password.xhtml
./web/import.xhtml
./web/storage.xhtml
./web/quotes.xhtml
./web/login.xhtml
./README.txt


