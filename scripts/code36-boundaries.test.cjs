const test = require('node:test');
const assert = require('node:assert/strict');
const { execFileSync } = require('node:child_process');
const { readFileSync } = require('node:fs');
const path = require('node:path');

const root = path.resolve(__dirname, '..');
const base = 'fc8eb62a5bad0ade0ce6374c65b866c8aa955857';
const main = 'app/src/main/java/com/ac8227l/drivehome/';
const protectedMain = /^(driving\/|(?:Jancar\w*|Oem\w*|Media\w*|GpsWorker|GpsSpeed|GpsReceptionStats|GpsQuality|DrivingRuntime|TripTrackingService|ConfigStore|MusicVolume|SpeedValue|ConnectionStatus|PersonalizationBackup|VisualLabBackup|VisualLabState|DrivingWidgetRegistry|VehiclePanel|HomeApps|AppGroupStore|FavoriteStore)\.java$)/;
const pinned = file => execFileSync('git', ['show', base + ':' + file], {cwd: root, encoding: 'utf8'});
const digest = source => require('node:crypto').createHash('sha256').update(source.replace(/\r\n/g, '\n')).digest('hex');
const local = file => readFileSync(path.join(root, file), 'utf8');

test('Code35 conserva motores, datos, permisos, firma e identificador', () => {
 const changed = execFileSync('git', ['diff', '--name-only', base], {cwd: root, encoding: 'utf8'}).trim().split(/\r?\n/);
 // Pin every byte of the reviewed visual backup and its new adapter.
 assert.equal(digest(local(main + 'VisualLabBackup.java')), '3b7325d9e05fae5dfcfeda244989e90a158fe138777732f2e7433485edffed36');
 assert.equal(digest(local(main + 'DashboardBackup.java')), 'dcc3d6f5d713328ed1a37c86fee33a3876c56d64250600c8402ce58eba048640');
 // F01.04–07 approve the instance codec and migration in DashboardStore only.
 assert.equal(digest(local(main + 'DashboardStore.java')), '57c4b64cb74fabc4b3e66d5ca8aabfc1f41bdb559639dfa4df14d94e7e7a9685');
 // F05 pins the reviewed vehicle presentation and backup entry points byte for byte.
 assert.equal(digest(local(main + 'VehiclePanel.java')), '236bb58e36ca6a42853d7364dc80bc698c775a4310d72ea060b62851cfed614b');
 // Keep every Code35 build setting except the two approved release identifiers.
 const build = 'app/build.gradle';
 const expected = pinned(build).replace('versionCode 35', 'versionCode 36')
  .replace("versionName '4.0.0-extended.10'", "versionName '4.0.0-extended.11'");
 const rc = expected.replace('versionCode 36','versionCode 37')
  .replace("versionName '4.0.0-extended.11'", "versionName '4.0.0-extended.12'");
 const pilot = [
  "        visualLabV1 {",
  "            initWith debug",
  "            applicationIdSuffix '.visual.lab'",
  "            versionNameSuffix '-VISUAL-LAB-V1'",
  "        }",
  ""
 ].join('\n');
 assert.equal(local(build).replace(pilot, ''), local(build).includes('versionCode 37') ? rc : expected);
 // Only the extension of a bounded, imported wallpaper may change.
 assert.equal(local(main+'ConfigStore.java').replace('(?:jpg|png)','jpg').replace('||BundledWallpapers.contains(w)',''), pinned(main+'ConfigStore.java'));
 // F03 extends only the visual wallpaper zoom bound. Preserve all other legacy state behavior.
 assert.equal(local(main+'VisualLabState.java').replace('wallpaperZoom=Math.max(100,Math.min(180,','wallpaperZoom=Math.max(100,Math.min(150,'), pinned(main+'VisualLabState.java'));
 assert.deepEqual(changed.filter(file => file !== main+'VisualLabState.java' && file !== main+'ConfigStore.java' && file !== main + 'VisualLabBackup.java' && file !== main + 'VehiclePanel.java' && file !== build).filter(file =>
  file.startsWith(main) && protectedMain.test(file.slice(main.length)) ||
  /^(?:app\/build\.gradle|build\.gradle|gradle\.properties|app\/src\/main\/AndroidManifest\.xml)$/.test(file)), []);
});

function withoutPresentation(source, windows) {
 for (const [from, to] of windows) {
  const start = source.indexOf(from);
  const end = source.indexOf(to, start + from.length);
  assert.ok(start >= 0 && end > start, from);
  source = source.slice(0, start) + source.slice(end);
 }
 return source;
}

