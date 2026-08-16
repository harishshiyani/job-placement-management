#!/bin/sh
# Maven wrapper runner
MAVEN_HOME="/home/oc/.m2/wrapper/dists/apache-maven-3.9.16/56ba1f9f"
if [ -d "$MAVEN_HOME" ]; then
    exec "$MAVEN_HOME/bin/mvn" "$@"
else
    exec mvn "$@"
fi
