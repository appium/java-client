// Picks the end-to-end jobs of a pull request: the ones whose suite is built from a module that changed.
// Usage: node e2e-matrix.mjs <e2e-scopes.json> <e2e-matrix.json>; the changed files come on stdin, one per line.
// Prints the matrix as JSON and, in CI, writes it to the `matrix` output.
import { readFileSync, appendFileSync } from 'node:fs';

// Files that cannot change what an end-to-end suite does
const IGNORED = [/\.md$/, /^docs\//, /^(LICENSE|NOTICE)$/, /^\.github\/(?!scripts\/|e2e-matrix\.json$|workflows\/ci\.yml$)/];

export function select({ projects, scopes }, matrix, changedFiles) {
  const modules = projects.filter((dir) => dir !== '.').sort((a, b) => b.length - a.length);
  const touched = new Set();
  let everything = false;
  for (const file of changedFiles.filter((f) => f && !IGNORED.some((re) => re.test(f)))) {
    const module = modules.find((dir) => file.startsWith(`${dir}/`));
    // Core, the build logic, the Gradle files and the CI itself can change every suite
    if (module) touched.add(module); else everything = true;
  }
  if (everything) return matrix;
  return matrix.filter(({ task }) => (scopes[task] ?? []).some((dir) => touched.has(dir)));
}

if (process.argv[1] === new URL(import.meta.url).pathname) {
  const [scopesFile, matrixFile] = process.argv.slice(2);
  const changed = readFileSync(0, 'utf8').split('\n').map((f) => f.trim());
  const matrix = JSON.stringify(select(
    JSON.parse(readFileSync(scopesFile, 'utf8')), JSON.parse(readFileSync(matrixFile, 'utf8')), changed));
  console.log(matrix);
  if (process.env.GITHUB_OUTPUT) appendFileSync(process.env.GITHUB_OUTPUT, `matrix=${matrix}\n`);
}
