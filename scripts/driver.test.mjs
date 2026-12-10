import test from 'node:test';
import assert from 'node:assert/strict';
import fs from 'node:fs';
import os from 'node:os';
import path from 'node:path';
import {serenaConfigurationMatches,check,junitSummary,mcpDocument,serenaProject,writeManaged} from './driver.mjs';

test('las ocho Skills resuelven su contrato y referencias',()=>{
  assert.deepEqual(check(),{skills:8,failures:[]});
});
test('un perfil adicional Copilot reutiliza un solo servidor y permite solo consultas',()=>{
  const config=JSON.parse(mcpDocument('copilot','C:\\work\\driver.mjs'));
  assert.deepEqual(Object.keys(config.mcpServers),['driver_serena']);
  assert.deepEqual(config.mcpServers.driver_serena.tools,['get_symbols_overview','find_symbol','find_referencing_symbols']);
  assert.ok(!JSON.stringify(config).includes('github-mcp'));
});
test('VS Code recibe un perfil stdio, sin secretos ni ruta de otra PC',()=>{
  const c=JSON.parse(mcpDocument('vscode','/workspace/scripts/driver.mjs'));
  assert.deepEqual(c.servers.driver_serena.args,['/workspace/scripts/driver.mjs','serena-server']);
  assert.equal(c.servers.driver_serena.type,'stdio');
  assert.equal(c.servers.driver_serena.env,undefined);
});
test('Codex queda desactivado y escapa correctamente rutas Windows',()=>{
  const config=mcpDocument('codex','C:\\equipo con espacios\\scripts\\driver.mjs');
  const args=JSON.parse(config.split('\n').find(l=>l.startsWith('args = ')).slice(7));
  assert.equal(args[0],'C:\\equipo con espacios\\scripts\\driver.mjs');
  assert.ok(config.includes('enabled = false'));
});
test('no sobrescribe configuración ya existente',()=>{
  const dir=fs.mkdtempSync(path.join(os.tmpdir(),'driver-config-test-')),file=path.join(dir,'local.json');
  try {writeManaged(file,'original');assert.throws(()=>writeManaged(file,'replacement'),/Se conserva/);assert.equal(fs.readFileSync(file,'utf8'),'original');}
  finally {fs.unlinkSync(file);fs.rmdirSync(dir);}
});
test('resume fallos y omitidas sin convertirlos en pruebas aprobadas',()=>{
  const r=junitSummary(['<testsuite tests="7" failures="1" errors="1" skipped="2"></testsuite>','<testsuite tests="3" failures="0" errors="0" skipped="0"/>']);
  assert.deepEqual([r.suites,r.tests,r.passed,r.failures,r.errors,r.skipped],[2,10,6,1,1,2]);
});
test('rechaza reportes anidados, contadores falsos y entidades XML',()=>{
  for(const xml of ['<testsuite tests="1"><testsuite tests="1"/></testsuite>','<testsuite tests="x"/>','<testsuite tests="1" errors="2"/>','<!DOCTYPE x><testsuite tests="1"/>'])assert.throws(()=>junitSummary([xml]));
});
test('Serena reutiliza JDTLS y evita compilaciones/importaciones automáticas',()=>{
  const dir=fs.mkdtempSync(path.join(os.tmpdir(),'driver-lsp-test-'));
  try {const y=serenaProject({jdtls:dir,lombok:dir,javaHome:dir});assert.ok(y.includes('read_only: true'));assert.ok(y.includes('gradle_import_enabled: false'));assert.ok(y.includes('autobuild_enabled: false'));assert.ok(y.includes('jdtls_xmx: 768m'));}
  finally {fs.rmdirSync(dir);}
});

test('Serena acepta defaults serializados, pero bloquea cambios de seguridad y rutas',()=>{
 const required={read_only:true,fixed_tools:['find_symbol'],ls_specific_settings:{java:{gradle_import_enabled:false}}};
 assert.equal(serenaConfigurationMatches({...required,initial_prompt:''},required),true);
 for(const altered of [{...required,read_only:false},{...required,fixed_tools:['execute_shell_command']},{...required,ls_additional_workspace_folders:['../other']},{...required,activation_command: "anything"},{...required,startup_command:'anything'}])assert.equal(serenaConfigurationMatches(altered,required),false);
});
test('perfiles opcionales no añaden permisos universales ni servidores duplicados',()=>{
 for(const tool of ['adb','context7'])for(const agent of ['codex','copilot','vscode']){
  const text=mcpDocument(agent,'/workspace/scripts/driver.mjs',tool);
  assert.ok(!text.includes('driver_serena'));assert.ok(!text.includes('api_key'));
  if(agent==='codex')assert.ok(text.includes('enabled = false'));
  else assert.equal(Object.keys(JSON.parse(text)[agent==='copilot'?'mcpServers':'servers']).length,1);
 }
});
