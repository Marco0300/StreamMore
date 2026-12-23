#!/usr/bin/env bash
# Runs one small Robolectric test so that its large android-all jar is downloaded before the
# full suite needs it. Maven Central sometimes answers 429 to GitHub's runners; those
# failures are retried with a growing wait. Anything else fails straight away.
#
# usage: fetch-test-library.sh <gradle project dir> [more gradle tasks]
set -uo pipefail
cd "$1"
shift
log="$(mktemp)"
waits=(30 60 120 240)
for attempt in 0 1 2 3 4; do
  if ./gradlew testDebugUnitTest --tests '*NotReleasedTest*' "$@" --no-daemon 2>&1 | tee "$log"; then
    exit 0
  fi
  if ! grep -qE 'Failed to fetch maven artifact|response code: (429|5[0-9][0-9])|status code (429|5[0-9][0-9])|Could not (GET|HEAD|download)|timed out|Connection reset' "$log"; then
    echo 'This is not a download problem, so it is not retried.'
    exit 1
  fi
  if [ "$attempt" -lt "${#waits[@]}" ]; then
    echo "::warning::A build library could not be downloaded. Trying again in ${waits[$attempt]} s."
    sleep "${waits[$attempt]}"
  fi
done
echo '::error::A build library could still not be downloaded after 5 tries.'
exit 1
