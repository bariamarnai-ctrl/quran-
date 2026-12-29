#!/usr/bin/env bash
set -euo pipefail

# AL-QURAN DIGITAL — Safe Local Release Build Script
# Never hardcode keystore passwords or private keys in this script or in git.
#
# Usage:
#   export KEYSTORE_PATH="/secure/path/to/my-upload-key.jks"
#   export STORE_PASSWORD="..."
#   export KEY_PASSWORD="..."
#   ./distribution/scripts/build-release.sh

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"
cd "$ROOT_DIR"

if [[ -z "${KEYSTORE_PATH:-}" || -z "${STORE_PASSWORD:-}" || -z "${KEY_PASSWORD:-}" ]]; then
  echo "ERROR: KEYSTORE_PATH, STORE_PASSWORD, and KEY_PASSWORD must be set in your environment." >&2
  echo "See distribution/RELEASE_AND_HOSTING_GUIDE.md (Steps 3–4)." >&2
  exit 1
fi

if [[ ! -f "$KEYSTORE_PATH" ]]; then
  echo "ERROR: Keystore file not found at KEYSTORE_PATH=$KEYSTORE_PATH" >&2
  exit 1
fi

VERSION_NAME="$(grep -E 'versionName\s*=' app/build.gradle.kts | head -n1 | sed -E 's/.*"([^"]+)".*/\1/')"
VERSION_CODE="$(grep -E 'versionCode\s*=' app/build.gradle.kts | head -n1 | sed -E 's/.*=\s*([0-9]+).*/\1/')"

echo "Building AL-QURAN DIGITAL v${VERSION_NAME} (versionCode ${VERSION_CODE})..."

./gradlew :app:testDebugUnitTest :app:assembleRelease :app:bundleRelease

OUT_DIR="release-outputs/v${VERSION_NAME}"
mkdir -p "$OUT_DIR"

APK_SRC="app/build/outputs/apk/release/app-release.apk"
AAB_SRC="app/build/outputs/bundle/release/app-release.aab"
APK_DST="${OUT_DIR}/al-quran-digital-v${VERSION_NAME}.apk"
AAB_DST="${OUT_DIR}/al-quran-digital-v${VERSION_NAME}.aab"

cp "$APK_SRC" "$APK_DST"
cp "$AAB_SRC" "$AAB_DST"

echo ""
echo "=== Signed Release Artifacts ==="
ls -lh "$APK_DST" "$AAB_DST"

echo ""
echo "=== SHA-256 Checksums ==="
sha256sum "$APK_DST" "$AAB_DST"

if command -v apksigner >/dev/null 2>&1; then
  echo ""
  echo "=== APK Signature Verification ==="
  apksigner verify --print-certs "$APK_DST"
fi

if command -v jarsigner >/dev/null 2>&1; then
  echo ""
  echo "=== AAB Signature Verification ==="
  jarsigner -verify "$AAB_DST" | tail -n 5
fi

echo ""
echo "Next steps:"
echo "1. Upload ${APK_DST} to GitHub Releases (tag v${VERSION_NAME})."
echo "2. Keep ${AAB_DST} safely backed up for future Google Play submission."
echo "3. Update website/public/config.js with the real GitHub URL, file size, date, and SHA-256."
echo "4. Deploy ONLY website/public via: firebase deploy --only hosting"
