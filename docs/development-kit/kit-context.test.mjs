import assert from 'node:assert/strict'
import { spawnSync, execFileSync } from 'node:child_process'
import { cpSync, mkdirSync, mkdtempSync, rmSync, writeFileSync } from 'node:fs'
import { tmpdir } from 'node:os'
import { join } from 'node:path'
import { fileURLToPath } from 'node:url'
import test from 'node:test'

const source = fileURLToPath(new URL('../../', import.meta.url))
const script = 'docs/development-kit/kit-context.mjs'
const skills = [
  'drivehome-audit',
  'drivehome-build',
  'drivehome-context',
  'drivehome-handoff',
  'drivehome-recovery',
  'drivehome-visual',
]

function run(root, ...args) {
  return spawnSync(process.execPath, [join(root, script), ...args], {
    cwd: tmpdir(),
    encoding: 'utf8',
  })
}

function fixture(t) {
  const root = mkdtempSync(join(tmpdir(), 'drivehome-kit-test-'))
  t.after(() => rmSync(root, { recursive: true, force: true }))
  mkdirSync(join(root, 'docs/development-kit'), { recursive: true })
  cpSync(join(source, script), join(root, script))
  cpSync(join(source, '.agents'), join(root, '.agents'), { recursive: true })
  return root
}

test('check encuentra las seis skills publicadas y sus interfaces', () => {
  const result = run(source, 'check')
  assert.equal(result.status, 0, result.stderr)
  assert.deepEqual(JSON.parse(result.stdout).skills.map(({ name }) => name), skills)
})

test('context devuelve solo la skill solicitada y la revisión de su propio checkout', async (t) => {
  const root = fixture(t)
  const git = (...args) => execFileSync('git', args, {
    cwd: root,
    encoding: 'utf8',
    stdio: ['ignore', 'pipe', 'pipe'],
  }).trim()
  git('init', '--initial-branch=kit-test', '--template=')
  git('add', '.')
  git('-c', 'user.name=Kit Test', '-c', 'user.email=kit-test@example.invalid',
    'commit', '--no-gpg-sign', '-m', 'Fixture')
  const commit = git('rev-parse', 'HEAD')
  for (const name of skills) {
    await t.test(name, () => {
      const result = run(root, 'context', name)
      assert.equal(result.status, 0, result.stderr)
      const payload = JSON.parse(result.stdout)
      assert.deepEqual(payload.revision, { branch: 'kit-test', commit, dirty: false })
      assert.equal(payload.skill.name, name)
      assert.equal(payload.skill.path, `.agents/skills/${name}/SKILL.md`)
      assert.ok(payload.skill.procedure.length > 0)
      assert.equal(Object.hasOwn(payload, 'skills'), false)
      assert.equal(run(root, 'context', name).stdout, result.stdout)
    })
  }
  writeFileSync(join(root, 'untracked.txt'), '')
  assert.equal(JSON.parse(run(root, 'context', 'drivehome-audit').stdout).revision.dirty, true)
  git('switch', '--detach', commit)
  assert.equal(JSON.parse(run(root, 'context', 'drivehome-audit').stdout).revision.branch, null)
})

test('check rechaza metadatos de skill inválidos', (t) => {
  const root = fixture(t)
  writeFileSync(join(root, '.agents/skills/drivehome-audit/SKILL.md'), '---\nname: incorrecto\n---\n')
  const result = run(root, 'check')
  assert.equal(result.status, 1)
  assert.match(result.stderr, /drivehome-audit\/SKILL.md/)
})

test('check rechaza una interfaz ausente', (t) => {
  const root = fixture(t)
  rmSync(join(root, '.agents/skills/drivehome-audit/agents/openai.yaml'))
  const result = run(root, 'check')
  assert.equal(result.status, 1)
  assert.match(result.stderr, /drivehome-audit\/agents\/openai.yaml/)
})

test('context rechaza nombres ajenos al kit', () => {
  const result = run(source, 'context', '../../AGENTS.md')
  assert.equal(result.status, 1)
  assert.match(result.stderr, /Skill desconocida/)
  assert.equal(result.stdout, '')
})
