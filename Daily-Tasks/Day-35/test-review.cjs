const assert = require('node:assert/strict');
const base = 'http://127.0.0.1:18235';

async function check(path, status = 200) {
    const response = await fetch(base + path);
    assert.equal(response.status, status, path);
    return response;
}

async function run() {
    // Check that Swagger can locate the live contract and its JavaScript bundle.
    assert.match(await (await check('/swagger-ui.html')).text(), /swagger-ui-bundle/);
    await check('/swagger-ui/swagger-ui-bundle.js');
    const config = await (await check('/v3/api-docs/swagger-config')).json();
    const spec = await (await check(config.url)).json();
    const operations = {
        '/books': ['get', 'post'],
        '/books/{id}': ['get', 'put', 'patch', 'delete'],
        '/authors/{id}/books': ['get'],
        '/loans': ['post'],
        '/loans/{id}': ['get']
    };
    for (const [path, methods] of Object.entries(operations)) {
        for (const method of methods) {
            const op = spec.paths[path][method];
            assert.ok(op.summary && op.responses);
        }
    }
    for (const status of [204, 400, 404, 409]) {
        assert.ok(spec.paths['/loans'].post.responses[status]);
    }
    const error = await (await check('/books?size=0', 400)).json();
    assert.equal(error.errors[0].field, 'size');
    const missing = await (await check('/loans/0', 404)).json();
    assert.equal(missing.status, 404);
    const created = await fetch(base + '/books', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ title: 'Review', author: 'Reviewer' })
    });
    assert.equal(created.status, 201);
    const book = await created.json();
    const list = await (await check('/authors/' + book.authorId + '/books')).json();
    assert.ok(list.some(item => item.id === book.id && item.title === 'Review'));
    const removed = await fetch(base + '/books/' + book.id, { method: 'DELETE' });
    assert.equal(removed.status, 204);
    console.log('9 HTTP checks passed including Swagger, 9 documented operations, errors and nested lookup');
}

run().catch(error => { console.error(error); process.exitCode = 1; });
