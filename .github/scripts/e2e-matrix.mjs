// Picks the e2e jobs of a pull request whose suite is built from a changed module; the changed files come on stdin.
// Usage: node e2e-matrix.mjs <e2e-scopes.json> <e2e-matrix.json>; the matrix goes to stdout and the output `matrix`.
import {appendFile, readFile} from 'node:fs/promises';

// Files that cannot change what an end-to-end suite does
const IGNORED = [/\.md$/, /^docs\//, /^(LICENSE|NOTICE|\.gitignore|jitpack\.yml|mkdocs\.yml)$/, /^\.github\/(?!actions\/|scripts\/|e2e-matrix\.json$|workflows\/ci\.yml$)/];

function select({projects, scopes}, matrix, changedFiles) {
  const unknown = matrix.filter(({task}) => !(task in scopes)).map(({task}) => task);
  if (unknown.length > 0) {
    throw new Error(`No e2e suite named ${unknown.join(', ')}: fix .github/e2e-matrix.json or define the suite`);
  }
  const files = changedFiles.filter((f) => f);
  // No changed files (a failed diff) must not mean "nothing to test"
  if (files.length === 0) {
    return matrix;
  }
  const modules = projects.filter((dir) => dir !== '.').sort((a, b) => b.length - a.length);
  const touched = new Set();
  let everything = false;
  for (const file of files.filter((f) => !IGNORED.some((re) => re.test(f)))) {
    const module = modules.find((dir) => file.startsWith(`${dir}/`));
    // Core, the build logic, the Gradle files and the CI itself (also its composite actions) can change every suite
    if (module) {
      touched.add(module);
    } else {
      everything = true;
    }
  }
  if (everything) {
    return matrix;
  }
  return matrix.filter(({task}) => scopes[task].some((dir) => touched.has(dir)));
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
