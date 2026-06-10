const fs = require('fs');
const path = require('path');
const c = require('@vue/compiler-sfc');

const ROOT = __dirname;
const SRC = path.join(ROOT, 'src');
const VIEWS = path.join(SRC, 'views');
const DIST = path.join(ROOT, 'dist');

if (fs.existsSync(DIST)) fs.rmSync(DIST, { recursive: true });
['', 'views', 'api'].forEach(d => fs.mkdirSync(path.join(DIST, d)));

function compileVue(filePath) {
    let source = fs.readFileSync(filePath, 'utf-8');
    if (source.charCodeAt(0) === 0xFEFF) source = source.slice(1);
    const { descriptor } = c.parse(source);
    const id = path.basename(filePath, '.vue');

    // Compile script -> export default { setup() { ... } }
    const scriptOut = descriptor.scriptSetup
        ? c.compileScript(descriptor, { id, isProd: false }).content
        : (descriptor.script ? descriptor.script.content : 'export default {}');

    // Compile template
    let topPart = '', renderPart = '';
    if (descriptor.template) {
        const tpl = c.compileTemplate({
            source: descriptor.template.content,
            filename: filePath, id,
            compilerOptions: { mode: 'module' }
        });
        if (tpl.code) {
            // Split at 'export function render'
            const idx = tpl.code.indexOf('export function render');
            if (idx >= 0) {
                topPart = tpl.code.slice(0, idx).trim();
                renderPart = 'function render' + tpl.code.slice(idx + 'export function render'.length);
            }
        }
    }

    // Combine: topPart (imports + hoisted) + scriptOut (with render ref) + renderPart
    let output = '';
    if (topPart) output += topPart + '\n\n';

    // Add render: render to export default
    if (scriptOut.includes('export default') && renderPart) {
        const lastBrace = scriptOut.lastIndexOf('}');
        output += scriptOut.slice(0, lastBrace) + ',\n  render: render\n' + scriptOut.slice(lastBrace);
    } else {
        output += scriptOut;
    }

    if (renderPart) output += '\n\n' + renderPart;

    // Fix paths
    output = output
        .replace(/from ['"]\.\.\/api\/index['"]/g, "from './api/index.js'")
        .replace(/from ['"]\.\/api\/index['"]/g, "from '../api/index.js'")
        .replace(/from ['"]\.\.\/designTokens['"]/g, "from '../designTokens.js'");
    return output;
}

['App.vue', ...fs.readdirSync(VIEWS).filter(f => f.endsWith('.vue'))].forEach(f => {
    const fp = f === 'App.vue' ? path.join(SRC, f) : path.join(VIEWS, f);
    const js = compileVue(fp);
    const out = f === 'App.vue' ? path.join(DIST, 'App.js') : path.join(DIST, 'views', f.replace('.vue', '.js'));
    fs.writeFileSync(out, js);
    console.log(f + ' -> ' + path.basename(out));
});

// Copy JS with path rewrites
['main.js', 'routes.js', 'designTokens.js'].forEach(f => {
    let content = fs.readFileSync(path.join(SRC, f), 'utf-8');
    content = content.replace(/\.\/App\.vue/g, './App.js').replace(/\.\/views\/(\w+)\.vue/g, './views/$1.js');
    fs.writeFileSync(path.join(DIST, f), content);
});
fs.writeFileSync(path.join(DIST, 'api', 'index.js'), fs.readFileSync(path.join(SRC, 'api', 'index.js'), 'utf-8'));
console.log('Build complete');
