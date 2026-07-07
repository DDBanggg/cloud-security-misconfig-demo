#!/bin/sh
set -eu

mc alias set local http://minio:9000 "$MINIO_ROOT_USER" "$MINIO_ROOT_PASSWORD"
mc mb --ignore-existing local/porttrack-submissions
mc anonymous set download local/porttrack-submissions
mc cp /bootstrap/demo/student-portfolio-report.txt local/porttrack-submissions/demo/student-portfolio-report.txt

echo "Public bucket porttrack-submissions is ready."
