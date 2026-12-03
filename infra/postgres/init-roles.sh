#!/bin/sh

(
    set -eu

    create_login() {
        role="$1"
        password="$(cat "$2")"
        if [ -z "$password" ]; then
            printf 'Missing password for %s\n' "$role" >&2
            exit 1
        fi
        printf '%s\n%s\n' "$password" "$password" |
            createuser --username "$POSTGRES_USER" --no-password \
                --no-superuser --no-createdb --no-createrole --no-replication \
                --login --pwprompt "$role"
    }

    create_login flowengine_migrator /run/secrets/postgres_migrator_password
    create_login flowengine_app /run/secrets/postgres_app_password
    createdb --username "$POSTGRES_USER" --no-password --maintenance-db postgres \
        --owner flowengine_migrator flowengine
)
