// Picks the end-to-end jobs of a pull request: the ones whose suite is built from a module that changed.
// Usage: node e2e-matrix.mjs <e2e-scopes.json> <e2e-matrix.json>; the changed files come on stdin, one per line.
// Prints the matrix as JSON and writes it to the step output `matrix`.
import {appendFile, readFile} from 'node:fs/promises';

// Files that cannot change what an end-to-end suite does
const IGNORED = [/\.md$/, /^docs\//, /^(LICENSE|NOTICE)$/, /^\.github\/(?!scripts\/|e2e-matrix\.json$|workflows\/ci\.yml$)/];

function select({projects, scopes}, matrix, changedFiles) {
  const modules = projects.filter((dir) => dir !== '.').sort((a, b) => b.length - a.length);
  const touched = new Set();
  let everything = false;
  for (const file of changedFiles.filter((f) => f && !IGNORED.some((re) => re.test(f)))) {
    const module = modules.find((dir) => file.startsWith(`${dir}/`));
    // Core, the build logic, the Gradle files and the CI itself can change every suite
    if (module) {
      touched.add(module);
    } else {
      everything = true;
    }
  }
  if (everything) {
    return matrix;
  }
  return matrix.filter(({task}) => (scopes[task] ?? []).some((dir) => touched.has(dir)));
}

async function readStdin() {
  const chunks = [];
  for await (const chunk of process.stdin) {
    chunks.push(chunk);
  }
  return Buffer.concat(chunks).toString('utf8');
}

async function main([scopesFile, matrixFile]) {
  if (!scopesFile || !matrixFile) {
    throw new Error('Usage: node e2e-matrix.mjs <e2e-scopes.json> <e2e-matrix.json>');
  }
  const [scopes, matrix, changed] = await Promise.all([
    readFile(scopesFile, 'utf8').then(JSON.parse),
    readFile(matrixFile, 'utf8').then(JSON.parse),
    readStdin().then((text) => text.split('\n').map((f) => f.trim())),
  ]);
  const selected = JSON.stringify(select(scopes, matrix, changed));
  console.log(selected);
  if (process.env.GITHUB_OUTPUT) {
    await appendFile(process.env.GITHUB_OUTPUT, `matrix=${selected}\n`);
  }
}

try {
  await main(process.argv.slice(2));
} catch (e) {
  console.error(e.message);
  process.exit(1);
}
