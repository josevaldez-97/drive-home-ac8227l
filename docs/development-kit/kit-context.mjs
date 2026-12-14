import { execFileSync } from 'node:child_process'
import { readFileSync } from 'node:fs'
import { fileURLToPath } from 'node:url'

const rootUrl = new URL('../../', import.meta.url)
const root = fileURLToPath(rootUrl)
const skillsDir = '.agents/skills'
const skills = ['drivehome-context']
const documentation = '86f4f5be542cc7d3f97cb23c73b9a485ba10ff89'

function read(path) {
  return readFileSync(new URL(path, rootUrl), 'utf8')
    .replace(/\r\n/g, '\n')
}

function readSkill(name) {
  const path = `${skillsDir}/${name}/SKILL.md`
  const text = read(path)
  const frontmatter = /^---\n([\s\S]*?)\n---\n/.exec(text)
  const declaredName = frontmatter?.[1].match(/^name:[ \t]+(\S+)[ \t]*$/m)?.[1]
  const description = frontmatter?.[1].match(/^description:[ \t]+(\S[^\n]*)$/m)?.[1].trim()
  const procedure = frontmatter && text.slice(frontmatter[0].length).trim()
  if (declaredName !== name || !description || !procedure) {
    throw new Error(`${path} debe declarar su nombre, una descripción de una línea y un procedimiento.`)
  }
  return { name, path, description, procedure }
}

function check() {
  return skills.map(readSkill)
}

function git(...args) {
  return execFileSync('git', ['--no-optional-locks', ...args], {
    cwd: root,
    encoding: 'utf8',
    stdio: ['ignore', 'pipe', 'pipe'],
  }).trim()
}

function context(name) {
  if (!skills.includes(name)) {
    throw new Error(`Skill desconocida: ${name}. Usa check para ver las opciones.`)
  }
  return {
    revision: {
      branch: git('branch', '--show-current') || null,
      commit: git('rev-parse', 'HEAD'),
      dirty: Boolean(git('status', '--porcelain=v1', '--untracked-files=normal')),
    },
    skill: readSkill(name),
    references: {
      rules: 'AGENTS.md',
      contracts: documentation + ':docs/code38/13_F01_CONTRACTS.md',
      ownership: documentation + ':docs/code38/14_FILE_OWNERSHIP.md',
    },
  }
}

const [command, name, ...extra] = process.argv.slice(2)
try {
  let result
  if (command === 'check' && name === undefined) {
    result = { skills: check() }
  } else if (command === 'context' && name && extra.length === 0) {
    result = context(name)
  } else {
    throw new Error('Uso: node docs/development-kit/kit-context.mjs check | context <nombre-de-skill>')
  }
  console.log(JSON.stringify(result, null, 2))
} catch (error) {
  console.error(error.stderr?.trim() || error.message)
  process.exitCode = 1
}
