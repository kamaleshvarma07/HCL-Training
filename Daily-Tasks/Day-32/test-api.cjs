const assert = require('node:assert/strict');
const base = 'http://127.0.0.1:18232';
let passed = 0;

// Check the HTTP status and the error contract on every rejected request.
async function request(method, path, body, status, fields = [], accept = 'application/json') {
    const response = await fetch(base + path, {
        method,
        headers: { 'Content-Type': 'application/json', Accept: accept },
        body: typeof body === 'string' ? body : JSON.stringify(body)
    });
    const raw = await response.text();
    assert.equal(response.status, status, method + ' ' + path + ' ' + raw);
    const data = raw && !raw.startsWith('<') ? JSON.parse(raw) : raw;
    if (status === 400 || status === 404) {
        assert.match(response.headers.get('content-type'), /^application\/problem\+json/);
        assert.equal(data.status, status);
        assert.equal(data.instance, path);
        assert.ok(data.title && data.type && data.detail);
        if (status === 400) {
            assert.deepEqual(data.errors.map(e => e.field).sort(), fields.sort());
            assert.ok(data.errors.every(e => e.message));
        }
    }
    console.log(++passed, method, path, status);
    return data;
}

async function run() {
    const book = { title: 'River', author: 'Sam', isbn: '978-0-306-40615-7' };
    const sample = await request('POST', '/books', { title: ' ', isbn: '9780306406158' },
        400, ['title', 'author', 'isbn']);
    console.log(JSON.stringify(sample));
    for (const isbn of ['123', '', '0-306-40615-3', '0000000000', '1234567890128']) {
        await request('POST', '/books', { ...book, isbn }, 400, ['isbn']);
    }
    await request('POST', '/books', { title: 'a'.repeat(201), author: 'b'.repeat(101) },
        400, ['title', 'author']);
    for (const body of ['{', undefined, [], { ...book, title: 5 }, { ...book, extra: true }]) {
        await request('POST', '/books', body, 400, ['body']);
    }
    await request('GET', '/books/abc', undefined, 400, ['id']);
    const created = await request('POST', '/books', book, 201);
    const path = '/books/' + created.id;
    assert.equal(created.isbn, book.isbn);
    await request('PUT', path, { author: 'Lee' }, 400, ['title']);
    await request('PATCH', path, { title: null, isbn: 'bad' }, 400, ['title', 'isbn']);
    await request('PATCH', path, { author: false }, 400, ['author']);
    await request('PATCH', path, {}, 400, ['body']);
    await request('PATCH', path, { id: 2 }, 400, ['body']);
    assert.deepEqual(await request('GET', path, undefined, 200), created);
    const updated = await request('PATCH', path, { isbn: '0-8044-2957-X' }, 200);
    assert.equal(updated.title, book.title);
    assert.equal(updated.isbn, '0-8044-2957-X');
    const xml = await request('GET', path, undefined, 200, [], 'application/xml');
    assert.match(xml, /<isbn>0-8044-2957-X<\/isbn>/);
    await request('PUT', path, { ...book, isbn: '0306406152' }, 200);
    await request('PUT', path, { title: 'Sea', author: 'Lee' }, 200);
    const matches = await request('GET', '/books?title=sea', undefined, 200);
    assert.ok(matches.some(b => b.id === created.id));
    await request('DELETE', path, undefined, 204);
    await request('GET', path, undefined, 404);
    console.log('Passed requests:', passed);
}

run().catch(error => { console.error(error); process.exitCode = 1; });
