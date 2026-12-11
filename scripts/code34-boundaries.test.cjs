// Salvaguarda de alcance visual; no sustituye pruebas Android ni físicas.
const test = require('node:test');
const assert = require('node:assert/strict');
const { execFileSync } = require('node:child_process');
const { readFileSync } = require('node:fs');
const path = require('node:path');
const root = path.resolve(__dirname, '..');
const base = '09d40aa039552a503298bce22920ea6898295783';
const main = 'app/src/main/java/com/ac8227l/drivehome/';
const protectedName = /^(?:MediaPanel|MediaPanelView|MediaCoordinator|MediaState|MediaProvider|MediaActions|MediaAccessOptions|MediaSafety|OemMediaObserver|OemMediaSnapshot|OemSessionAccessService|Jancar.*|GpsWorker|GpsSpeed|GpsReceptionStats|GpsQuality|DrivingRuntime|TripTrackingService)\.java$/;
test('Los motores, el selector y los servicios protegidos conservan code33', () => {
  const changed = execFileSync('git', ['diff', '--name-only', base, '--', main, 'app/src/main/AndroidManifest.xml'], { cwd: root, encoding: 'utf8' }).trim().split(/\r?\n/).filter(Boolean);
  const protectedChanges = changed.filter(p => p === 'app/src/main/AndroidManifest.xml' || p.startsWith(main + 'driving/') || (p.startsWith(main) && protectedName.test(p.slice(main.length))));
  assert.deepEqual(protectedChanges, []);
});
test('La interfaz visual conserva el contrato Host y el puente existente', () => {
  const view = readFileSync(path.join(root, main, 'VisualLabView.java'), 'utf8');
  const presenter = readFileSync(path.join(root, main, 'VisualLabPresenter.java'), 'utf8');
  assert.match(view, /interface Host\s*\{/);
  assert.match(presenter, /implements VisualLabView\.Host/);
  assert.match(presenter, /VehicleRepository/);
  assert.match(presenter, /MediaPanel/);
});
