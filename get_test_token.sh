#!/bin/bash

if [ -f "/tmp/share/public_key.pem" ]; then
    mv /tmp/share/public_key.pem ./
fi

STATE_FILE="$HOME/.token_env"
if [ -f ${STATE_FILE} ]; then
    source ${STATE_FILE}
fi

if [ -z "$TOPOSOID_API_TOKEN" ]; then
    TOPOSOID_API_TOKEN=`openssl rand -base64 32`
    ENCRYPTED_B64=$(echo -n ossuser${TOPOSOID_API_TOKEN} | \
    openssl pkeyutl -encrypt \
        -inkey public_key.pem -pubin \
        -pkeyopt rsa_padding_mode:oaep \
        -pkeyopt rsa_oaep_md:sha256 \
        -pkeyopt rsa_mgf1_md:sha256 | \
    openssl base64 -A)

    # 通信エラー時は標準エラー出力を出しつつスクリプトを終了
    if ! body=$(curl -s -X POST -H "Content-Type: application/json" -H 'X_TOPOSOID_TRANSVERSAL_STATE: {"userId":"ossuser", "username":"guest", "roleId":0, "csrfToken":"'${ENCRYPTED_B64}'"}' -d '{"identifier":"ossuser", "key":"TOPOSOID_API_TOKEN", "value":""}' http://data-accessor-redis-web:9015/getData ); then
        echo "Token issuance failed." >&2
        exit 1
    fi

    if printf '%s' "$body" | grep -qF -- ${TOPOSOID_API_TOKEN}; then
        echo 'export TOPOSOID_API_TOKEN='${TOPOSOID_API_TOKEN} >> $STATE_FILE        
        echo -n ${TOPOSOID_API_TOKEN}
    else
        echo "Token issuance failed."
    fi
else
    echo -n $TOPOSOID_API_TOKEN
fi