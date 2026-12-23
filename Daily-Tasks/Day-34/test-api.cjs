const assert = require('node:assert/strict');
const base = 'http://127.0.0.1:18234/api/members';
const member = { name: 'Sam', email: 'sam@example.org' };

async function check(method, path, status, body) {
    const response = await fetch('http://127.0.0.1:18234' + path, {
        method,
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(body)
    });
    assert.equal(response.status, status, method + ' ' + path);
    console.log(method, path, status);
    return response;
}

async function run() {
    const path = new URL(base).pathname;
    const invalid = await check('POST', path, 400, { name: '', email: 'bad' });
    assert.equal((await invalid.json()).errors.length, 2);
    const created = await check('POST', path, 201, member);
    const location = created.headers.get('location');
    assert.equal(location, path + '/' + (await created.json()).id);
    await check('POST', path, 409, member);
    const page = await check('GET', path + '?page=0&size=1', 200);
    assert.equal((await page.json())[0].email, member.email);
    await check('PUT', location, 400, { name: ' ', email: member.email });
    const updated = await check('PUT', location, 200, { ...member, name: 'Lee' });
    assert.equal((await updated.json()).name, 'Lee');
    const read = await check('GET', location, 200);
    assert.equal((await read.json()).name, 'Lee');
    await check('DELETE', location, 204);
    await check('GET', location, 404);
}

run().catch(error => { console.error(error); process.exitCode = 1; });
