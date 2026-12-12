#!/usr/bin/env bash
set -euo pipefail
repo=$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")/../.." && pwd)
tools=${DRIVEHOME_CLOUD_TOOLS:-/workspace/drivehome-cloud-tools}
mkdir -p "$tools/downloads"
# Detect a complete JDK17 before downloading; PATH may point at a JRE.
jdk=''
candidates=("${JAVA_HOME:-}" "$tools/jdk")
if command -v javac >/dev/null; then candidates+=("$(dirname "$(dirname "$(readlink -f "$(command -v javac)")")")"); fi
candidates+=(/usr/lib/jvm/* /opt/java/* /opt/jdk* /usr/local/lib/jvm/*)
for candidate in "${candidates[@]}"; do
  if [[ -x $candidate/bin/javac ]] && "$candidate/bin/java" -version 2>&1 | grep -q 'version "17\.'; then
    jdk=$candidate; break
  fi
done
if [[ -z $jdk ]]; then
  # Official Temurin release, pinned to the repository's existing Windows toolchain.
  archive=OpenJDK17U-jdk_x64_linux_hotspot_17.0.17_10.tar.gz
  base=https://github.com/adoptium/temurin17-binaries/releases/download/jdk-17.0.17%2B10
  curl --fail --location --retry 2 "$base/$archive.sha256.txt" -o "$tools/downloads/$archive.sha256.txt"
  if ! (cd "$tools/downloads" && sha256sum -c "$archive.sha256.txt" >/dev/null 2>&1); then
    curl --fail --location --retry 2 "$base/$archive" -o "$tools/downloads/$archive"
  fi
  (cd "$tools/downloads" && sha256sum -c "$archive.sha256.txt")
  mkdir -p "$tools/jdk"
  tar -xzf "$tools/downloads/$archive" --strip-components=1 -C "$tools/jdk"
  jdk=$tools/jdk
fi
export JAVA_HOME=$jdk
export ANDROID_USER_HOME=$tools/android-user
mkdir -p "$ANDROID_USER_HOME"
sdk=''
sdk_candidates=("${ANDROID_HOME:-}" "${ANDROID_SDK_ROOT:-}" "$tools/sdk" /opt/android-sdk /opt/android-sdk-linux /usr/local/lib/android/sdk "$HOME/Android/Sdk")
if command -v sdkmanager >/dev/null; then sdk_candidates+=("$(dirname "$(dirname "$(dirname "$(dirname "$(readlink -f "$(command -v sdkmanager)")")")")")"); fi
for candidate in "${sdk_candidates[@]}"; do
  if [[ -x $candidate/cmdline-tools/latest/bin/sdkmanager ]]; then sdk=$candidate; break; fi
done
export ANDROID_HOME=${sdk:-$tools/sdk}
export ANDROID_SDK_ROOT=$ANDROID_HOME GRADLE_USER_HOME=$tools/gradle-cache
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
# Java does not consume HTTPS_PROXY automatically. Keep proxy details local.
python3 - "$tools" <<'PYPROXY'
import os,pathlib,sys,urllib.parse
p=pathlib.Path(sys.argv[1]); proxy=urllib.parse.urlparse(os.environ.get('HTTPS_PROXY',os.environ.get('https_proxy','')))
lines=[]
if proxy.hostname:
 for scheme in ('http','https'):
  lines += [f'systemProp.{scheme}.proxyHost={proxy.hostname}',f'systemProp.{scheme}.proxyPort={proxy.port or 80}']
if pathlib.Path('/etc/ssl/certs/java/cacerts').exists():
 lines += ['systemProp.javax.net.ssl.trustStore=/etc/ssl/certs/java/cacerts']
f=p/'gradle-cache/gradle.properties'; f.parent.mkdir(parents=True,exist_ok=True)
f.write_text('\n'.join(lines)+'\n'); f.chmod(0o600)
PYPROXY
printf 'export ANDROID_USER_HOME=%q\n' "$ANDROID_USER_HOME" >> "$tools/env.sh"
mkdir -p "$GRADLE_USER_HOME/init.d"
cat > "$GRADLE_USER_HOME/init.d/drivehome-cloud.gradle" <<'GRADLE'
// Local runtime configuration: propagate Cloud network trust to forked tests.
allprojects {
    tasks.withType(Test).configureEach {
        ['http.proxyHost', 'http.proxyPort', 'https.proxyHost', 'https.proxyPort',
         'javax.net.ssl.trustStore'].each { key ->
            if (System.getProperty(key)) systemProperty key, System.getProperty(key)
        }
    }
}
GRADLE
cd "$repo"
mkdir -p build/local-captures
bash ./gradlew --version
