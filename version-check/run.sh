#!/usr/bin/env bash
# DOES AN APP ON OTHER VERSIONS RUN WITH THIS LIBRARY?
#
# An app chooses its own versions of Kotlin, kotlinx-datetime, kotlinx-coroutines and Compose Multiplatform. This builds a
# small app with the library on the versions it is built with, and again on the newest ones Maven Central has today, and each time
#   1. compiles the app and runs its tests, on the JVM and on the iPhone simulator;
#   2. looks up everything the library calls in what that app runs with: links.mjs for Android, the linker for iPhone.
#
#   version-check/run.sh                      the library in this folder, built here
#   version-check/run.sh 0.15.13              a published version
#   version-check/run.sh "" built newest …    only these: built, newest, or a line of versions ("datetime=0.8.0 kotlin=2.3.21")
#
# Needs a Mac with Xcode, JDK 17, the Android SDK (ANDROID_HOME) and node. GRAINE_SIMULATOR: the simulator to use, by its id.
# Results: build/results/.
set -uo pipefail
here="$(cd "$(dirname "$0")" && pwd)"; kmp="$(dirname "$here")"
version="${1:-}"; shift || true
sets=("$@"); [ ${#sets[@]} -gt 0 ] || sets=(built newest)
results="$here/build/results"; rm -rf "$results"; mkdir -p "$results"
android="$(ls -d "${ANDROID_HOME:?set ANDROID_HOME}"/platforms/android-*/android.jar | sort -V | tail -1)"

newest() { # the newest stable version Maven Central has
  curl -fsS "https://repo1.maven.org/maven2/$1/maven-metadata.xml" | grep -o '<version>[0-9][0-9.]*</version>' | sed 's/<[^>]*>//g' | sort -V | tail -1
}

if [ -n "$version" ]; then
  library=("-Pgraine.version=$version")
else
  # Beside the Android SDK's own sources, that one is built too; anywhere else Gradle takes the published one.
  native=""; [ -d "$kmp/../android/graine-inapp" ] && native=":android:graine-inapp:bundleReleaseAar"
  (cd "$kmp" && ./gradlew --console=plain :inapp-kmp:bundleReleaseAar :inapp-kmp-compose:bundleReleaseAar $native \
    :inapp-kmp:compileKotlinIosSimulatorArm64 :inapp-kmp-compose:compileKotlinIosSimulatorArm64) > "$results/library.log" 2>&1 \
    || { echo "The library does not build: $results/library.log"; exit 1; }
  mkdir -p "$here/build/library"
  for aar in "$kmp"/inapp-kmp/build/outputs/aar/inapp-kmp-release.aar "$kmp"/inapp-kmp-compose/build/outputs/aar/inapp-kmp-compose-release.aar \
    "$kmp"/../android/graine-inapp/build/outputs/aar/graine-inapp-release.aar; do
    [ -f "$aar" ] && unzip -p "$aar" classes.jar > "$here/build/library/$(basename "$aar" -release.aar).jar"
  done
  library=("-Pgraine.built=$kmp")
fi
# The iOS SDK, for the test binary to link.
ios="$(bash "$kmp/scripts/ios-test-library.sh" 2> "$results/ios-library.log")" || { echo "The iOS SDK does not build: $results/ios-library.log"; exit 1; }

failed=0
for set in "${sets[@]}"; do
  case "$set" in
    built) versions="" ;;
    newest)
      versions="kotlin=$(newest org/jetbrains/kotlin/kotlin-stdlib) datetime=$(newest org/jetbrains/kotlinx/kotlinx-datetime)"
      versions="$versions coroutines=$(newest org/jetbrains/kotlinx/kotlinx-coroutines-core) compose=$(newest org/jetbrains/compose/runtime/runtime)" ;;
    *) versions="$set" ;;
  esac
  name="$(echo "$set" | tr ' =' '-_')"
  properties=(); for v in $versions; do properties+=("-P$v"); done
  echo "== ${versions:-the versions the library is built with}"
  rm -rf "$here/build/test-results" "$here/build/classpath.txt"
  "$kmp/gradlew" -p "$here" --console=plain --continue "${library[@]}" ${properties[@]+"${properties[@]}"} "-Pgraine.iosTestLinkerOpts=$ios" \
    ${GRAINE_SIMULATOR:+"-Pgraine.simulator=$GRAINE_SIMULATOR"} testDebugUnitTest iosSimulatorArm64Test > "$results/$name.log" 2>&1 || failed=1
  node -e '
    const fs = require("fs"), path = require("path");
    for (const [side, dir] of [["Android", "testDebugUnitTest"], ["iPhone", "iosSimulatorArm64Test"]]) {
      const at = path.join(process.argv[1], dir), files = fs.existsSync(at) ? fs.readdirSync(at).filter((f) => f.endsWith(".xml")) : [];
      let tests = 0, bad = 0;
      for (const f of files) { const [, t] = /<testsuite\b[^>]* tests="(\d+)"/.exec(fs.readFileSync(path.join(at, f), "utf8")) ?? [0, 0], text = fs.readFileSync(path.join(at, f), "utf8"); tests += +t; bad += (text.match(/<failure\b/g) ?? []).length; }
      console.log("   " + side + ": " + (tests ? tests - bad + " of " + tests + " tests pass" : "DID NOT RUN"));
      if (!tests || bad) process.exitCode = 1;
    }' "$here/build/test-results" || failed=1
  if [ -f "$here/build/classpath.txt" ]; then
    mv "$here/build/classpath.txt" "$results/$name.classpath"; mv "$here/build/classpath.txt.library" "$results/$name.classpath.library"
    [ "$set" = built ] && built="$results/$name.classpath"
    if [ -n "${built:-}" ] && [ "$set" != built ]; then
      own=(); while IFS= read -r jar || [ -n "$jar" ]; do own+=("$jar"); done < "$results/$name.classpath.library"
      echo -n "   Android, looked up: "; node "$here/links.mjs" --android "$android" --built-with "$built" --app "$results/$name.classpath" "${own[@]}" || failed=1
    fi
  fi
done
[ "$failed" = 0 ] && echo "The library runs on all of them." || echo "NOT ALL OF THEM: see $results"
exit "$failed"
