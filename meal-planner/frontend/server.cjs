const http = require('http');
const fs = require('fs');
const path = require('path');

const PORT = 5173;
const ROOT = __dirname;
const DIST = path.join(ROOT, 'dist');
const MODULES = path.join(ROOT, 'node_modules');

const MIME = {
    '.html': 'text/html; charset=utf-8',
    '.js': 'application/javascript; charset=utf-8',
    '.css': 'text/css; charset=utf-8',
};

const MODULE_MAP = {
    'vue': 'vue/dist/vue.esm-browser.js',
    'vue-router': 'vue-router/dist/vue-router.esm-browser.js',
    'axios': 'axios/dist/esm/axios.js',
};

function sendFile(res, filePath) {
    const ext = path.extname(filePath);
    res.setHeader('Content-Type', MIME[ext] || 'application/octet-stream');
    fs.createReadStream(filePath).pipe(res);
}

function tryServe(res, filePath) {
    if (fs.existsSync(filePath)) { sendFile(res, filePath); return true; }
    return false;
}

http.createServer((req, res) => {
    const url = req.url;

    // API proxy
    if (url.startsWith('/api/') && !url.endsWith('.js') && !url.endsWith('.ts')) {
        const opts = new URL('http://localhost:8080' + url);
        opts.method = req.method;
        opts.headers = { ...req.headers };
        delete opts.headers['host'];
        const proxy = http.request(opts, (proxyRes) => {
            res.writeHead(proxyRes.statusCode, proxyRes.headers);
            proxyRes.pipe(res);
        });
        proxy.on('error', () => { res.writeHead(502); res.end('{}'); });
        req.pipe(proxy);
        return;
    }

    // Bare module imports: /vue, /vue-router, /axios
    const bare = MODULE_MAP[url.slice(1)];
    if (bare && tryServe(res, path.join(MODULES, bare))) return;

    // node_modules files
    if (url.startsWith('/node_modules/') && tryServe(res, path.join(ROOT, url))) return;

    // Compiled dist files
    if (url === '/') { sendFile(res, path.join(ROOT, 'index.html')); return; }
    const distFile = path.join(DIST, url.slice(1));
    if (tryServe(res, distFile)) return;

    // SPA fallback
    sendFile(res, path.join(ROOT, 'index.html'));
}).listen(PORT, () => console.log('Frontend: http://localhost:' + PORT));
