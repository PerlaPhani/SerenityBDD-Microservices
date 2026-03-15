#!/bin/sh
# Maven Wrapper script - downloads and runs Maven if not installed locally
# Licensed to the Apache Software Foundation (ASF)

set -e

# Determine the project base directory
if [ -z "$MAVEN_PROJECTBASEDIR" ]; then
  MAVEN_PROJECTBASEDIR=$(cd "$(dirname "$0")" && pwd)
  export MAVEN_PROJECTBASEDIR
fi

WRAPPER_PROPERTIES="$MAVEN_PROJECTBASEDIR/.mvn/wrapper/maven-wrapper.properties"
WRAPPER_JAR="$MAVEN_PROJECTBASEDIR/.mvn/wrapper/maven-wrapper.jar"
MAVEN_HOME="$HOME/.m2/wrapper"

# Read distribution URL from properties
if [ -f "$WRAPPER_PROPERTIES" ]; then
  DIST_URL=$(grep 'distributionUrl' "$WRAPPER_PROPERTIES" | cut -d'=' -f2- | tr -d '[:space:]')
  WRAPPER_URL=$(grep 'wrapperUrl' "$WRAPPER_PROPERTIES" | cut -d'=' -f2- | tr -d '[:space:]')
fi

DIST_URL=${DIST_URL:-"https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/3.9.9/apache-maven-3.9.9-bin.zip"}

# Extract version from URL
MAVEN_VERSION=$(echo "$DIST_URL" | sed 's|.*/apache-maven-\([0-9.]*\)-bin\.zip|\1|')
MAVEN_INSTALL="$MAVEN_HOME/dists/apache-maven-$MAVEN_VERSION"

# Download and extract Maven if needed
if [ ! -d "$MAVEN_INSTALL" ]; then
  echo "Downloading Maven $MAVEN_VERSION..."
  mkdir -p "$MAVEN_HOME/dists"
  TMPFILE=$(mktemp /tmp/maven-wrapper.XXXXXX.zip)

  if command -v curl > /dev/null 2>&1; then
    curl -fsSL -o "$TMPFILE" "$DIST_URL"
  elif command -v wget > /dev/null 2>&1; then
    wget -q -O "$TMPFILE" "$DIST_URL"
  else
    echo "Error: curl or wget required to download Maven" >&2
    exit 1
  fi

  unzip -q -d "$MAVEN_HOME/dists" "$TMPFILE"
  rm -f "$TMPFILE"
  echo "Maven $MAVEN_VERSION installed."
fi

# Run Maven
exec "$MAVEN_INSTALL/bin/mvn" "$@"