test('La Activity conserva permisos, rutas OEM, persistencia y orden del ciclo de vida', () => {
 const file = main + 'NativeDriveActivity.java';
 const windows = [
  [' private boolean currentControl(', ' private void bindClick('],
  ['adminGps=null;pageHost=null;\n', '\n }\n private void render()'],
  ['    ImageView image=new ImageView(NativeDriveActivity.this);', '    TextView title=new TextView(NativeDriveActivity.this);'],
  [' private Bitmap compositionThumbnail(', ' private void editVisualHome('],
  ['  labView=new VisualLabView(this,labPresenter);FrameLayout canvas=', '\n  final VisualLabView openedView'],
  [' private void wallpaperTile(', ' private void chooseLayoutWallpaper('],
  [' private void previewWallpaper()', '  for(int i:PageIndicators.window('],
  ['  if(action==MotionEvent.ACTION_DOWN)', '  if(modularHome!=null&&modularHome.touch(e))']
 ];
 // Keep the entire drawer and its launch callbacks protected separately.
 const drawer = source => source.slice(source.indexOf(' void showApps()'), source.indexOf(' @Override public boolean dispatchTouchEvent'));
 // Only these exact editor gates are allowed. Compare the remaining callbacks byte for byte.
 // Only the reviewed gallery menu differs. The rest of the Activity still compares to Code35.
 const menu = source => source.slice(source.indexOf(' private void compositionOptions('),
                                     source.indexOf(' private void previewComposition('));
 // Code37 moves the G panel into a second parent. Keep its commands and engine callbacks identical.
 const code36 = '7f31ba8d1d453c474ffa7248e4242abda9cc3d9a';
 const current = execFileSync('git', ['show', code36 + ':' + file], {cwd: root, encoding: 'utf8'});
 const candidate = local(file);
 const withoutHomeVisibilityFilter = candidate.replace(
  'if(AppRepository.homeEntry(this,target,inventory)==null)continue;', '');
 assert.equal(digest(withoutHomeVisibilityFilter), 'b6dfa049e840559259c19f6b1e2aed687c5fc30aab8dd41899ce476f9a6f72bb');
 const block = (source, from, to) => {
  const start = source.indexOf(from), end = source.indexOf(to, start);
  assert.ok(start >= 0 && end > start, from);
  return source.slice(start, end);
 };
 const controls = block(candidate, '  FrameLayout card=new FrameLayout(this);card.setBackground(panel(0xf00a1928', '\n }\n View gPanel()')
  .replaceAll('openWidgetMedia(gSnapshot)','mediaPanel.openCurrent(gSnapshot)')
  .replaceAll('place(parent,','place(root,').replaceAll('=gText(parent,','=text(').replaceAll('button(parent,','button(');
 assert.equal(controls, block(current,'  FrameLayout card=new FrameLayout(this);card.setBackground(panel(0xf00a1928','\n  gps(738'));
 // RC3 changes only the audited navigation entry points. The full pin above
 // still protects the current Activity. Keep comparing untouched engines to Code36.
 const rc2 = execFileSync('git', ['show', 'cd5f5c5dcf08d1bc66bb039e4bdc844e62afd43f:' + file],
  {cwd: root, encoding: 'utf8'});
 const beforeNavigation = [
  [' @Override protected void onNewIntent(', ' @Override protected void onResume('],
  [' @Override public void onBackPressed()', ' @Override protected void onSaveInstanceState('],
  [' private void cancelSettings()', ' private void pickWallpaper()']
 ].reduce((source, [from, to]) => source.replace(block(source,from,to),block(rc2,from,to)), withoutHomeVisibilityFilter)
  .replace('else if(labView!=null&&!hasUnsavedDashboard())labView.close();', 'else if(labView!=null)labView.close();')
  .replace('if(key==KeyEvent.KEYCODE_ESCAPE&&!event.isCanceled()){onBackPressed();return true;}', '')
  .replace('favoritesOnly=!favoritesOnly;selectedGroup="";showApps();', 'favoritesOnly=!favoritesOnly;showApps();')
  .replace('selectedGroup=n==0?"":names.get(n-1);favoritesOnly=false;showApps();',
   'selectedGroup=n==0?"":names.get(n-1);showApps();');
 // Undo only the measured hit-area adjustments before the byte comparisons.
 const normalized = beforeNavigation
  .replace('state.oemType>=0?HomeMedia.heading(state.source)','state.oemType>=0?state.source')
  .replace('private void pickWallpaper(){pickImage(64);}\n private void pickImage(int request){','private void pickWallpaper(){')
  .replace('startActivityForResult(intent,request)','startActivityForResult(intent,64)')
  .replace('if((request!=64&&request!=65)||','if(request!=64||')
  .replace('   else if(request==65)Toast.makeText(this,"Disponible en Foto del vehículo · selecciona el perfil en el editor",Toast.LENGTH_LONG).show();\n','')
  .replace('if(request==64&&name!=null)previewWallpaper();','if(name!=null)previewWallpaper();')
  .replace('left+100,540,width-200,56','left+100,550,width-200,40')
  .replace('prev,new LinearLayout.LayoutParams(48,48)','prev,new LinearLayout.LayoutParams(48,40)')
  .replace('next,new LinearLayout.LayoutParams(48,48)','next,new LinearLayout.LayoutParams(48,40)')
  .replace('dots.addView(d,new LinearLayout.LayoutParams(48,48)','dots.addView(d,new LinearLayout.LayoutParams(38,40)');
 for (const [from,to] of [
  [' @Override protected void onNewIntent(', ' @Override protected void onSaveInstanceState('],
  [' private void updateG(){', ' String visualGpsStatus()'],
  [' private void refreshTripTracking()', ' private void drawSettings()'],
  [' private void toggleGps()', ' private void saveSettings()'],
  [' private void cancelSettings()', ' // Test hooks']
 ]) assert.equal(block(normalized,from,to),block(current,from,to));
 assert.equal(drawer(normalized),drawer(current));
 // Retain all Code36-to-Code35 comparisons below.
 assert.equal(digest(menu(current)), '01ca9d39e2b33fdd6e3139deea0ecb49b84eea8e4528ef960c0485c9947b1d15');
 const live = current.replace(menu(current), menu(pinned(file)));
 const gates = [
  [' boolean dashboardEditing(){return labView!=null&&labView.dashboardEditing();}\n', ''],
  ['if(dashboardEditing()){labView.cancelDashboard();return;}', ''],
  ['if(!dashboardEditing()&&labView==owner', 'if(labView==owner'],
  ['if(!dashboardEditing()&&labView==owner', 'if(labView==owner'],
  ['view->{if(view.isAttachedToWindow()&&!dashboardEditing())showApps();}', 'view->showApps()'],
  ['  HomeAppStrip[] strip=new HomeAppStrip[1];\n  strip[0]=new HomeAppStrip', '  return new HomeAppStrip'],
  ['if(strip[0].isAttachedToWindow()&&!dashboardEditing()&&labView==owner', 'if(labView==owner'],
  ['if(strip[0].isAttachedToWindow()&&!dashboardEditing()&&labView==owner', 'if(labView==owner'],
  ['  return strip[0];\n', '']
 ];
 const guarded = gates.reduce((source, [gate, original]) => {
  assert.ok(source.includes(gate), gate);
  return source.replace(gate, original);
 }, live);
 const activity = guarded.replace(/this::wallpaperThumbnailId/g, "this::visualWallpaperThumbnail")
  .replace("  AlertDialog[] gallery=new AlertDialog[1];\n", "")
  .replace("\n  gallery[0]=activeDialog;", "");
 const baseline = pinned(file).replace("wallpapers::thumbnail", "this::visualWallpaperThumbnail")
  .replace("private boolean blockedGesture;", "");
 assert.equal(drawer(activity), drawer(baseline));
 assert.equal(withoutPresentation(activity, windows), withoutPresentation(baseline, windows));
});

test('El importador conserva formato, validación y persistencia', () => {
 const file = main + 'WallpaperStore.java';
 const baseline = pinned(file);
 const implementation = local(file)
  .replace('   boolean transparent=VehiclePhotoLayer.hasTransparency(target);\n','')
  .replace('+(transparent?".png":".jpg")','+".jpg"')
  .replace('target.compress(transparent?Bitmap.CompressFormat.PNG:Bitmap.CompressFormat.JPEG','target.compress(Bitmap.CompressFormat.JPEG')
  .replace(' private WallpaperRenderer.Images images;', ' private final android.util.LruCache')
  .replace('if(images!=null)images.discard(name);', 'thumbnails.remove(name);')
  .replace('if(images!=null)images.close();', '');
 const windows = [[' private final android.util.LruCache', ' void importUri(']];
 assert.equal(withoutPresentation(implementation, windows), withoutPresentation(baseline, windows));
});
