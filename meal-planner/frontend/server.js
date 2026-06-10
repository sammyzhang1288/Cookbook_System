const http = require('http');
const fs = require('fs');
const path = require('path');

const PORT = 5173;
const ROOT = __dirname;
const API_PROXY = 'http://localhost:8080';

const MIME = {
    '.html': 'text/html; charset=utf-8',
    '.js': 'application/javascript; charset=utf-8',
    '.css': 'text/css; charset=utf-8',
    '.json': 'application/json; charset=utf-8',
    '.vue': 'text/plain',
    '.png': 'image/png',
    '.jpg': 'image/jpeg',
    '.svg': 'image/svg+xml',
    '.ico': 'image/x-icon',
};

// Path mappings for bare module imports
const MODULE_MAP = {
    'vue': '/node_modules/vue/dist/vue.esm-browser.js',
    'vue-router': '/node_modules/vue-router/dist/vue-router.esm-browser.js',
    'axios': '/node_modules/axios/dist/axios.js',
};

function serveFile(res, filePath) {
    const ext = path.extname(filePath);
    res.setHeader('Content-Type', MIME[ext] || 'application/octet-stream');
    fs.createReadStream(filePath).pipe(res);
}

http.createServer((req, res) => {
    let url = req.url;

    // API proxy
    if (url.startsWith('/api/')) {
        const options = new URL(API_PROXY + url);
        options.method = req.method;
        options.headers = { ...req.headers };
        delete options.headers['host'];

        const proxyReq = http.request(options, (proxyRes) => {
            res.writeHead(proxyRes.statusCode, proxyRes.headers);
            proxyRes.pipe(res);
        });
        proxyReq.on('error', () => {
            res.writeHead(502, { 'Content-Type': 'application/json' });
            res.end(JSON.stringify({ error: 'Backend unavailable' }));
        });
        req.pipe(proxyReq);
        return;
    }

    // Resolve bare module imports
    if (MODULE_MAP[url.slice(1)]) {
        url = MODULE_MAP[url.slice(1)];
    }

    // Serve from src/ for source files
    let filePath;
    if (url === '/') {
        filePath = path.join(ROOT, 'index.html');
    } else if (url.startsWith('/src/') || url.startsWith('/node_modules/')) {
        filePath = path.join(ROOT, url);
    } else {
        // SPA fallback
        filePath = path.join(ROOT, 'index.html');
    }

    filePath = path.normalize(filePath);
    if (!filePath.startsWith(ROOT)) {
        res.writeHead(403);
        res.end('Forbidden');
        return;
    }

    fs.stat(filePath, (err, stats) => {
        if (err || !stats.isFile()) {
            serveFile(res, path.join(ROOT, 'index.html'));
            return;
        }
        serveFile(res, filePath);
    });
}).listen(PORT, () => {
    console.log('Frontend running at http://localhost:' + PORT);
});