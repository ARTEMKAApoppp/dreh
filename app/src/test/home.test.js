const assert = require('node:assert/strict');
const fs = require('node:fs');
const vm = require('node:vm');
const read = file => fs.readFileSync(`${__dirname}/../main/assets/${file}`, 'utf8');
const logic = vm.createContext({});
vm.runInContext(read('logic.js'), logic);
const catalog = Array.from(read('home.html').matchAll(/data-app="(\w+)"[^>]+data-key="([^"]+)"/g),
    ([, app, key]) => ({app, dataset: {key}}));
assert.deepEqual(logic.search(catalog, '').map(entry => entry.app),
    ['MAX', 'VK', 'DIAL', 'SBER', 'MKB', 'STORE', 'SERVICES', 'OZON', 'YANDEX']);
assert.equal(logic.search(catalog, 'вК')[0].app, 'VK');
assert.equal(logic.search(catalog, 'Google').length, 0);
assert.equal(logic.daysUntilJune(2026, 6, 11), 1);
assert.equal(logic.daysUntilJune(2026, 6, 12), 0);
assert.equal(logic.daysUntilJune(2026, 6, 13), 364);
for (const skip of [true, false]) {
    let expire;
    let count = 0;
    const finish = logic.scheduleIntro(() => count++, (handler, delay) => {
        assert.equal(delay, 3500);
        expire = handler;
        return 1;
    }, id => assert.equal(id, 1));
    if (skip) finish();
    assert.equal(count, Number(skip));
    expire();
    assert.equal(count, 1);
}
