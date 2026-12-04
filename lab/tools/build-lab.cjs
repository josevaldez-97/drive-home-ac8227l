// Run with node; does not change PowerShell execution policy or system configuration.
const fs=require('fs'),path=require('path'),cp=require('child_process');
const root=path.resolve(__dirname,'..'),javaHome=process.env.JAVA_HOME,sdk=process.env.ANDROID_HOME;
if(!javaHome||!fs.existsSync(path.join(javaHome,'bin','java.exe')))throw Error('Set JAVA_HOME to Java 17 JDK');
if(!sdk||!fs.existsSync(path.join(sdk,'platforms','android-34','android.jar')))throw Error('Set ANDROID_HOME to SDK with platform 34 and build-tools 34.0.0');
function run(executable,args){const result=cp.spawnSync(executable,args,{cwd:root,env:process.env,stdio:'inherit'});if(result.error)throw result.error;if(result.status!==0)process.exit(result.status||1);}
const key=path.join(root,'build','lab-only-debug.keystore');fs.mkdirSync(path.dirname(key),{recursive:true});
if(!fs.existsSync(key))run(path.join(javaHome,'bin','keytool.exe'),['-genkeypair','-keystore',key,'-storepass','android','-keypass','android','-alias','androiddebugkey','-keyalg','RSA','-keysize','2048','-validity','3650','-dname','CN=Jancar Lab Debug,O=Local Laboratory,C=PY']);
const tasks=process.argv.slice(2);if(!tasks.length)tasks.push(':app:testSimulatorDebugUnitTest',':app:testDeviceDebugUnitTest',':app:assembleSimulatorDebug',':app:assembleDeviceDebug',':app:assembleDeviceRelease',':app:lintDeviceDebug');
run(path.join(javaHome,'bin','java.exe'),['-classpath',path.join(root,'gradle','wrapper','gradle-wrapper.jar'),'org.gradle.wrapper.GradleWrapperMain',...tasks,'--console=plain']);
