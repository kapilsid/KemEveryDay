#!/bin/sh
# Run by Xcode before each build: compiles the shared Kotlin code and its images and text into the app.
set -e
if [ "$CONFIGURATION" = Release ] && [ "$ACTION" = install ]; then
  case "$ADMOB_APP_ID$ADMOB_INTERSTITIAL_ID" in
    *3940256099942544*) echo "error: Configuration/Release.xcconfig still has Google's test ad IDs"; exit 1 ;;
  esac
fi
# Xcode does not read the shell profile, so find Java where Android Studio keeps it.
if [ -z "$JAVA_HOME" ]; then
  if /usr/libexec/java_home -v 17+ >/dev/null 2>&1; then JAVA_HOME=$(/usr/libexec/java_home -v 17+)
  else JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home"; fi
  export JAVA_HOME
fi
cd "$SRCROOT/.."
./gradlew :shared:embedAndSignAppleFrameworkForXcode
