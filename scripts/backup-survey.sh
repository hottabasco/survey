#!/bin/bash
set -euo pipefail

BACKUP_DIR="${BACKUP_DIR:-/var/backups/survey}"
TOMEE_HOME="${CATALINA_HOME:-${TOMEE_HOME:-/opt/tomee}}"
DATE=$(date +%F_%H-%M)
mkdir -p "$BACKUP_DIR"

# 1. Purge expired or already-used password reset tokens (older than 24 hours)
psql -h 127.0.0.1 -U appuser -d ntm -v ON_ERROR_STOP=1 -c "
DELETE FROM public.password_reset_token
WHERE expires_at < NOW() - INTERVAL '24 hours'
   OR (used_at IS NOT NULL AND used_at < NOW() - INTERVAL '24 hours');
" >/dev/null

# 2. Check if database has changed since the last backup
DB_NEEDS_BACKUP=$(psql -h 127.0.0.1 -U appuser -d ntm -t -A -v ON_ERROR_STOP=1 -c "
SELECT CASE
    WHEN last_db_backup IS NULL OR last_db_modified > last_db_backup THEN 'yes'
    ELSE 'no'
END
FROM public.app_metadata
WHERE id = 1;
")

if [ "$DB_NEEDS_BACKUP" = "yes" ]; then
    # PostgreSQL compressed custom-format dump
    pg_dump -h 127.0.0.1 -U appuser -Fc ntm -f "$BACKUP_DIR/ntm_db_$DATE.dump"
    chmod 600 "$BACKUP_DIR/ntm_db_$DATE.dump"

    # Rotate database backups only if there are more than 3 dumps
    DUMP_COUNT=$(find "$BACKUP_DIR" -maxdepth 1 -type f -name 'ntm_db_*.dump' | wc -l)
    if [ "$DUMP_COUNT" -gt 3 ]; then
        ls -1t "$BACKUP_DIR"/ntm_db_*.dump | tail -n +4 | xargs -r rm -f
    fi

    # Record successful backup timestamp in app_metadata
    psql -h 127.0.0.1 -U appuser -d ntm -v ON_ERROR_STOP=1 -c "
    UPDATE public.app_metadata
    SET last_db_backup = CURRENT_TIMESTAMP
    WHERE id = 1;
    " >/dev/null
fi

# 3. Collect existing TomEE, environment, Nginx, and SSL paths
TOMEE_REL="${TOMEE_HOME#/}"
CANDIDATE_PATHS=(
    "$TOMEE_REL/conf"
    "$TOMEE_REL/webapps/survey.war"
    "etc/default/tomee"
    "etc/systemd/system/tomee.service.d"
    "etc/nginx/sites-available"
    "etc/letsencrypt"
)

EXISTING_PATHS=()
for path in "${CANDIDATE_PATHS[@]}"; do
    if [ -e "/$path" ]; then
        EXISTING_PATHS+=("$path")
    fi
done

if [ "${#EXISTING_PATHS[@]}" -gt 0 ]; then
    tar -czf "$BACKUP_DIR/survey_app_$DATE.tar.gz" -C / "${EXISTING_PATHS[@]}"
    chmod 600 "$BACKUP_DIR/survey_app_$DATE.tar.gz"

    APP_COUNT=$(find "$BACKUP_DIR" -maxdepth 1 -type f -name 'survey_app_*.tar.gz' | wc -l)
    if [ "$APP_COUNT" -gt 3 ]; then
        ls -1t "$BACKUP_DIR"/survey_app_*.tar.gz | tail -n +4 | xargs -r rm -f
    fi
fi

