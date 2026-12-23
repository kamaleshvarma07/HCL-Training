const assert = require('node:assert/strict');
const spec = require('./openapi.json');
const base = 'http://127.0.0.1:18231';

async function get(path) {
    const response = await fetch(base + path);
    assert.equal(response.status, 200, path);
    return response;
}

async function run() {
    // Follow the UI redirect and check that Swagger loads the exported contract.
    const html = await (await get('/swagger-ui.html')).text();
    assert.match(html, /swagger-ui-bundle/);
    await get('/swagger-ui/swagger-ui-bundle.js');
    const config = await (await get('/v3/api-docs/swagger-config')).json();
    assert.equal(config.url, '/v3/api-docs');
    assert.deepEqual(await (await get(config.url)).json(), spec);
    console.log('Swagger UI, bundle, config and live OpenAPI match');

    // Run on a fresh server so the first book and author both have ID 1.
    const steps = [
        ['post', '/books', 201],
        ['get', '/books', 200],
        ['get', '/books/{id}', 200],
        ['get', '/authors/{id}/books', 200],
        ['put', '/books/{id}', 200],
        ['patch', '/books/{id}', 200],
        ['delete', '/books/{id}', 204]
    ];
    for (const [method, path, status] of steps) {
        const operation = spec.paths[path][method];
        assert.ok(operation.summary && operation.description && operation.responses[406]);
        const url = new URL(base + path.replace('{id}', '1'));
        for (const param of operation.parameters || []) {
            assert.ok(param.example);
            if (param.in === 'query') url.searchParams.set(param.name, param.example);
        }
        const body = operation.requestBody?.content['application/json'].example;
        if (['post', 'put', 'patch'].includes(method)) assert.ok(body);
        const response = await fetch(url, {
            method: method.toUpperCase(),
            headers: { Accept: 'application/json', 'Content-Type': 'application/json' },
            body: JSON.stringify(body)
        });
        assert.equal(response.status, status);
        const expected = operation.responses[status].content;
        if (status === 204) {
            assert.equal(await response.text(), '');
            assert.equal(expected, undefined);
        } else {
            assert.deepEqual(await response.json(), expected['application/json'].example);
            assert.ok(expected['application/xml'].example);
        }
        console.log(method, path, status);
    }

    // After deletion, compare actual problem bodies with the documented examples.
    for (const [method, path, status] of [['get', '/books/{id}', 404], ['post', '/books', 400]]) {
        const example = spec.paths[path][method].responses[status].content['application/problem+json'].example;
        const response = await fetch(base + example.instance, {
            method: method.toUpperCase(),
            headers: { 'Content-Type': 'application/json', Accept: 'application/json' },
            body: method === 'post' ? JSON.stringify({ title: '', author: 'Sam' }) : undefined
        });
        assert.equal(response.status, status);
        assert.deepEqual(await response.json(), example);
        console.log('ProblemDetail matches', status);
    }
}

run().catch(error => { console.error(error); process.exitCode = 1; });
