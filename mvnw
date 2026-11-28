#!/usr/bin/env sh
set -eu
MAVEN_VERSION="${MAVEN_VERSION:-3.9.11}"
if command -v mvn >/dev/null 2>&1; then exec mvn "$@"; fi
BASE="${HOME}/.m2/wrapper/dists/apache-maven-${MAVEN_VERSION}"
BIN="${BASE}/apache-maven-${MAVEN_VERSION}/bin/mvn"
if [ ! -x "$BIN" ]; then
  mkdir -p "$BASE"
  ARCHIVE="${BASE}/apache-maven-${MAVEN_VERSION}-bin.tar.gz"
  URL="https://archive.apache.org/dist/maven/maven-3/${MAVEN_VERSION}/binaries/apache-maven-${MAVEN_VERSION}-bin.tar.gz"
  echo "Downloading Apache Maven ${MAVEN_VERSION} from ${URL}"
  if command -v curl >/dev/null 2>&1; then curl -fsSL "$URL" -o "$ARCHIVE"; else wget -q "$URL" -O "$ARCHIVE"; fi
  tar -xzf "$ARCHIVE" -C "$BASE"
  rm -f "$ARCHIVE"
fi
exec "$BIN" "$@"
