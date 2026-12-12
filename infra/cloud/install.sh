#!/usr/bin/env bash
set -euo pipefail
repo=$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")/../.." && pwd)
tools=${DRIVEHOME_CLOUD_TOOLS:-/workspace/drivehome-cloud-tools}
mkdir -p "$tools/downloads"
# Reuse an existing JDK 17; never alter the system Java installation.
if [[ -n ${JAVA_HOME:-} ]] && "$JAVA_HOME/bin/java" -version 2>&1 | grep -q 'version "17\.'; then
  jdk=$JAVA_HOME
elif [[ -x $tools/jdk/bin/java ]]; then
  jdk=$tools/jdk
else
  curl --fail --location --retry 2 'https://api.adoptium.net/v3/assets/latest/17/hotspot?architecture=x64&image_type=jdk&os=linux&vendor=eclipse' -o "$tools/downloads/jdk.json"
  python3 - "$tools" <<'PY'
import json,pathlib,subprocess,hashlib,tarfile,sys
p=pathlib.Path(sys.argv[1]); package=json.loads((p/'downloads/jdk.json').read_text())[0]['binary']['package']
f=p/'downloads/jdk.tar.gz'
subprocess.run(['curl','--fail','--location','--retry','2',package['link'],'-o',str(f)],check=True)
assert hashlib.sha256(f.read_bytes()).hexdigest()==package['checksum'], 'JDK checksum mismatch'
with tarfile.open(f) as t: t.extractall(p/'jdk-extract',filter='data')
roots=list((p/'jdk-extract').iterdir()); assert len(roots)==1
roots[0].rename(p/'jdk')
PY
  jdk=$tools/jdk
fi
export JAVA_HOME=$jdk
export ANDROID_HOME=$tools/sdk ANDROID_SDK_ROOT=$tools/sdk GRADLE_USER_HOME=$tools/gradle-cache
export PATH=$JAVA_HOME/bin:$ANDROID_HOME/cmdline-tools/latest/bin:$PATH
if [[ ! -x $ANDROID_HOME/cmdline-tools/latest/bin/sdkmanager ]]; then
  curl --fail --location https://dl.google.com/android/repository/repository2-1.xml -o "$tools/downloads/repository.xml"
  python3 - "$tools" <<'PY'
import pathlib,sys,xml.etree.ElementTree as E,subprocess,hashlib,zipfile
p=pathlib.Path(sys.argv[1]); r=E.parse(p/'downloads/repository.xml').getroot()
a=next(a for package in r if package.attrib.get('path')=='cmdline-tools;latest' for a in package.findall('.//archive') if a.findtext('host-os')=='linux')
f=p/'downloads/cmdline.zip'; c=a.find('complete')
subprocess.run(['curl','--fail','--location','https://dl.google.com/android/repository/'+c.findtext('url'),'-o',str(f)],check=True)
assert hashlib.sha1(f.read_bytes()).hexdigest()==c.findtext('checksum'), 'SDK checksum mismatch'
with zipfile.ZipFile(f) as z: z.extractall(p/'sdk-unpack')
target=p/'sdk/cmdline-tools/latest'; target.parent.mkdir(parents=True,exist_ok=True)
(p/'sdk-unpack/cmdline-tools').rename(target)
for f in (target/'bin').iterdir(): f.chmod(0o755)
PY
fi
# Accept the SDK licenses for these development tools in this isolated machine.
set +o pipefail
yes | sdkmanager --licenses >/dev/null
license_status=${PIPESTATUS[1]}
set -o pipefail
[[ $license_status == 0 ]]
sdkmanager 'platforms;android-34' 'build-tools;34.0.0'
printf 'export JAVA_HOME=%q\nexport ANDROID_HOME=%q\nexport ANDROID_SDK_ROOT=%q\nexport GRADLE_USER_HOME=%q\nexport PATH="$JAVA_HOME/bin:$ANDROID_HOME/cmdline-tools/latest/bin:$PATH"\n' "$JAVA_HOME" "$ANDROID_HOME" "$ANDROID_SDK_ROOT" "$GRADLE_USER_HOME" > "$tools/env.sh"
cd "$repo"
bash ./gradlew --version
