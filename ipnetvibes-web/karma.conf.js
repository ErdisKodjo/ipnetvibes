process.env.CHROME_BIN = process.env.CHROME_BIN || '/usr/lib/chromium/chromium';

module.exports = function (config) {
  config.set({
    basePath: '',
    frameworks: ['jasmine', '@angular-devkit/build-angular'],
    plugins: [
      require('karma-jasmine'),
      require('karma-chrome-launcher'),
      require('karma-jasmine-html-reporter'),
      require('karma-coverage'),
      require('@angular-devkit/build-angular/plugins/karma')
    ],
    // A16 — couverture exigée : la CI échoue sous le seuil, comme le JaCoCo
    // backend (70 %). Le reporter instrumente les fichiers de l'application
    // (le builder Angular exclut déjà les fichiers de spec).
    coverageReporter: {
      dir: require('path').resolve(__dirname, 'coverage/ipnetvibes-web'),
      subdir: '.',
      reporters: [
        { type: 'html' },
        { type: 'lcovonly' },
        { type: 'text-summary' }
      ],
      check: {
        global: {
          statements: 70,
          branches: 60,
          functions: 65,
          lines: 70
        }
      }
    },
    browsers: ['ChromiumHeadless'],
    customLaunchers: {
      ChromiumHeadless: {
        base: 'ChromeHeadless',
        flags: ['--no-sandbox', '--disable-gpu', '--disable-dev-shm-usage', '--disable-crash-reporter', '--user-data-dir=/tmp/karma-chrome']
      }
    },
    singleRun: true,
    restartOnFileChange: false
  });
};
