#!/usr/bin/env bash
set -euo pipefail

# AL-QURAN DIGITAL — Safe Upload Keystore Generator (Zero Android Studio Needed)
# Powered by IQRAFUL | Developer: MD Arif Bin Younus
#
# Run this safely on your own computer, Google Cloud Shell (https://shell.cloud.google.com),
# or a private terminal. NEVER run this in a shared/public place and NEVER commit the output!

if ! command -v keytool >/dev/null 2>&1; then
  echo "ERROR: 'keytool' (Java JDK) খুঁজে পাওয়া যায়নি।" >&2
  echo "সহজ সমাধান: https://shell.cloud.google.com খুলুন — সেখানে keytool আগে থেকেই ইনস্টল করা থাকে।" >&2
  exit 1
fi

OUT_DIR="${HOME}/alquran-signing"
mkdir -p "$OUT_DIR"
chmod 700 "$OUT_DIR"

KEYSTORE_PATH="${OUT_DIR}/my-upload-key.jks"
B64_PATH="${OUT_DIR}/ANDROID_KEYSTORE_BASE64.txt"

if [[ -f "$KEYSTORE_PATH" ]]; then
  echo "সতর্কতা: '${KEYSTORE_PATH}' আগে থেকেই আছে!"
  echo "ভবিষ্যতের আপডেট নষ্ট না করতে পুরোনো কীস্টোরটি মুছে ফেলবেন না বা ওভাররাইট করবেন না।"
  exit 1
fi

echo "========================================================"
echo "  AL-QURAN DIGITAL — Upload Keystore তৈরি (নিরাপদ মোড)"
echo "  Powered by IQRAFUL | Developer: MD Arif Bin Younus"
echo "========================================================"
echo ""
echo "একটি শক্তিশালী পাসওয়ার্ড লিখুন (কমপক্ষে ৮ অক্ষরের, স্ক্রিনে দেখা যাবে না):"
read -rsp "Keystore Password: " STORE_PASS
echo ""
read -rsp "পাসওয়ার্ড আবার লিখুন (Confirm): " STORE_PASS_CONFIRM
echo ""

if [[ ${#STORE_PASS} -lt 8 ]]; then
  echo "ERROR: পাসওয়ার্ড কমপক্ষে ৮ অক্ষরের হতে হবে।" >&2
  exit 1
fi

if [[ "$STORE_PASS" != "$STORE_PASS_CONFIRM" ]]; then
  echo "ERROR: দুইটি পাসওয়ার্ড এক নয়। আবার চেষ্টা করুন।" >&2
  exit 1
fi

# Pass password safely via env (never exposed on command line arguments / ps output)
export _IQRAFUL_STORE_PASS="$STORE_PASS"
export _IQRAFUL_KEY_PASS="$STORE_PASS"

umask 077
keytool -genkeypair -v \
  -keystore "$KEYSTORE_PATH" \
  -storetype PKCS12 \
  -keyalg RSA \
  -keysize 2048 \
  -validity 10000 \
  -alias upload \
  -storepass:env _IQRAFUL_STORE_PASS \
  -keypass:env _IQRAFUL_KEY_PASS \
  -dname "CN=MD Arif Bin Younus, OU=IQRAFUL, O=AL-QURAN DIGITAL, L=Dhaka, S=Dhaka, C=BD"

# Verify keystore works
keytool -list -keystore "$KEYSTORE_PATH" -alias upload -storepass:env _IQRAFUL_STORE_PASS >/dev/null

unset _IQRAFUL_STORE_PASS _IQRAFUL_KEY_PASS STORE_PASS STORE_PASS_CONFIRM

# Encode to single-line Base64 (compatible with GNU coreutils & macOS/BSD base64)
if base64 -w 0 "$KEYSTORE_PATH" >/dev/null 2>&1; then
  base64 -w 0 "$KEYSTORE_PATH" > "$B64_PATH"
else
  base64 < "$KEYSTORE_PATH" | tr -d '\r\n' > "$B64_PATH"
fi
chmod 600 "$KEYSTORE_PATH" "$B64_PATH"

echo ""
echo "সফলভাবে তৈরি হয়েছে!"
echo "--------------------------------------------------------"
echo "1. Upload Keystore ফাইল:  ${KEYSTORE_PATH}"
echo "2. Base64 টেক্সট ফাইল:    ${B64_PATH}"
echo "3. Key Alias:              upload"
echo "--------------------------------------------------------"
echo ""
echo "পরবর্তী কাজ (GitHub Secrets):"
echo "GitHub -> bariamarnai-ctrl/myquran -> Settings -> Secrets and variables -> Actions"
echo "এই ৩টি Secret যোগ করুন:"
echo "  - ANDROID_KEYSTORE_BASE64  (উপরের ANDROID_KEYSTORE_BASE64.txt ফাইলের পুরো লেখা)"
echo "  - STORE_PASSWORD           (আপনার দেওয়া পাসওয়ার্ড)"
echo "  - KEY_PASSWORD             (একই পাসওয়ার্ড)"
echo ""
echo "জরুরি ব্যাকআপ: '${KEYSTORE_PATH}' ফাইলটি নিরাপদ USB বা ব্যক্তিগত ব্যাকআপে রাখুন।"
echo "কখনোই .jks ফাইল বা ANDROID_KEYSTORE_BASE64.txt GitHub বা চ্যাটে শেয়ার করবেন না।"
echo "GitHub Secret যোগ করা হয়ে গেলে ANDROID_KEYSTORE_BASE64.txt ফাইলটি মুছে ফেলুন।"
