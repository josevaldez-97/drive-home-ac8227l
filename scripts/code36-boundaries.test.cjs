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
const local = file => readFileSync(path.join(root, file), 'utf8');

test('Code35 conserva motores, datos, permisos, firma e identificador', () => {
 const changed = execFileSync('git', ['diff', '--name-only', base], {cwd: root, encoding: 'utf8'}).trim().split(/\r?\n/);
 assert.deepEqual(changed.filter(file =>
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
 const live = local(file);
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
  .replace(' private WallpaperRenderer.Images images;', ' private final android.util.LruCache')
  .replace('if(images!=null)images.discard(name);', 'thumbnails.remove(name);')
  .replace('if(images!=null)images.close();', '');
 const windows = [[' private final android.util.LruCache', ' void importUri(']];
 assert.equal(withoutPresentation(implementation, windows), withoutPresentation(baseline, windows));
});
