The 'Survey' application

The 'Survey' application manages Building Survey data, Contractors, Quotes and Application Users
For a more detailed description of application functionality, see docs/Functionality.txt

The application uses:
    a Postgresql v16.15 database in production
    a Postgresql v19    database in the development environment
    JDBC (PgJDBC) v42.7.15
The application build stack is Jakarta Faces 4, Primefaces v16.0.3 and Java jdk-25.0.5.1 (LTS)
The application is deployed to TomEE v10.2.0 in both development and production environments.
The application is built using ant v1.10.17, development is primarily from the command line with vi and ant
The Development environment exists on a local PC running Linux Mint 22.3, where Tomcat is configured to serve https directly.
The Production environment is an Oracle Cloud Instance, running Ubuntu 24 LTS, where Tomcat is proxied via ngx to deal with https and SSL certificates.
The Oracle Cloud Instance has DNS provided via duckdns.


The development build system is ant based, and provides the following targets, in addition to the 'normal ones':
  deploy-prod     provides a one step deploy to the production system, using key based ssh access to the Oracle Cloud Instance. 
  rollback-prod   if a deploy goes wrong, this revokes the most recent deploy and re-instates the provioud one.


The folder structure (as generated with 'listsrc') for development purposes is:
./docs/user_csv_spec.txt
./docs/Housekeeping.txt
./docs/Database.txt
./docs/Infrastructure.txt
./docs/Functionality.txt
./docs/Credentials.txt
./build.xml
./build.properties
./scripts/backup-survey.sh
./src/survey-dev.properties
./src/survey-prod.properties
./src/survey.properties.example
./src/com/survey/controller/OrganisationController.java
./src/com/survey/controller/LoginController.java
./src/com/survey/controller/DataSetController.java
./src/com/survey/controller/QuoteController.java
./src/com/survey/controller/ChangePasswordController.java
./src/com/survey/controller/ImportController.java
./src/com/survey/controller/PasswordResetController.java
./src/com/survey/controller/UserController.java
./src/com/survey/controller/RequestAccountController.java
./src/com/survey/controller/SurveyController.java
./src/com/survey/controller/StorageMonitoringController.java
./src/com/survey/controller/UserImportController.java
./src/com/survey/controller/ContractorController.java
./src/com/survey/model/StorageLogEntry.java
./src/com/survey/model/SurveyReport.java
./src/com/survey/model/Contractor.java
./src/com/survey/model/Organisation.java
./src/com/survey/model/User.java
./src/com/survey/model/Utility.java
./src/com/survey/model/QuotePhotograph.java
./src/com/survey/model/DataSet.java
./src/com/survey/model/Quote.java
./src/com/survey/config/StorageMonitoringScheduler.java
./src/com/survey/config/LoggingInitializer.java
./src/com/survey/config/QuotePhotoServlet.java
./src/com/survey/config/AuthFilter.java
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
./db/ntm_backup.sql
./db/full_dump.sql
./web/organisations.xhtml
./web/contractors.xhtml
./web/datasets.xhtml
./web/resources/css/style.css
./web/resources/js/clipboard.js
./web/resources/js/quoteClipboard.js
./web/WEB-INF/includes/quoteForm.xhtml
./web/WEB-INF/includes/subPageFooter.xhtml
./web/WEB-INF/includes/surveyForm.xhtml
./web/WEB-INF/includes/surveyFooter.xhtml
./web/WEB-INF/includes/surveyTable.xhtml
./web/WEB-INF/includes/quoteTable.xhtml
./web/WEB-INF/includes/quotePhotoDialog.xhtml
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
./web/request-account.xhtml
./web/login.xhtml
./README.txt
./.ant-targets-build.xml

The 'survey' application has a bug: When using the quotes CRUD functionality, and editing a quote from the second or subsequent page of quotes, after saving changes to the quote, the list of quotes returns to teh first page. I need the applications quote listing to stay on the page it was at whne teh quote to be edited was chosen

