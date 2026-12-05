// Fails unless every module of the BOM is on Maven Central, the ones this run publishes excepted.
// Usage: node check-bom-central.mjs <bom pom> [<artifact id released in this run>...]
import {readFile} from 'node:fs/promises';

const CENTRAL = (process.env.MAVEN_CENTRAL_URL || 'https://repo1.maven.org/maven2').replace(/\/$/, '');

// The managed dependencies of the generated BOM: <groupId>, <artifactId> and <version> in this order
export function modulesOf(pom) {
  return [...pom.matchAll(/<dependency>\s*<groupId>([^<]+)<\/groupId>\s*<artifactId>([^<]+)<\/artifactId>\s*<version>([^<]+)<\/version>/g)]
    .map(([, group, artifact, version]) => ({group, artifact, version}));
}

async function exists({group, artifact, version}) {
  const url = `${CENTRAL}/${group.replaceAll('.', '/')}/${artifact}/${version}/${artifact}-${version}.pom`;
  const res = await fetch(url, {method: 'HEAD'});
  if (res.status === 404) {
    return false;
  }
  if (!res.ok) {
    throw new Error(`Cannot query ${url}: HTTP ${res.status}`);
  }
  return true;
}

async function main([pomFile, ...released]) {
  if (!pomFile) {
    throw new Error('Usage: node check-bom-central.mjs <bom pom> [<artifact id released in this run>...]');
  }
  const modules = modulesOf(await readFile(pomFile, 'utf8'));
  if (modules.length === 0) {
    throw new Error(`No managed dependencies found in ${pomFile}`);
  }
  const missing = [];
  for (const module of modules.filter((m) => !released.includes(m.artifact))) {
    if (!(await exists(module))) {
      missing.push(`${module.group}:${module.artifact}:${module.version}`);
    }
  }
  if (missing.length > 0) {
    throw new Error(`The BOM names modules that are not on Maven Central, so it is not published: ${missing.join(', ')}`);
  }
  console.log(`All ${modules.length} modules of the BOM are on Maven Central or published by this run`);
}

if (import.meta.url === `file://${process.argv[1]}`) {
  main(process.argv.slice(2)).catch((e) => {
    console.error(e.message);
    process.exit(1);
  });
}
