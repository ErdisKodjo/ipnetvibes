import { readFileSync } from 'node:fs';
import { launch } from 'chrome-launcher';
import lighthouse from 'lighthouse';
import puppeteer from 'puppeteer-core';

const chromePath = '/usr/bin/chromium';
const pages = [
  'http://127.0.0.1:4200/connexion',
  'http://127.0.0.1:4200/inscription',
  'http://127.0.0.1:4200/mot-de-passe'
];
const axeSource = readFileSync(new URL('../node_modules/axe-core/axe.min.js', import.meta.url), 'utf8');

const navigateur = await puppeteer.launch({
  executablePath: chromePath,
  headless: true,
  args: ['--no-sandbox', '--disable-gpu']
});

for (const url of pages) {
  const page = await navigateur.newPage();
  await page.goto(url, { waitUntil: 'networkidle0', timeout: 30000 });
  await page.evaluate(axeSource);
  const violations = await page.evaluate(async () => {
    const resultat = await axe.run(document, { resultTypes: ['violations'] });
    return resultat.violations.map(violation => ({
      id: violation.id,
      impact: violation.impact,
      noeuds: violation.nodes.length,
      aide: violation.help
    }));
  });
  console.log(`AXE ${url} ${violations.length === 0 ? 'aucune violation' : JSON.stringify(violations)}`);
  await page.close();
}

await navigateur.close();

for (const url of pages) {
  const chrome = await launch({
    chromePath,
    chromeFlags: ['--headless=new', '--no-sandbox', '--disable-gpu']
  });
  const resultat = await lighthouse(url, {
    port: chrome.port,
    onlyCategories: ['performance', 'accessibility'],
    logLevel: 'error'
  });
  const performance = Math.round(resultat.lhr.categories.performance.score * 100);
  const accessibilite = Math.round(resultat.lhr.categories.accessibility.score * 100);
  console.log(`LIGHTHOUSE ${url} performance ${performance} accessibilite ${accessibilite}`);
  await chrome.kill();
}
