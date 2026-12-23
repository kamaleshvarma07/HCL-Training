const assert = require('node:assert/strict');
const fs = require('node:fs');
const snapshot = 'target/persistence-test.json';
const base = 'http://127.0.0.1:18232';

async function request(path, method = 'GET', body) {
    const result = await fetch(base + path, {
        method,
        headers: { Accept: 'application/json', 'Content-Type': 'application/json' },
        body: JSON.stringify(body)
    });
    assert.ok(result.ok, method + ' ' + path + ' returned ' + result.status);
    return result.status === 204 ? null : result.json();
}

async function run() {
    if (process.argv[2] === 'save') {
        // Remember both generated IDs outside the running application.
        const author = 'Writer-' + Date.now();
        const first = await request('/books', 'POST', { title: 'River', author });
        const second = await request('/books', 'POST', { title: 'Sky', author });
        assert.equal(first.authorId, second.authorId);
        const updated = await request('/books/' + first.id, 'PATCH', { title: 'Ocean' });
        assert.equal(updated.title, 'Ocean');
        assert.equal(updated.author, author);
        fs.writeFileSync(snapshot, JSON.stringify([updated, second]));
        console.log('Saved two books. Restart the application before running verify.');
        return;
    }
    assert.equal(process.argv[2], 'verify');
    const [first, second] = JSON.parse(fs.readFileSync(snapshot));
    assert.deepEqual(await request('/books/' + first.id), first);
    const author = first.author.slice(1).toUpperCase();
    assert.deepEqual(await request('/books?author=' + author + '&title=CEa'), [first]);
    assert.deepEqual(await request('/books?author=' + author + 'missing'), []);
    const nested = '/authors/' + first.authorId + '/books';
    assert.deepEqual(await request(nested), [first, second]);
    // Only delete the test rows after confirming their identities.
    for (const book of [first, second]) await request('/books/' + book.id, 'DELETE');
    assert.deepEqual(await request(nested), []);
    console.log('Persistence, combined search, JPQL and deletion checks passed.');
}

run().catch(error => { console.error(error); process.exitCode = 1; });
