import { execFileSync } from 'node:child_process'
import { readFileSync, readdirSync } from 'node:fs'
import { fileURLToPath } from 'node:url'

const rootUrl = new URL('../../', import.meta.url)
const root = fileURLToPath(rootUrl)
const skillsDir = '.agents/skills'
const skills = [
  'drivehome-audit',
  'drivehome-build',
  'drivehome-context',
  'drivehome-handoff',
  'drivehome-recovery',
  'drivehome-visual',
]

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
  const entries = readdirSync(new URL(`${skillsDir}/`, rootUrl), {
    withFileTypes: true,
  }).filter((entry) => entry.isDirectory() || entry.isSymbolicLink())
  const directories = entries.map((entry) => entry.name).sort()
  if (directories.join('\n') !== skills.join('\n') || entries.some((entry) => entry.isSymbolicLink())) {
    throw new Error(`Se esperaban estos seis directorios de skills en ${skillsDir}: ${skills.join(', ')}.`)
  }
  return skills.map((name) => {
    const { path } = readSkill(name)
    const interfacePath = `${skillsDir}/${name}/agents/openai.yaml`
    const metadata = read(interfacePath)
    if (!/^interface:[ \t]*$/m.test(metadata) ||
        !/^  display_name:[ \t]+\S/m.test(metadata) ||
        !/^  short_description:[ \t]+\S/m.test(metadata)) {
      throw new Error(`${interfacePath} debe declarar interface, display_name y short_description.`)
    }
    return { name, path, interfacePath }
  })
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
      index: 'docs/development-kit/README.md',
      nextTask: 'NEXT_TASK.md',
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
