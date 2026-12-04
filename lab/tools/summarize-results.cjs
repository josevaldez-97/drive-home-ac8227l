const fs=require('fs'),path=require('path'),crypto=require('crypto');
const root=path.resolve(__dirname,'..'),results=path.join(root,'app/build/test-results'),suites=[];
const hash=p=>crypto.createHash('sha256').update(fs.readFileSync(p)).digest('hex');
for(const variant of ['testSimulatorDebugUnitTest','testDeviceDebugUnitTest']){
 for(const file of fs.readdirSync(path.join(results,variant)).filter(x=>x.startsWith('TEST-')&&x.endsWith('.xml'))){
  const text=fs.readFileSync(path.join(results,variant,file),'utf8'),tag=text.match(/<testsuite\s[^>]+>/)[0];const attr=k=>(tag.match(new RegExp(k+'="([^"]*)"'))||[])[1];
  suites.push({variant,name:attr('name'),tests:Number(attr('tests')),failures:Number(attr('failures')),errors:Number(attr('errors')),seconds:Number(attr('time')),localRenderMeasurements:(text.match(/LAB_CAPTURE[^\r\n<]+/g)||[]),localHeapMeasurements:(text.match(/LAB_MEMORY[^\r\n<]+/g)||[])});
 }
}
const captures=fs.readdirSync(path.join(root,'build/captures')).filter(x=>x.endsWith('.png')).sort().map(file=>({file,width:1024,height:600,kind:file.startsWith('OWN_')?'original wallpaper candidate':'Robolectric API27 native view rendering with simulated data',sha256:hash(path.join(root,'build/captures',file))}));
const apks=[];for(const [flavor,type,file]of [['simulator','debug','app-simulator-debug.apk'],['device','debug','app-device-debug.apk'],['device','release','app-device-release-unsigned.apk']]){const p=path.join(root,'app/build/outputs/apk',flavor,type,file);apks.push({flavor,type,file,bytes:fs.statSync(p).size,sha256:hash(p)});}
const report={date:'2026-12-04',timezone:'America/Asuncion',environment:'Windows x64; Java 17; Android SDK 34 compile; Robolectric 4.12.2 API27 native graphics; no emulator/device/ADB',testExecutions:suites.reduce((n,x)=>n+x.tests,0),failures:suites.reduce((n,x)=>n+x.failures+x.errors,0),suites,captures,apks,limitations:['No ARMv7 runtime or physical audio/MCU validation','Heap measurements are JVM observations, not device PSS','Dialog captures combine actual Android content and decor; unattached system scroll indicators omitted']};
if(report.failures)throw Error('Failing tests');fs.writeFileSync(path.join(root,'docs/TEST_RESULTS.json'),JSON.stringify(report,null,2)+'\n');console.log(JSON.stringify({testExecutions:report.testExecutions,failures:report.failures,captures:captures.length,apks}));
