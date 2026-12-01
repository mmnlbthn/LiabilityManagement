#!/bin/sh
cd "$(dirname "$0")"
mkdir -p out
javac -encoding UTF-8 -d out src/enums/*.java src/model/*.java src/service/*.java src/app/*.java || exit 1
java -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -cp out app.PaymentSystemApp
