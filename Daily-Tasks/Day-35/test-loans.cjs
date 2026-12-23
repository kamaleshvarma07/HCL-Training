const assert = require('node:assert/strict');
const base = 'http://127.0.0.1:18235';

async function call(method, path, status, body) {
    const result = await fetch(base + path, {
        method,
        headers: { 'Content-Type': 'application/json', Accept: 'application/json' },
        body: JSON.stringify(body)
    });
    assert.equal(result.status, status, method + ' ' + path);
    return status === 204 ? null : result.json();
}

async function run() {
    const author = 'Demo' + Date.now();
    const a = await call('POST', '/books', 201, { title: 'River', author });
    const b = await call('POST', '/books', 201, { title: 'Sky', author });
    const page = await call('GET', '/books?author=' + author + '&size=1&sort=title&direction=desc', 200);
    assert.deepEqual(page, [b]);
    await call('GET', '/books?size=0', 400);
    await call('GET', '/books?sort=unknown', 400);
    await call('POST', '/loans', 400, { bookIds: [] });
    await call('POST', '/loans', 204, { bookIds: [b.id] });
    await call('POST', '/loans', 409, { bookIds: [a.id, b.id] });
    const first = await call('GET', '/loans/' + a.id, 200);
    const second = await call('GET', '/loans/' + b.id, 200);
    assert.deepEqual(first, { id: a.id, borrowed: false, version: 0 });
    assert.deepEqual(second, { id: b.id, borrowed: true, version: 1 });
    console.log('After rollback:', first, second);
    await call('DELETE', '/books/' + a.id, 204);
    await call('DELETE', '/books/' + b.id, 204);
    console.log('12 HTTP checks passed');
}

run().catch(error => { console.error(error); process.exitCode = 1; });
