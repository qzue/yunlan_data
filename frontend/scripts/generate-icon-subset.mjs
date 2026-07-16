import { mkdir, readFile, readdir, writeFile } from 'node:fs/promises'
import path from 'node:path'
import { fileURLToPath } from 'node:url'

const root = path.resolve(path.dirname(fileURLToPath(import.meta.url)), '..')
const sourceRoot = path.join(root, 'src')
const sourceCollectionPath = path.join(root, 'node_modules/@iconify-json/ri/icons.json')
const outputPath = path.join(sourceRoot, 'assets/icons/ri-subset.json')
const supportedExtensions = new Set(['.vue', '.ts', '.tsx', '.js', '.json'])

async function sourceFiles(directory) {
  const entries = await readdir(directory, { withFileTypes: true })
  const files = await Promise.all(
    entries.map(async (entry) => {
      const absolutePath = path.join(directory, entry.name)
      if (entry.isDirectory()) return sourceFiles(absolutePath)
      if (absolutePath === outputPath || !supportedExtensions.has(path.extname(entry.name)))
        return []
      return [absolutePath]
    })
  )
  return files.flat()
}

const usedNames = new Set()
for (const file of await sourceFiles(sourceRoot)) {
  const source = await readFile(file, 'utf8')
  for (const match of source.matchAll(/ri:([a-z0-9-]+)/g)) usedNames.add(match[1])
}

const collection = JSON.parse(await readFile(sourceCollectionPath, 'utf8'))
const icons = {}
const aliases = {}
const missing = []

for (const name of [...usedNames].sort()) {
  if (collection.icons[name]) {
    icons[name] = collection.icons[name]
    continue
  }
  const alias = collection.aliases?.[name]
  if (!alias) {
    missing.push(name)
    continue
  }
  aliases[name] = alias
  if (collection.icons[alias.parent]) icons[alias.parent] = collection.icons[alias.parent]
}

if (missing.length) {
  throw new Error(`Remix Icon 图标不存在: ${missing.join(', ')}`)
}

const subset = {
  prefix: collection.prefix,
  width: collection.width,
  height: collection.height,
  icons,
  ...(Object.keys(aliases).length ? { aliases } : {})
}

await mkdir(path.dirname(outputPath), { recursive: true })
await writeFile(outputPath, `${JSON.stringify(subset, null, 2)}\n`)
console.log(
  `Generated ${Object.keys(icons).length} Remix icons in ${path.relative(root, outputPath)}`
)
