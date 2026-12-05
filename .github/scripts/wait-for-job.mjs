// Waits until one job of the current workflow run whose name starts with the given prefix has succeeded.
// Usage: node wait-for-job.mjs <name prefix>; fails if all of them finished and none succeeded (or on timeout).
// Needs GITHUB_TOKEN (actions: read), GITHUB_REPOSITORY and GITHUB_RUN_ID; GITHUB_API_URL and WAIT_INTERVAL_MS are optional.
const API = process.env.GITHUB_API_URL ?? 'https://api.github.com';
const INTERVAL_MS = Number(process.env.WAIT_INTERVAL_MS ?? 20_000);
const TIMEOUT_MS = Number(process.env.WAIT_TIMEOUT_MS ?? 60 * 60_000);

async function jobsOfTheRun(prefix) {
  const {GITHUB_TOKEN, GITHUB_REPOSITORY, GITHUB_RUN_ID} = process.env;
  const url = `${API}/repos/${GITHUB_REPOSITORY}/actions/runs/${GITHUB_RUN_ID}/jobs?per_page=100`;
  const res = await fetch(url, {headers: {Authorization: `Bearer ${GITHUB_TOKEN}`, Accept: 'application/vnd.github+json'}});
  if (!res.ok) {
    throw new Error(`${url}: ${res.status} ${await res.text()}`);
  }
  const {jobs} = await res.json();
  return jobs.filter((job) => job.name.startsWith(prefix));
}

async function main([prefix]) {
  if (!prefix) {
    throw new Error('Usage: node wait-for-job.mjs <name prefix>');
  }
  const deadline = Date.now() + TIMEOUT_MS;
  while (Date.now() < deadline) {
    const jobs = await jobsOfTheRun(prefix);
    const passed = jobs.find((job) => job.conclusion === 'success');
    if (passed) {
      console.log(`"${passed.name}" has passed, the others are not waited for`);
      return;
    }
    // The jobs of a matrix exist from the start of the run: none left to wait for means all of them failed
    if (jobs.length > 0 && jobs.every((job) => job.status === 'completed')) {
      throw new Error(`None of the "${prefix}*" jobs has passed: ${jobs.map((job) => `${job.name}: ${job.conclusion}`).join(', ')}`);
    }
    await new Promise((resolve) => setTimeout(resolve, INTERVAL_MS));
  }
  throw new Error(`No "${prefix}*" job has passed in ${TIMEOUT_MS / 60_000} minutes`);
}

try {
  await main(process.argv.slice(2));
} catch (e) {
  console.error(e.message);
  process.exit(1);
}
