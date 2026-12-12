#!/usr/bin/env bash
set -euo pipefail

repo=${1:-/workspace/drive-home-ac8227l}
tools=${DRIVEHOME_CLOUD_TOOLS:-/workspace/drivehome-cloud-tools}
infra_commit=f17999182fe11b2c7e97804aa4f7db4e01df3bfc
infra_ref=refs/heads/infra/codex-cloud-20261212

# Fetch objects only. Keep HEAD, the index, local branches and files intact.
if ! git -C "$repo" cat-file -e "$infra_commit^{commit}" 2>/dev/null; then
  git -C "$repo" fetch --no-tags --no-write-fetch-head --refmap= origin "$infra_ref"
fi

scratch=$(mktemp -d)
trap 'rm -rf -- "$scratch"' EXIT
git -C "$repo" archive "$infra_commit" -- infra/cloud/install.sh gradlew gradle/wrapper |
  tar -x -C "$scratch"

# A provisioned environment can reuse its verified tools and local proxy setup.
if [[ -r $tools/env.sh ]] && (
  set +u
  source "$tools/env.sh"
  [[ -x ${JAVA_HOME:-}/bin/javac &&
     -r ${ANDROID_HOME:-}/platforms/android-34/android.jar &&
     -x ${ANDROID_HOME:-}/build-tools/34.0.0/aapt2 &&
     -d ${ANDROID_USER_HOME:-} &&
     -r ${GRADLE_USER_HOME:-}/gradle.properties &&
     -r ${GRADLE_USER_HOME:-}/init.d/drivehome-cloud.gradle ]] &&
  "$JAVA_HOME/bin/java" -version 2>&1 | grep -q 'version "17\.' &&
  compgen -G "$GRADLE_USER_HOME/wrapper/dists/gradle-8.4-bin/*/gradle-8.4-bin.zip.ok" >/dev/null
); then
  echo "Drive Home Cloud: se reutilizan las herramientas y cachés de $tools."
  exit 0
fi

# The pinned installer resolves its own Gradle Wrapper relative to this directory.
export DRIVEHOME_CLOUD_TOOLS="$tools"
bash "$scratch/infra/cloud/install.sh"
