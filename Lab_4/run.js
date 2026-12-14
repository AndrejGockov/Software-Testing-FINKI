#!/usr/bin/env node

const fs = require('fs');
const path = require('path');
const newman = require('newman');

// .env loader
const envFile = path.join(__dirname, '.env');
if (fs.existsSync(envFile)) {
    for (const line of fs.readFileSync(envFile, 'utf8').split(/\r?\n/)) {
        const m = line.match(/^\s*([A-Za-z_][A-Za-z0-9_]*)\s*=\s*(.*?)\s*$/);
        if (m && !line.trim().startsWith('#') && process.env[m[1]] === undefined) {
            process.env[m[1]] = m[2].replace(/^(['"])(.*)\1$/, '$2');
        }
    }
}

const token = process.env.GOREST_TOKEN || process.env.TOKEN;
if (!token) {
    console.error('Missing token: put GOREST_TOKEN=<your token> in .env (see .env).');
    process.exit(2);
}

const FILES = {users: 'GoRest-Users', posts: 'GoRest-Posts', comments: 'GoRest-Comments'};
// folder number prefixes needed by each scenario (besides 00 Setup and 99 Teardown)
const SCENARIOS = {
    'read': ['01'],
    'create-positive': ['02'],
    'create-negative': ['02', '03'],
    'update-positive': ['02', '04'],
    'update-negative': ['01', '02', '05'],
    'delete-negative': ['01', '02', '06'],
    'delete-positive': ['02', '07'],
};

const [collArg, scenArg] = process.argv.slice(2);
if (collArg && !FILES[collArg]) {
    console.error(`Unknown collection "${collArg}". Use: ${Object.keys(FILES).join(', ')}`);
    process.exit(2);
}
if (scenArg && !SCENARIOS[scenArg]) {
    console.error(`Unknown scenario "${scenArg}". Use: ${Object.keys(SCENARIOS).join(', ')}`);
    process.exit(2);
}
const names = collArg ? [collArg] : Object.keys(FILES);
const delay = Number(process.env.REQUEST_DELAY || 250);

const runOne = (name) => new Promise((resolve) => {
    const collection = require(path.join(__dirname, 'collections', `${FILES[name]}.postman_collection.json`));
    let folder;
    if (scenArg) {
        const prefixes = ['00', ...SCENARIOS[scenArg], '99'];
        folder = prefixes.map((p) => collection.item.find((f) => f.name.startsWith(p + ' ')).name);
    }
    console.log(`\n=== ${name.toUpperCase()} - ${scenArg || 'full run'} ===`);
    if (folder) console.log('Folders: ' + folder.join(' | '));
    const envVar = [{key: 'token', value: token, type: 'secret'}];
    if (process.env.BASE_URL) envVar.push({key: 'baseUrl', value: process.env.BASE_URL});
    newman.run({
        collection,
        environment: require(path.join(__dirname, 'GoRest.postman_environment.json')),
        envVar,
        folder,
        delayRequest: delay,
        timeoutRequest: 20000,
        reporters: ['cli', 'junit'],
        reporter: {junit: {export: path.join(__dirname, 'reports', `${name}-${scenArg || 'full'}.xml`)}},
    }, (err, summary) => {
        if (err) {
            console.error(err);
            return resolve(false);
        }
        resolve(summary.run.failures.length === 0);
    });
});

(async () => {
    let ok = true;
    for (const n of names) ok = (await runOne(n)) && ok;
    process.exit(ok ? 0 : 1);
})();
