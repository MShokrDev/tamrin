#!/usr/bin/env bash
set -euo pipefail
export JAVA_HOME=/tmp/jdk-17.0.13+11
export PATH=$JAVA_HOME/bin:$PATH
PROJ=$HOME/gymapp
PLATFORM=$HOME/android-sdk/platforms/android-34/android.jar
CP="$(cat $PROJ/testlibs/cp.txt)"
rm -rf "$PROJ/build/testclasses"; mkdir -p "$PROJ/build/testclasses"
find "$PROJ/app/src/test/java" -name '*.java' > "$PROJ/build/testsources.txt"
javac -nowarn -encoding UTF-8 -source 8 -target 8 \
  -classpath "$CP:$PROJ/build/classes:$PLATFORM" \
  -d "$PROJ/build/testclasses" @"$PROJ/build/testsources.txt" 2>&1 | grep -v 'bootstrap\|source value 8\|target value 8\|^Note' || true
java -Xmx1500m \
  -Drobolectric.graphicsMode=NATIVE \
  -Drobolectric.logging=stdout \
  -Drobolectric.offline=false \
   \
  -cp "$PROJ/build/testclasses:$PROJ/build/classes:$PROJ/testres:$PLATFORM:$CP" \
  org.junit.runner.JUnitCore "$@" 2>&1 | tail -${TAIL:-60}
