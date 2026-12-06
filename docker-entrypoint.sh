#!/bin/sh
set -eu
mkdir -p /app/data
chown -R app:app /app/data
exec runuser --user app -- java -jar /app/app.jar
