import { readFileSync } from 'node:fs';
import { launch } from 'chrome-launcher';
import lighthouse from 'lighthouse';
import puppeteer from 'puppeteer-core';

const chromePath = '/usr/bin/chromium';
const base = 'http://127.0.0.1:4200';

// Écrans publics (accessibles sans session)
const pagesPubliques = [
  `${base}/connexion`,
  `${base}/inscription`,
  `${base}/mot-de-passe`
];

// Écrans authentifiés : une session factice est injectée dans sessionStorage
// (même format que SessionService, clé « ipnet.session »). Les appels API
// échouent mais l'interface rendue reste auditable (structure, contrastes,
// libellés, rôles ARIA). Le rôle détermine les écrans réellement atteignables
// via les guards (administration, statistiques) et le menu parent.
const ecransEtudiant = [
  `${base}/accueil`,
  `${base}/cours`,
  `${base}/bulletin`,
  `${base}/emploi`,
  `${base}/bibliotheque`,
  `${base}/fil`,
  `${base}/clubs`,
  `${base}/evenements`,
  `${base}/messages`,
  `${base}/annuaire`,
  `${base}/profil`,
  `${base}/parametres`,
  `${base}/notifications`
];

const ecransAdministration = [
  `${base}/admin`,
  `${base}/tableau`
];

const axeSource = readFileSync(new URL('../node_modules/axe-core/axe.min.js', import.meta.url), 'utf8');

async function auditer(navigateur, url, role) {
  const page = await navigateur.newPage();
  if (role) {
    await page.evaluateOnNewDocument(rol => {
      sessionStorage.setItem('ipnet.session', JSON.stringify({
        accessToken: 'audit',
        refreshToken: 'audit',
        expiresIn: 900,
        role: rol
      }));
    }, role);
  }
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

const navigateur = await puppeteer.launch({
  executablePath: chromePath,
  headless: true,
  args: ['--no-sandbox', '--disable-gpu']
});

for (const url of pagesPubliques) {
  await auditer(navigateur, url, null);
}
for (const url of ecransEtudiant) {
  await auditer(navigateur, url, 'ETUDIANT');
}
for (const url of ecransAdministration) {
  await auditer(navigateur, url, 'ADMINISTRATEUR');
}

await navigateur.close();

// Lighthouse reste limité aux écrans publics : les pages authentifiées
// déclenchent des appels API en erreur qui pénalisent la mesure de
// performance sans refléter l'application réelle.
for (const url of pagesPubliques) {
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
