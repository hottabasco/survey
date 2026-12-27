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
./src/com/survey/config/QuotePhotoServlet.java
./src/com/survey/config/AuthFilter.java
./src/com/survey/config/LoggingInitializer.java
./src/com/survey/config/StorageMonitoringScheduler.java
./src/com/survey/service/SurveyReportService.java
./src/com/survey/service/DataSetService.java
./src/com/survey/service/EmailService.java
./src/com/survey/service/UserService.java
./src/com/survey/service/StorageMonitoringService.java
./src/com/survey/service/QuoteService.java
./src/com/survey/service/QuotePhotographService.java
./src/com/survey/service/BaseDatabaseService.java
./src/com/survey/service/ContractorService.java
./src/com/survey/service/OrganisationService.java
./src/com/survey/controller/PasswordResetController.java
./src/com/survey/controller/ChangePasswordController.java
./src/com/survey/controller/UserController.java
./src/com/survey/controller/RequestAccountController.java
./src/com/survey/controller/DataSetController.java
./src/com/survey/controller/UserImportController.java
./src/com/survey/controller/TableColumnWidthHelper.java
./src/com/survey/controller/OrganisationController.java
./src/com/survey/controller/LoginController.java
./src/com/survey/controller/ContractorController.java
./src/com/survey/controller/ImportController.java
./src/com/survey/controller/QuoteController.java
./src/com/survey/controller/StorageMonitoringController.java
./src/com/survey/controller/SurveyController.java
./src/com/survey/model/Contractor.java
./src/com/survey/model/Quote.java
./src/com/survey/model/QuotePhotograph.java
./src/com/survey/model/DataSet.java
./src/com/survey/model/Organisation.java
./src/com/survey/model/StorageLogEntry.java
./src/com/survey/model/SurveyReport.java
./src/com/survey/model/User.java
./src/com/survey/model/Utility.java
./src/survey-dev.properties
./src/survey.properties.example
./src/survey-prod.properties
./scripts/backup-survey.sh
./.gitignore
./docs/Housekeeping.txt
./docs/Infrastructure.txt
./docs/Database.txt
./docs/user_csv_spec.txt
./docs/Credentials.txt
./docs/Functionality.txt
./db/ntm_backup.sql
./build.properties
./README.txt
./web/quotes.xhtml
./web/index.xhtml
./web/contractors.xhtml
./web/resources
./web/resources/js
./web/resources/js/quoteClipboard.js
./web/resources/js/clipboard.js
./web/resources/css
./web/resources/css/style.css
./web/login.xhtml
./web/import.xhtml
./web/users.xhtml
./web/storage.xhtml
./web/WEB-INF
./web/WEB-INF/lib
./web/WEB-INF/lib/postgresql-42.7.15.jar
./web/WEB-INF/lib/jbcrypt-0.4.jar
./web/WEB-INF/lib/primefaces-16.0.3.jar
./web/WEB-INF/lib/angus-mail-2.0.3.jar
./web/WEB-INF/web.xml
./web/WEB-INF/faces-config.xml
./web/WEB-INF/beans.xml
./web/WEB-INF/includes
./web/WEB-INF/includes/quotePhotoDialog.xhtml
./web/WEB-INF/includes/quoteTable.xhtml
./web/WEB-INF/includes/quoteForm.xhtml
./web/WEB-INF/includes/surveyForm.xhtml
./web/WEB-INF/includes/surveyTable.xhtml
./web/WEB-INF/includes/subPageFooter.xhtml
./web/WEB-INF/includes/surveyFooter.xhtml
./web/reset-password.xhtml
./web/datasets.xhtml
./web/organisations.xhtml
./web/request-account.xhtml
./.ant-targets-build.xml
./build.xml
