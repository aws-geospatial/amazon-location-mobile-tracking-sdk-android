#!/usr/bin/env bash
# Copyright Amazon.com, Inc. or its affiliates. All Rights Reserved.
# SPDX-License-Identifier: Apache-2.0
#
# Runs the e2e tests in e2e/, a consumer Android project that depends on the
# tracking SDK the way an app does, as instrumented tests on a connected device or
# emulator, against the live service.
#
# Usage: scripts/run-e2e.sh [version] [gradle options...]
#   version is "local" (default) to test the library in this checkout,
#   "latest" to test the newest release on Maven Central, or a released
#   version such as 1.0.1.
#
# Needs IDENTITY_POOL_ID and TRACKER_NAME, and an emulator that `adb devices`
# lists: the script sets the emulator's location, and the test checks that the
# tracker received it. Test reports are written to
# e2e/app/build/reports/androidTests/connected.

set -euo pipefail

REPO_ROOT="$(cd "$(dirname "$0")/.." && pwd)"
VERSION="${1:-local}"
shift || true

case "$VERSION" in
  local)
    SDK_VERSION=""
    echo "Testing the tracking SDK in this checkout"
    ;;
  latest)
    SDK_VERSION="$(curl -fsS https://repo1.maven.org/maven2/software/amazon/location/tracking/maven-metadata.xml |
      sed -n 's#.*<release>\(.*\)</release>.*#\1#p')"
    echo "Testing the latest release on Maven Central, $SDK_VERSION"
    ;;
  *)
    SDK_VERSION="$VERSION"
    echo "Testing release $SDK_VERSION from Maven Central"
    ;;
esac

# Downtown Austin, TX. Each run moves the emulator here, so the uploaded
# position is known.
LATITUDE=30.2672
LONGITUDE=-97.7431
# Replace the emulator's GPS provider with a test provider and keep feeding it
# this location once a second while the tests run, so the fused location
# provider the SDK reads always has a fresh fix.
adb shell appops set com.android.shell android:mock_location allow
adb shell cmd location providers add-test-provider gps
adb shell cmd location providers set-test-provider-enabled gps true
(while true; do
  adb shell cmd location providers set-test-provider-location gps --location "$LATITUDE,$LONGITUDE" >/dev/null 2>&1
  sleep 1
done) &
FEED_PID=$!
trap 'kill "$FEED_PID" 2>/dev/null || true; adb shell cmd location providers remove-test-provider gps >/dev/null 2>&1 || true' EXIT
sleep 2

# Pass the test values as Gradle project properties through the environment,
# so they never appear on a command line.
cd "$REPO_ROOT"
env \
  "ORG_GRADLE_PROJECT_android.testInstrumentationRunnerArguments.EXPECTED_LATITUDE=$LATITUDE" \
  "ORG_GRADLE_PROJECT_android.testInstrumentationRunnerArguments.EXPECTED_LONGITUDE=$LONGITUDE" \
  "ORG_GRADLE_PROJECT_android.testInstrumentationRunnerArguments.IDENTITY_POOL_ID=${IDENTITY_POOL_ID:-}" \
  "ORG_GRADLE_PROJECT_android.testInstrumentationRunnerArguments.TRACKER_NAME=${TRACKER_NAME:-}" \
  ./gradlew --no-daemon -p e2e :app:connectedDebugAndroidTest -PtrackingSdkVersion="$SDK_VERSION" "$@"
