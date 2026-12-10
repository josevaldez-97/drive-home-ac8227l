/** Infraestructura Drive Home. Node estándar: sin dependencias npm ni código Android. */
import fs from 'node:fs';
import path from 'node:path';
import os from 'node:os';
import {isDeepStrictEqual} from 'node:util';
import {fileURLToPath} from 'node:url';
import {spawnSync, spawn} from 'node:child_process';

export const root = path.resolve(path.dirname(fileURLToPath(import.meta.url)), '..');
const readJSON = file => JSON.parse(fs.readFileSync(file, 'utf8'));
const spec = () => readJSON(path.join(root, 'infra/driver.json'));
const exists = file => !!file && fs.existsSync(file);
const localPath = path.join(root, '.driver/local.json');
function native(command, args, cwd = root, timeout = 20000) {
  return spawnSync(command, args, {cwd, encoding:'utf8', windowsHide:true, timeout,
    maxBuffer:8*1024*1024, env:{...process.env, GIT_OPTIONAL_LOCKS:'0', GIT_TERMINAL_PROMPT:'0'}});
}
const rtkAvailable = () => native('rtk', ['--version']).status === 0;
function run(command, args, cwd = root) {
  const r = rtkAvailable() ? native('rtk', ['proxy', command, ...args], cwd) : native(command, args, cwd);
  if (r.status !== 0) throw new Error(`${command}: ${r.error?.message || r.stderr?.trim() || `exit ${r.status}`}`);
  return r.stdout;
}
const git = (args, repo=root) => run('git', ['-c', `safe.directory=${repo.replaceAll('\\','/')}`, '-C',repo,...args],repo);
const firstLine = text => text.trim().split(/\r?\n/)[0];
export function status(repo=root) {
  repo=path.resolve(repo);
  return {repo, branch:git(['branch','--show-current'],repo).trim(), head:git(['rev-parse','HEAD'],repo).trim(),
    changes:git(['status','--porcelain=v1','-uall'],repo).trimEnd().split(/\r?\n/).filter(Boolean),
    tracking:git(['status','--short','--branch'],repo).split(/\r?\n/)[0],
    note:'Referencias locales; no fetch ni comprobación de publicación remota.'};
}
function codexNative() {
  const npm=path.join(process.env.APPDATA||'', 'npm/node_modules/@openai/codex');
  return [process.env.DRIVER_CODEX_EXE,
    path.join(npm,'node_modules/@openai/codex-win32-x64/vendor/x86_64-pc-windows-msvc/bin/codex.exe'),
    path.join(npm,'node_modules/@openai/codex-win32-x64/vendor/x86_64-pc-windows-msvc/codex/codex.exe'),
    path.join(npm,'vendor/x86_64-pc-windows-msvc/codex/codex.exe')].find(exists);
}
function version(command,args=['--version']) {
  try {return firstLine(run(command,args));} catch {return null;}
}
function detect() {
  const settings=exists(localPath)?readJSON(localPath):{};
  const old=path.join('C:/APK aUTO RADIO','2026-10-22/codex-conexi-n-adb-autoradio-android/work/drivehome_toolchain');
  const toolchain=[process.env.DRIVER_TOOLCHAIN,settings.toolchain,old].find(p=>exists(p)&&exists(path.join(p,'gradle/gradle-8.4/bin/gradle.bat')))||null;
  const extRoot=path.join(os.homedir(),'.vscode/extensions');
  const ext=exists(extRoot)?fs.readdirSync(extRoot).filter(n=>/^redhat\.java-/.test(n)).sort((a,b)=>b.localeCompare(a,undefined,{numeric:true})).map(n=>path.join(extRoot,n)).find(q=>exists(path.join(q,'server/config_win'))):null;
  const javaExt=ext?{jdtls:path.join(ext,'server'),lombok:fs.readdirSync(path.join(ext,'lombok')).filter(n=>n.endsWith('.jar')).map(n=>path.join(ext,'lombok',n))[0],javaHome:fs.readdirSync(path.join(ext,'jre')).map(n=>path.join(ext,'jre',n)).find(q=>exists(path.join(q,'bin/java.exe')))}:{};
  return {managedBy:'drivehome-driver',toolchain,serena:{...javaExt,...settings.serena},adbMcp:{...settings.adbMcp},codex:codexNative()||null};
}
export function doctor() {
  const d=detect(),targets=d.toolchain?{
    jdk17:path.join(d.toolchain,'jdk/jdk-17.0.17+10/bin/java.exe'),
    gradle84:path.join(d.toolchain,'gradle/gradle-8.4/bin/gradle.bat'),
    sdk34:path.join(d.toolchain,'sdk/platforms/android-34/android.jar'),
    buildTools34:path.join(d.toolchain,'sdk/build-tools/34.0.0/lib/apksigner.jar'),
    historicKeystore:path.join(d.toolchain,'android-user/debug.keystore')}:{};
  const config=path.join(os.homedir(),'.codex/config.toml');
  const mcp=exists(config)?[...fs.readFileSync(config,'utf8').matchAll(/^\[mcp_servers\.([\w-]+)\]/gm)].map(m=>m[1]):[];
  return {node:process.version,rtk:version('rtk'),git:version('git'),codex:d.codex?version(d.codex):null,
    copilot:version('copilot'),toolchain:d.toolchain,tools:Object.fromEntries(Object.entries(targets).map(([n,p])=>[n,exists(p)])),
    javaSemanticPrerequisites:{jdtls:exists(d.serena.jdtls),lombok:exists(d.serena.lombok),javaHome:exists(d.serena.javaHome)},
    serenaInstalled:exists(d.serena.command),adbMcpPrerequisites:{python:exists(d.adbMcp.python),sharedAdb:exists(d.adbMcp.adb)},configuredGlobalMcpNames:mcp,
    note:'Lectura acotada. No comprueba dispositivos, no copia secretos, no instala ni arranca servidores.'};
}
export function writeManaged(file,content) {
  if (fs.existsSync(file)) throw new Error(`Se conserva la configuración existente: ${file}`);
  fs.mkdirSync(path.dirname(file),{recursive:true});
  fs.writeFileSync(file,content,{encoding:'utf8',flag:'wx'});
  return file;
}
export function setup() {return {localConfig:writeManaged(localPath,JSON.stringify(detect(),null,2)),note:'Solo rutas locales ignoradas; no cambia clientes globales.'};}
export function mcpDocument(agent,script=path.join(root,'scripts/driver.mjs'),tool='serena') {
  if(tool==='context7') {
    const url='https://mcp.context7.com/mcp',tools=spec().optional.context7.tools;
    if(agent==='codex')return '# Context7 remoto opcional, sin credenciales.\n[mcp_servers.driver_context7]\nurl = "'+url+'"\nenabled = false\nenabled_tools = '+JSON.stringify(tools)+'\n';
    if(agent==='copilot')return JSON.stringify({mcpServers:{driver_context7:{type:'http',url,tools}}},null,2);
    if(agent==='vscode')return JSON.stringify({servers:{driver_context7:{type:'http',url}}},null,2);
    throw Error('Cliente no admitido');
  }
  if(tool==='adb') {
    if(agent==='codex')return '# ADB API27 opcional, desactivado.\n[mcp_servers.driver_adb]\ncommand = '+JSON.stringify(process.execPath)+'\nargs = '+JSON.stringify([script,'adb-server'])+'\nenabled = false\nenabled_tools = ["take_screenshot"]\n';
    if(agent==='copilot')return JSON.stringify({mcpServers:{driver_adb:{type:'local',command:process.execPath,args:[script,'adb-server'],tools:['take_screenshot']}}},null,2);
    if(agent==='vscode')return JSON.stringify({servers:{driver_adb:{type:'stdio',command:process.execPath,args:[script,'adb-server']}}},null,2);
    throw Error('Cliente no admitido');
  }
  if(tool!=='serena')throw Error('Herramienta no admitida');
  const s=spec().optional.serena;
  if (agent==='codex') return `# Local, generado por driver; desactivado hasta una prueba explícita.\n[mcp_servers.driver_serena]\ncommand = ${JSON.stringify(process.execPath)}\nargs = ${JSON.stringify([script,'serena-server'])}\nenabled = false\nenabled_tools = ${JSON.stringify(s.tools)}\nstartup_timeout_sec = 90\n`;
  if (agent==='copilot') return JSON.stringify({mcpServers:{driver_serena:{type:'local',command:process.execPath,args:[script,'serena-server'],tools:s.tools}}},null,2);
  if (agent==='vscode') return JSON.stringify({servers:{driver_serena:{type:'stdio',command:process.execPath,args:[script,'serena-server']}}},null,2);
  throw new Error('Agente admitido: codex, copilot o vscode');
}
export function configure(agent,tool='serena') {
  const file=tool==='serena'?(agent==='codex'?path.join(root,'.codex/config.toml'):path.join(root,'.driver',`${agent}-mcp.json`)):path.join(root,'.driver',`${agent}-${tool}-mcp.${agent==='codex'?'toml':'json'}`);
  return {file:writeManaged(file,mcpDocument(agent,undefined,tool)),enabled:false,
    note:agent==='codex'?'Entrada local desactivada. No se tocó config.toml global.':'Perfil adicional sin registrar; no reemplaza conexiones existentes.'};
}
export function serenaProject(settings) {
  for (const key of ['jdtls','lombok','javaHome']) if (!exists(settings[key])) throw new Error(`Falta requisito local Serena: ${key}`);
  const j=JSON.stringify;
  return `project_name: drivehome-extended\nlanguage_servers: [java]\nencoding: utf-8\nread_only: true\nagent_interface: tools\nfixed_tools: [get_symbols_overview, find_symbol, find_referencing_symbols]\nignore_all_files_in_gitignore: true\nls_specific_settings:\n  java:\n    jdtls_path: ${j(settings.jdtls)}\n    lombok_path: ${j(settings.lombok)}\n    java_home: ${j(settings.javaHome)}\n    gradle_import_enabled: false\n    maven_import_enabled: false\n    autobuild_enabled: false\n    update_build_configuration: disabled\n    jdtls_xmx: 768m\n    jdtls_xms: 100m\n`;
}
export function serenaConfigurationMatches(actual, expected) {
  return Object.entries(expected).every(([key,value])=>isDeepStrictEqual(actual[key],value)) &&
    !actual.on_activate && !actual.initialization_command && !actual.startup_command &&
    !(actual.ls_additional_workspace_folders||[]).length && !actual.project_init_command && !actual.activation_command;
}
async function serveSerena() {
  const d=detect();
  if (!exists(d.serena.command)) throw new Error('Serena no instalado/configurado. No se descarga al arrancar. Usar rg; consultar docs/INFRAESTRUCTURA.md.');
  const home=path.join(root,'.driver/serena-home'),config=path.join(home,'serena_config.yml');
  if(!exists(config))writeManaged(config,'projects: []\ntrusted_project_path_patterns: ['+JSON.stringify(root.replaceAll('\\','/'))+']\nagent_interface: tools\nweb_dashboard: false\ngui_log_window: false\n');
  const project=path.join(root,'.serena/project.yml'),expected=serenaProject(d.serena);
  if(exists(project)){
    const python=path.join(path.dirname(d.serena.command),'python.exe');
    const actual=JSON.parse(run(python,['-c','import yaml,json,sys; print(json.dumps(yaml.safe_load(open(sys.argv[1],encoding="utf-8"))))',project]));
    const expectedObject=JSON.parse(run(python,['-c','import yaml,json,sys; print(json.dumps(yaml.safe_load(sys.argv[1])))',expected]));
    if(!serenaConfigurationMatches(actual,expectedObject))throw Error('Se conserva project.yml existente; revisar diferencias antes de activar');
  }
  else writeManaged(project,expected);
  const child=spawn(d.serena.command,['start-mcp-server','--context','ide-assistant','--agent-interface','tools','--project',root,'--enable-web-dashboard','false','--enable-gui-log-window','false'],{cwd:root,stdio:'inherit',windowsHide:true,env:{...process.env,SERENA_HOME:path.join(root,'.driver/serena-home')}});
  child.on('error',e=>{console.error(e.message);process.exitCode=1;});
  await new Promise(resolve=>child.on('close',code=>{process.exitCode=code??1;resolve();}));
}
export function junitSummary(documents) {
  let tests=0,failures=0,errors=0,skipped=0,suites=0;
  for (const xml of documents) {
    if (/<!DOCTYPE|<!ENTITY/i.test(xml)) throw new Error('XML con entidades/DTD no admitido');
    const tags=[...xml.matchAll(/<testsuite\b([^>]*?)(?:\/>|>)/g)];
    if (tags.length!==1) throw new Error('Se requiere un XML JUnit por testsuite, sin agregados anidados');
    const attrs=Object.fromEntries([...tags[0][1].matchAll(/([\w-]+)\s*=\s*["']([^"']*)["']/g)].map(m=>[m[1],m[2]]));
    const number=name=>{const v=Number(attrs[name]??0);if(!Number.isInteger(v)||v<0)throw new Error('Contador JUnit inválido');return v;};
    if (!('tests' in attrs)) throw new Error('Falta tests en testsuite');
    const n=number('tests'),f=number('failures'),e=number('errors'),s=number('skipped');
    if(f+e+s>n)throw new Error('Contadores JUnit inconsistentes');
    tests+=n;failures+=f;errors+=e;skipped+=s;suites++;
  }
  return {suites,tests,failures,errors,skipped,passed:tests-failures-errors-skipped,note:'Reportes existentes: no se ejecutaron pruebas y no se presupone suite completa.'};
}
function report(dir) {
  if (!dir) throw new Error('Indicar --reports RUTA');
  const docs=fs.readdirSync(dir).filter(n=>/^TEST-.*\.xml$/.test(n));
  if (!docs.length) throw new Error('No hay reportes TEST-*.xml; no se declara éxito');
  return {...junitSummary(docs.map(n=>fs.readFileSync(path.join(dir,n),'utf8'))),files:docs.length};
}
export function measure(repo=root) {
  if (!rtkAvailable()) throw new Error('RTK no disponible; no instalar automáticamente');
  const workloads=[['git',['status','--short','--branch']],['git',['log','-12','--oneline']],['rg',['-n','public |private ','app/src/main/java/com/ac8227l/drivehome']]];
  const cases=workloads.map(([command,args])=>{
    const raw=native('rtk',['proxy',command,...args],repo),filtered=native('rtk',[command,...args],repo);
    if(raw.status!==0||filtered.status!==0)throw new Error(`Benchmark falló: ${command}`);
    const rawBytes=Buffer.byteLength(raw.stdout),filteredBytes=Buffer.byteLength(filtered.stdout);
    return {command:[command,...args],rawBytes,filteredBytes,savedBytes:rawBytes-filteredBytes,
      savingPercent:rawBytes?Math.round((1-filteredBytes/rawBytes)*10000)/100:0,
      rawLines:raw.stdout.split('\n').length-1,filteredLines:filtered.stdout.split('\n').length-1};
  });
  const input=cases.reduce((s,c)=>s+c.rawBytes,0),output=cases.reduce((s,c)=>s+c.filteredBytes,0);
  return {date:new Date().toISOString(),commit:git(['rev-parse','HEAD'],repo).trim(),rtk:version('rtk'),cases,rawBytes:input,filteredBytes:output,
    savingPercent:Math.round((1-output/input)*10000)/100,note:'Bytes de salida medidos, no créditos ni tokens facturados. Compresión puede omitir detalle; usar proxy para formatos de máquina.'};
}
export function check() {
  const conf=spec(),problems=[];
  for(const p of ['scripts/driver-adb.py','scripts/driver-adb.test.py','scripts/driver-mcp.mjs','infra/context7.codex.toml'])if(!exists(path.join(root,p)))problems.push('Falta infraestructura '+p);
  if(new Set(conf.skills).size!==conf.skills.length)problems.push('Skills duplicadas');
  if(conf.optional.serena.readOnly!==true||conf.optional.serena.downloadOnLaunch!==false)problems.push('Serena requiere lectura sin descargas al arrancar');
  if(conf.optional['adb-mcp'].serial!=='emulator-5580'||conf.optional['adb-mcp'].api!==27||conf.optional['adb-mcp'].avd!=='DriveHome_API27')problems.push('Destino ADB no autorizado');
  for (const name of conf.skills) {
    const dir=path.join(root,conf.skillsDirectory,name),file=path.join(dir,'SKILL.md');
    if(!exists(file)){problems.push(`Falta ${name}`);continue;}
    const text=fs.readFileSync(file,'utf8').replace(/\r\n/g,'\n'),front=text.match(/^---\nname: ([\w-]+)\ndescription: ([^\n]+)\n---\n/);
    if(!front||front[1]!==name)problems.push(`Frontmatter ${name}`);
    if(!text.includes('[AGENTS.md](../../../AGENTS.md)'))problems.push(`Contrato ${name}`);
    for(const m of text.matchAll(/\[[^\]]+\]\(([^)]+)\)/g))if(!/^https?:/.test(m[1])&&!exists(path.resolve(dir,m[1].split('#')[0])))problems.push(`Enlace ${name}: ${m[1]}`);
  }
  if(conf.contract!=='AGENTS.md'||conf.skills.length!==8)problems.push('Contrato/catálogo inesperado');
  return {skills:conf.skills.length,failures:problems};
}
export async function discoverCodex() {
  const exe=codexNative();if(!exe)throw new Error('No se localizó binario Codex; configurar DRIVER_CODEX_EXE para esta PC');
  const child=spawn(rtkAvailable()?'rtk':exe,rtkAvailable()?['proxy',exe,'app-server']:['app-server'],{cwd:root,windowsHide:true,stdio:['pipe','pipe','pipe']});
  let buffer='',next=1;const pending=new Map();let timer;
  const request=(method,params)=>new Promise((resolve,reject)=>{const id=next++;pending.set(id,{resolve,reject});child.stdin.write(JSON.stringify({jsonrpc:'2.0',id,method,params})+'\n');});
  child.stdout.on('data',data=>{buffer+=data;let pos;while((pos=buffer.indexOf('\n'))>=0){const line=buffer.slice(0,pos);buffer=buffer.slice(pos+1);try{const m=JSON.parse(line),q=pending.get(m.id);if(q){pending.delete(m.id);m.error?q.reject(Error(JSON.stringify(m.error))):q.resolve(m.result);}}catch{}}});
  const failure=new Promise((_,reject)=>{timer=setTimeout(()=>reject(Error('Timeout descubriendo Skills en Codex')),20000);child.on('error',reject);child.stderr.resume();});
  try {
    return await Promise.race([(async()=>{
      await request('initialize',{clientInfo:{name:'drivehome-infra-check',version:'1'},capabilities:{experimentalApi:true}});
      child.stdin.write(JSON.stringify({jsonrpc:'2.0',method:'initialized'})+'\n');
      const result=await request('skills/list',{cwds:[root],forceReload:true});
      const found=(result.data||[]).flatMap(x=>x.skills||[]).filter(x=>spec().skills.includes(x.name)).map(x=>({name:x.name,enabled:x.enabled,path:x.path}));
      if(found.length!==spec().skills.length)throw Error(`Codex detectó ${found.length}/${spec().skills.length} Skills; recargar o revisar el cliente`);
      return {client:'Codex app-server',found,modelRequests:0};
    })(),failure]);
  } finally {clearTimeout(timer);child.stdin.end();setTimeout(()=>{if(child.exitCode===null)child.kill();},2000).unref();}
}
async function main(argv) {
  const command=argv[0],arg=n=>{const i=argv.indexOf(n);return i<0?undefined:argv[i+1];};
  let result;
  if(command==='doctor')result=doctor();
  else if(command==='status')result=status(arg('--repo')||root);
  else if(command==='setup')result=setup();
  else if(command==='mcp-config')result=configure(arg('--agent'),arg('--tool')||'serena');
  else if(command==='serena-server')return serveSerena();
  else if(command==='adb-server'){
    const local=readJSON(localPath),python=local.adbMcp?.python;
    if(!exists(python)||!exists(local.adbMcp?.adb))throw Error('Falta runtime ADB MCP local; no se descarga');
    const p=spawn(python,['-I',path.join(root,'scripts/driver-adb.py')],{cwd:root,windowsHide:true,stdio:'inherit'});
    p.on('error',e=>{console.error(e.message);process.exitCode=1;});
    await new Promise(resolve=>p.on('close',code=>{process.exitCode=code??1;resolve();}));return;
  }
  else if(command==='check'){result=check();if(result.failures.length)process.exitCode=1;}
  else if(command==='measure-rtk')result=measure(arg('--repo')||root);
  else if(command==='test-report')result=report(arg('--reports'));
  else if(command==='discover-codex')result=await discoverCodex();
  else throw Error('Usar doctor | status [--repo RUTA] | setup | mcp-config --agent codex|copilot|vscode | check | measure-rtk | test-report --reports RUTA | discover-codex');
  console.log(JSON.stringify(result,null,2));
}
if(process.argv[1]&&path.resolve(process.argv[1])===fileURLToPath(import.meta.url))main(process.argv.slice(2)).catch(e=>{console.error(e.message);process.exitCode=1;});
