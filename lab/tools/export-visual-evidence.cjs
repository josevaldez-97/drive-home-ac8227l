const fs=require('fs'),crypto=require('crypto'),path=require('path');
const [privateRoot,output]=process.argv.slice(2);if(!output)throw Error('Usage: node export-visual-evidence.cjs private-records output.csv');
const rows=[['evidence_id','method','instructions','coverage','record_sha256']];
for(const f of fs.readdirSync(privateRoot).filter(x=>x.startsWith('visual-')&&x.endsWith('.json')).sort()){
 const raw=fs.readFileSync(path.join(privateRoot,f)),r=JSON.parse(raw);if(r.coverage.status!=='complete')throw Error('Partial evidence '+f);
 rows.push([r.id,r.result.method,r.result.instructions_total,r.coverage.status,crypto.createHash('sha256').update(raw).digest('hex')]);
}
const quote=s=>'"'+String(s).replace(/"/g,'""')+'"';fs.writeFileSync(output,rows.map(r=>r.map(quote).join(',')).join('\n')+'\n');console.log('New visual DEX methods:',rows.length-1);
