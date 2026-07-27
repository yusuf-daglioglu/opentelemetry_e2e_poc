#!/bin/bash

if [[ "$OSTYPE" == "msys" || "$OSTYPE" == "cygwin" || "$(uname -s)" == MINGW* ]]; then
    IS_WINDOWS=1
else
    IS_WINDOWS=0
fi

if [ "$IS_WINDOWS" -eq 1 ]; then

    echo "killing otel-collectors 1 and 2..."

    MSYS_NO_PATHCONV=1 taskkill /F /IM otelcol-contrib.exe 2>/dev/null || true

    echo "killing java app 1..."

    powershell -NoProfile -Command \
               '$p=(Get-NetTCPConnection -LocalPort 8080 -ErrorAction SilentlyContinue).OwningProcess; if($p){Stop-Process -Id $p -Force}'

    echo "killing java app 2..."

    powershell -NoProfile -Command \
               '$p=(Get-NetTCPConnection -LocalPort 8081 -ErrorAction SilentlyContinue).OwningProcess; if($p){Stop-Process -Id $p -Force}'

else

    echo "killing otel-collectors 1 and 2..."
    
    pkill -f otelcol-contrib 2>/dev/null || true
    
    echo "killing java app 2..."

    for port in 8080 8081; do

        pids=$(lsof -t -i:$port 2>/dev/null)

        if [ -n "$pids" ]; then
            kill -9 $pids 2>/dev/null || true
        fi
    done
fi

echo "All services killed"