#!/bin/sh
# Runs INSIDE the ZAP container (started by the DAST stage).
# Reads the JWT saved by prep.mts and makes ZAP send it as the login cookie on every request,
# so the API scan can reach protected endpoints instead of getting 401 everywhere.
T=$(cat /var/jenkins_home/workspace/NP-EquipSync/tests/dast/token.txt)

# zap-api-scan.py reads /v3/api-docs, then tests every endpoint listed in it.
# -O makes ZAP use this host for the requests; reports go to /zap/wrk (the report volume).
# Add -S after zap-api-scan.py to skip the active attacks if the scan takes too long.
zap-api-scan.py -t http://127.0.0.1:8081/v3/api-docs -f openapi -O http://127.0.0.1:8081 \
  -r zap-api.html -J zap-api.json \
  -z "-config connection.timeoutInSecs=120 -config replacer.full_list(0).description=auth -config replacer.full_list(0).enabled=true -config replacer.full_list(0).matchtype=REQ_HEADER -config replacer.full_list(0).matchstr=Cookie -config replacer.full_list(0).regex=false -config replacer.full_list(0).replacement=equipsync_cookie=$T"


  # Line endings. On Windows, make sure zap-api.sh is saved with LF, not CRLF (VS Code: click CRLF at the bottom right and choose LF). 
  # CRLF breaks shell scripts. To prevent it, add a .gitattributes at the repo root:
  # *.sh text eol=lf