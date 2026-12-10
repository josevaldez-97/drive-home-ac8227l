import fs from 'node:fs';
import path from 'node:path';
import {spawn,spawnSync} from 'node:child_process';
import {fileURLToPath} from 'node:url';
const root=path.resolve(path.dirname(fileURLToPath(import.meta.url)),'..');
export async function stdio(command,args,env={}) {
 const child=spawn(command,args,{cwd:root,windowsHide:true,env:{...process.env,...env},stdio:['pipe','pipe','pipe']});
 let next=0,buf='',err=''; const pending=new Map();
 child.stderr.on('data',d=>{err=(err+d).slice(-12000);});
 child.stdout.on('data',d=>{buf+=d;let n;while((n=buf.indexOf('\n'))>=0){const line=buf.slice(0,n);buf=buf.slice(n+1);try{const m=JSON.parse(line),p=pending.get(m.id);if(p){clearTimeout(p.timer);pending.delete(m.id);m.error?p.reject(Error(JSON.stringify(m.error))):p.resolve(m.result);}}catch{}}});
 child.on('error',e=>{for(const p of pending.values()){clearTimeout(p.timer);p.reject(e);}});
 child.on('exit',code=>{for(const p of pending.values()){clearTimeout(p.timer);p.reject(Error(`Server exit ${code}: ${err.slice(-2000)}`));}});
 const request=(method,params={})=>new Promise((resolve,reject)=>{const id=++next,timer=setTimeout(()=>{pending.delete(id);reject(Error(`Timeout ${method}: ${err.slice(-4000)}`));},120000);pending.set(id,{resolve,reject,timer});child.stdin.write(JSON.stringify({jsonrpc:'2.0',id,method,params})+'\n');});
 const close=()=>{child.stdin.end();setTimeout(()=>{if(child.exitCode===null){if(process.platform==='win32')spawnSync('rtk',['proxy','taskkill','/PID',String(child.pid),'/T','/F'],{windowsHide:true,stdio:'ignore'});else child.kill();}},1500).unref();};
 let init;try{init=await request('initialize',{protocolVersion:'2025-03-26',capabilities:{},clientInfo:{name:'driver-probe',version:'1'}});}catch(e){close();throw e;}
 child.stdin.write(JSON.stringify({jsonrpc:'2.0',method:'notifications/initialized'})+'\n');
 return {request,init,pid:child.pid,logs:()=>err,close};
}
export async function remote(method,params={}) {
 const response=await fetch('https://mcp.context7.com/mcp',{method:'POST',headers:{'Content-Type':'application/json',Accept:'application/json, text/event-stream',...(process.env.CONTEXT7_API_KEY?{Authorization:`Bearer ${process.env.CONTEXT7_API_KEY}`}:{})},body:JSON.stringify({jsonrpc:'2.0',id:1,method,params}),signal:AbortSignal.timeout(45000)});
 const raw=await response.text();if(!response.ok)throw Error(`Context7 HTTP ${response.status}: ${raw.slice(0,300)}`);
 const json=raw.startsWith('event:')?raw.split('\n').filter(l=>l.startsWith('data: ')).map(l=>JSON.parse(l.slice(6))).at(-1):JSON.parse(raw);
 if(json.error)throw Error(JSON.stringify(json.error));return json.result;
}
async function main(){
 const mode=process.argv[2];
 if(mode==='context7'){
  console.log(JSON.stringify(await remote('tools/list')));
  const cases=[
   ['Android','/websites/developer_android','Android Java Handler Looper post Runnable API27','27'],
   ['Gradle','/websites/gradle_current_userguide','Gradle 8.4 Java 17 runtime compatibility','8.4'],
   ['Java SE','/websites/oracle_javase_8_api','Java SE8 Collections.unmodifiableList','8']
  ];
  for(const [libraryName,libraryId,query,version] of cases) {
   const resolved=await remote('tools/call',{name:'resolve-library-id',arguments:{libraryName,query}});
   console.log(JSON.stringify({libraryName,result:resolved}));
   if(resolved.isError)throw Error('Context7 resolve failed; stop without retry');
   if(!(resolved.content||[]).some(c=>c.text?.includes(libraryId))){console.log(JSON.stringify({libraryName,pending:'Primary source no longer resolved'}));continue;}
   const result=await remote('tools/call',{name:'query-docs',arguments:{libraryId,query,language:'java',version}});
   console.log(JSON.stringify({libraryName,result}));
   if(result.isError)throw Error('Context7 query failed; stop without retry');
  }
  return;
 }
 const local=JSON.parse(fs.readFileSync(path.join(root,'.driver/local.json'),'utf8'));
 if(mode==='adb'){
  const p=await stdio(local.adbMcp.python,[path.join(root,'scripts/driver-adb.py')]);
  try{console.log(JSON.stringify({init:p.init,tools:await p.request('tools/list')}));console.log(JSON.stringify(await p.request('tools/call',{name:'take_screenshot',arguments:{}})));}finally{p.close();}return;
 }
 if(mode!=='serena')throw Error('Usar serena | adb | context7');
 const p=await stdio(process.execPath,[path.join(root,'scripts/driver.mjs'),'serena-server']);
 try {
  const list=await p.request('tools/list');console.log(JSON.stringify({init:p.init,pid:p.pid,tools:list.tools}));
  const file='app/src/main/java/com/ac8227l/drivehome/driving/FuelMath.java';
  for(const [name,args] of [['get_symbols_overview',{relative_path:file,depth:1}],['find_symbol',{name_path_pattern:'FuelMath',relative_path:file,depth:1,include_body:false}],['find_referencing_symbols',{name_path:'FuelMath',relative_path:file}],['find_referencing_symbols',{name_path:'FuelMath/finite',relative_path:file}]]){
   const start=performance.now(),r=await p.request('tools/call',{name,arguments:args});console.log(JSON.stringify({name,ms:Math.round(performance.now()-start),bytes:Buffer.byteLength(JSON.stringify(r)),result:r}));
  }
  const python=path.join(path.dirname(local.serena.command),'python.exe');
  const mem=spawnSync('rtk',['proxy',python,'-c',`import psutil,json; p=psutil.Process(${p.pid}); print(json.dumps([dict(pid=x.pid,name=x.name(),rssMiB=round(x.memory_info().rss/1048576,2)) for x in [p,*p.children(recursive=True)]]))`],{encoding:'utf8',windowsHide:true});console.log(JSON.stringify({processMemory:mem.stdout,error:mem.stderr}));
  console.error(p.logs());
 } finally {p.close();}
}
if(process.argv[1]===fileURLToPath(import.meta.url))main().catch(e=>{console.error(e);process.exitCode=1;});
