#!/bin/sh

(
    set -eu

    create_login() {
        role="$1"
        password="$2"
        if [ -z "$password" ]; then
            printf 'Missing password for %s\n' "$role" >&2
            exit 1
        fi
        printf '%s\n%s\n' "$password" "$password" |
            createuser --username "$POSTGRES_USER" --no-password \
                --no-superuser --no-createdb --no-createrole --no-replication \
                --login --pwprompt "$role"
    }

    create_login flowengine_migrator "$FLOWENGINE_MIGRATOR_PASSWORD"
    create_login flowengine_app "$FLOWENGINE_APP_PASSWORD"
    createdb --username "$POSTGRES_USER" --no-password --maintenance-db postgres \
        --owner flowengine_migrator flowengine
)
