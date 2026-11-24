/* Drive Home v1: única fuente de UI tanto para APK local como para vista previa HTML.
   No hay red, telemetría falsa, ni permisos de sistema. */
(function () {
  'use strict';
  const gapProbe = document.createElement('div');
  gapProbe.style.cssText='display:flex;flex-direction:column;row-gap:1px;position:absolute;visibility:hidden';
  gapProbe.appendChild(document.createElement('div'));gapProbe.appendChild(document.createElement('div'));
  gapProbe.children[0].style.height='1px';gapProbe.children[1].style.height='1px';
  document.body.appendChild(gapProbe);
  if(gapProbe.scrollHeight!==3)document.documentElement.classList.add('legacy-flex-gap');
  gapProbe.parentNode.removeChild(gapProbe);
  const native = window.DriveHomeNative || null;
  if (native) document.documentElement.classList.add('android');
  const KEYS = [
    ['radio','Radio FM'], ['music','Música'], ['bluetooth','Bluetooth'],
    ['navigation','Navegación'], ['youtube','YouTube'],
    ['settings','Android Settings'], ['jancar','Jancar original']
  ];
  let cfg = { theme: 'carplay', targets: {radio:'', music:'', bluetooth:'', navigation:'', youtube:'', settings:'', jancar:''} };
  const previewApps = [
    {label:'Radio FM OEM',package:'demo.radio'}, {label:'Música OEM',package:'demo.music'},
    {label:'Bluetooth OEM',package:'demo.bluetooth'}, {label:'YouTube',package:'com.google.android.youtube'},
    {label:'Navegación',package:'demo.navigation'}, {label:'Play Store',package:'com.android.vending'},
    {label:'Ajustes Android',package:'com.android.settings'}, {label:'Jancar Launcher3',package:'demo.jancar'},
    {label:'Calculadora',package:'demo.calculator'}, {label:'Reloj',package:'demo.clock'}
  ];
  let apps = [], appPage = 0, filteredApps = [], gpsOn = false;
  let blockOemUntil = 0;
  let page = 'home', toastTimeout = 0, pressTimer = 0, tapCount = 0, tapStart = 0;
  const $ = id => document.getElementById(id);

  const iconPaths = {
    'home':'<path d="m3 10 9-7 9 7v10H3z"/><path d="M9 20v-7h6v7"/>',
    'radio':'<rect x="3" y="9" width="18" height="12" rx="2"/><path d="m6 9 12-6M7 13h6M7 17h4"/><circle cx="17.5" cy="16.5" r="1.5"/>',
    'music':'<path d="M9 18V5l12-2v13"/><ellipse cx="6" cy="19" rx="3" ry="2"/><ellipse cx="18" cy="17" rx="3" ry="2"/>',
    'bluetooth':'<path d="M7 7l10 10-5 4V3l5 4L7 17"/>',
    'navigation':'<path d="m4 20 7-16 9 16-9-5z"/>',
    'youtube':'<rect x="2" y="5" width="20" height="14" rx="5"/><path d="m10 9 6 3-6 3z"/>',
    'grid':'<rect x="3" y="3" width="7" height="7" rx="1.2"/><rect x="14" y="3" width="7" height="7" rx="1.2"/><rect x="3" y="14" width="7" height="7" rx="1.2"/><rect x="14" y="14" width="7" height="7" rx="1.2"/>',
    'settings':'<circle cx="12" cy="12" r="3"/><path d="m19 13 2-1-2-1-.5-2 1-2-2-2-2 1-2-.5-1-2-1 2-2 .5-2-1-2 2 1 2-.5 2-2 1 2 1 .5 2-1 2 2 2 2-1 2 .5 1 2 1-2 2-.5 2 1 2-2-1-2z"/>',
    'audio-lines':'<path d="M3 10v4M7 6v12M11 3v18M15 7v10M19 4v16M23 9v6"/>',
    'arrow-up-right':'<path d="M7 17 17 7M8 7h9v9"/>',
    'play':'<path d="m7 4 13 8-13 8z"/>',
    'chevron-right':'<path d="m9 5 7 7-7 7"/>',
    'layout-dashboard':'<rect x="2" y="3" width="20" height="18" rx="2"/><path d="M9 3v18M9 11h13"/>',
    'car-front':'<path d="m5 17 1-8c.1-1.3 1-2 2-2h8c1 0 2 1 2 2l1 8M4 17h16M7 17v3M17 17v3M7 11h10M6 6l1-2h10l1 2"/><circle cx="7" cy="15" r="1"/><circle cx="17" cy="15" r="1"/>',
    'arrow-left':'<path d="m14 5-7 7 7 7M7 12h14"/>',
    'search':'<circle cx="11" cy="11" r="7"/><path d="m16 16 5 5"/>'
  };
  const icon = key => '<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">' + (iconPaths[key] || iconPaths.grid) + '</svg>';
  function renderIcons(root) { (root || document).querySelectorAll('[data-icon]').forEach(el => {el.innerHTML = icon(el.dataset.icon);}); }
  function clean(text) {return String(text).replace(/[&<>"']/g, c=>({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c]));}
  function showToast(t) {
    const target = $('toast');target.textContent=t;target.classList.add('show');
    clearTimeout(toastTimeout);toastTimeout=setTimeout(()=>target.classList.remove('show'),2700);
  }
  function loadConfig(){
    try {
      const raw = native ? native.getConfig() : localStorage.getItem('drivehome_config');
      const o = JSON.parse(raw || '{}');
      if(o.theme==='dashboard') cfg.theme='dashboard';
      if(o.targets && typeof o.targets === 'object') KEYS.forEach(([k])=> {if(typeof o.targets[k]==='string')cfg.targets[k]=o.targets[k];});
    }catch(e){ /* Mantener configuración segura */ }
  }
  function saveConfig(){
    const data=JSON.stringify(cfg);
    if(native)native.saveConfig(data);else{try{localStorage.setItem('drivehome_config',data);showToast('Configuración guardada en esta vista previa');}catch(e){showToast('Cambio visible; el navegador no permite guardar localmente');}}
  }
  function switchTheme(t, persist){
    blockOemUntil = Date.now() + 700;
    cfg.theme=(t==='dashboard'?'dashboard':'carplay');
    $('carplay').classList.toggle('hidden',cfg.theme!=='carplay');
    $('dashboard').classList.toggle('hidden',cfg.theme!=='dashboard');
    document.querySelectorAll('.theme-choice').forEach(b=>b.classList.toggle('selected',b.dataset.theme===cfg.theme));
    if(persist)saveConfig();
    if(cfg.theme!=="dashboard" && gpsOn){gpsOn=false;if(native)native.gpsEnabled(false);}
  }
  function clock(){
    const d=new Date();
    const time=d.toLocaleTimeString('es-PY',{hour:'2-digit',minute:'2-digit',hour12:false});
    const date=d.toLocaleDateString('es-PY',{weekday:'short',day:'numeric',month:'short'});
    document.querySelectorAll('.current-time').forEach(e=>e.textContent=time);
    document.querySelectorAll('.current-date').forEach(e=>e.textContent=date);
  }
  function loadApps(){
    try {apps=native?JSON.parse(native.listApps()):previewApps; if(!Array.isArray(apps))apps=[];}
    catch(e){apps=[];}
    apps.sort((a,b)=>a.label.localeCompare(b.label,'es'));
  }
  function openApp(k){
    if(page!=='home' || Date.now()<blockOemUntil)return;
    if(k==='youtube')showToast('YouTube: usar solo con el vehículo estacionado');
    if(native){native.launch(k);return;}
    showToast('Simulación: abrir '+ (KEYS.find(x=>x[0]===k)||[k,k])[1]);
  }
  function showPage(to){
    page=to; blockOemUntil = Date.now() + 700;
    if(to!=='home' && gpsOn){gpsOn=false;if(native)native.gpsEnabled(false);$('gpsEnable').textContent='Activar GPS';}
    $('appsScreen').classList.toggle('hidden',to!=='apps');
    $('adminScreen').classList.toggle('hidden',to!=='admin');
    if(to==='apps'){loadApps(); renderAppList('');$('appSearch').value='';}
    if(to==='admin'){loadApps();renderBindings();}
  }
  function renderAppList(q){
    const lower=q.trim().toLocaleLowerCase();
    filteredApps=apps.filter(a=>a.label.toLocaleLowerCase().includes(lower)||a.package.toLocaleLowerCase().includes(lower));
    appPage=0; renderAppPage();
  }
  function renderAppPage(){
    const g=$('appsGrid');g.innerHTML='';const count=Math.max(1,Math.ceil(filteredApps.length/12));
    appPage=Math.max(0,Math.min(count-1,appPage));
    if(!filteredApps.length){g.innerHTML='<p class="help">No hay aplicaciones que coincidan.</p>';}
    filteredApps.slice(appPage*12,appPage*12+12).forEach(a=>{
      const btn=document.createElement('button');btn.className='app-cell';btn.title=a.package;
      const iconEl=document.createElement('div');iconEl.className='app-icon';
      if(typeof a.icon==='string' && /^data:image\/png;base64,[A-Za-z0-9+/=]+$/.test(a.icon)){
        const img=document.createElement('img');img.src=a.icon;img.alt='';iconEl.appendChild(img);
      }else iconEl.textContent=a.label.substring(0,1).toUpperCase();
      const label=document.createElement('span');label.className='app-name';label.textContent=a.label;
      btn.appendChild(iconEl);btn.appendChild(label);
      btn.onclick=()=>{if(Date.now()<blockOemUntil)return;if(native)native.launchPackage(a.package);else showToast('Vista previa: '+a.label);};
      g.appendChild(btn);
    });
    const nav=$('appPages');nav.innerHTML='';
    function button(text,label,fn){const el=document.createElement('button');el.textContent=text;el.setAttribute('aria-label',label);el.onclick=fn;nav.appendChild(el);return el;}
    button('‹','Página anterior',()=>{appPage--;renderAppPage();});
    for(let i=0;i<count;i++){const b=button(i===appPage?'●':'○','Página '+(i+1),()=>{appPage=i;renderAppPage();});if(i===appPage)b.setAttribute('aria-current','page');}
    button('›','Página siguiente',()=>{appPage++;renderAppPage();});
  }
  function renderBindings(){
    const target=$('targetList');target.innerHTML='';
    KEYS.forEach(([k,label])=>{
      const row=document.createElement('div');row.className='target-row';
      const lbl=document.createElement('label');lbl.textContent=label;
      const inp=document.createElement('input');inp.type='text';inp.id='bind_'+k;inp.value=cfg.targets[k] || '';
      inp.placeholder='Paquete o paquete/clase';inp.autocomplete='off';inp.spellcheck=false;
      const select=document.createElement('select');select.setAttribute('aria-label','Elegir aplicación instalada para '+label);
      select.innerHTML='<option value="">Elegir app…</option>';
      apps.forEach(app=>{const opt=document.createElement('option');opt.value=app.package;opt.textContent=app.label;select.appendChild(opt);});
      select.addEventListener('change',()=>{if(select.value)inp.value=select.value;});
      row.append(lbl,inp,select);target.appendChild(row);
    });
  }
  function saveBindings(){
    KEYS.forEach(([k])=>{var el=$('bind_'+k);cfg.targets[k]=(el?el.value:'').trim();});
    saveConfig();$('savedHint').textContent='Guardado';
  }
  function adminGesture(){showPage('admin');showToast('Administración: cambia el estilo o vincula tus aplicaciones');}
  function setSecretGesture(){
    document.querySelectorAll('.secret-admin').forEach(el=>{
      const start=e=>{clearTimeout(pressTimer);pressTimer=setTimeout(adminGesture,1100);};
      const end=()=>clearTimeout(pressTimer);
      if(window.PointerEvent){
        el.addEventListener('pointerdown',start);['pointerup','pointercancel','pointerleave'].forEach(k=>el.addEventListener(k,end));
      }else{
        el.addEventListener('touchstart',start);['touchend','touchcancel'].forEach(k=>el.addEventListener(k,end));
        el.addEventListener('mousedown',start);['mouseup','mouseleave'].forEach(k=>el.addEventListener(k,end));
      }
      // Accesibilidad y alternativa en pantallas que no generan pointerdown largos.
      el.addEventListener('click',()=>{let now=Date.now();if(now-tapStart>1600)tapCount=0;tapStart=now;tapCount++;if(tapCount>=5){tapCount=0;adminGesture();}});
      el.addEventListener('keydown',e=>{if(e.key==='Enter'){adminGesture();}});
    });
  }
  function bindClicks(){
    document.querySelectorAll('[data-open]').forEach(b=>b.onclick=()=>openApp(b.dataset.open));
    document.querySelectorAll('[data-action]').forEach(b=>b.onclick=()=>{
      if(b.dataset.action==='apps')showPage('apps');
      if(b.dataset.action==='admin')showPage('admin');
      if(b.dataset.action==='home')showPage('home');
      if(b.dataset.action==='exit'){if(native)native.exitApp();else showToast('Vista previa: cerrar APK');}
    });
    document.querySelectorAll('[data-home]').forEach(b=>b.onclick=()=>showPage('home'));
    document.querySelectorAll('.theme-choice').forEach(b=>b.onclick=e=>{e.preventDefault();e.stopPropagation();switchTheme(b.dataset.theme,true);});
    $('returnJancar').onclick=()=>{if(native)native.launch('jancar');else showToast('Vista previa: regresar a Jancar');};
    $('saveTargets').onclick=saveBindings;
    $('appSearch').addEventListener('input',e=>renderAppList(e.target.value));
  }
  window.DriveHome={gpsUpdate:s=>{ $('gpsSpeed').textContent=(typeof s.kmh==='number'?s.kmh:'—')+' km/h';$('gpsStatus').textContent=s.status;},goBack:()=>{if(page!=='home')showPage('home');else showToast('Inicio · Jancar sigue siendo el HOME del equipo');},nativeResult:(message,success)=>showToast(message)};
  let swipeX=null,swipeY=0;
  $('appsGrid').addEventListener('touchstart',e=>{swipeX=e.touches[0].clientX;swipeY=e.touches[0].clientY;},{passive:true});
  $('appsGrid').addEventListener('touchend',e=>{if(swipeX===null)return;const dx=e.changedTouches[0].clientX-swipeX,dy=e.changedTouches[0].clientY-swipeY;swipeX=null;if(Math.abs(dx)>55 && Math.abs(dx)>Math.abs(dy)){blockOemUntil=Date.now()+700;appPage+=dx<0?1:-1;renderAppPage();}});
  $('gpsEnable').onclick=()=>{gpsOn=!gpsOn;$('gpsEnable').textContent=gpsOn?'Detener GPS':'Activar GPS';if(native)native.gpsEnabled(gpsOn);else{ $('gpsStatus').textContent='Vista previa: sin GPS real';$('gpsSpeed').textContent='— km/h';}};
  renderIcons();loadConfig();bindClicks();setSecretGesture();clock();setInterval(clock,20000);
  const p=new URLSearchParams(location.search);
  if(!native && p.has('theme'))cfg.theme=p.get('theme')==='dashboard'?'dashboard':'carplay';
  switchTheme(cfg.theme,false);
  if(p.get('screen')==='apps')showPage('apps');
  if(p.get('screen')==='admin')showPage('admin');
})();
