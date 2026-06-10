// Compile .vue files to .js for browser use
const fs = require('fs');
const path = require('path');
const compiler = require('@vue/compiler-sfc');

const viewsDir = path.join(__dirname, 'src', 'views');
const apiDir = path.join(__dirname, 'src', 'api');
const distDir = path.join(__dirname, 'dist');
const distViews = path.join(distDir, 'views');
const distApi = path.join(distDir, 'api');

// Create dist directories
if (!fs.existsSync(distDir)) fs.mkdirSync(distDir);
if (!fs.existsSync(distViews)) fs.mkdirSync(distViews);
if (!fs.existsSync(distApi)) fs.mkdirSync(distApi);

// Copy main.js and routes.js with path rewrites
const rewriteImports = (content) => {
    return content
        .replace(/from ['"]\.\/views\/(\w+?)['"]/g, "from './views/$1.js'")
        .replace(/from ['"]\.\/views\/(\w+?)\.vue['"]/g, "from './views/$1.js'")
        .replace(/from ['"]\.\/api\/index\.js['"]/g, "from './api/index.js'")
        .replace(/from ['"]\.\/designTokens['"]/g, "from './designTokens.js'")
        .replace(/from ['"]\.\/(\w+?)['"]/g, "from './$1.js'");
};

// Copy and transform JS files
['main.js', 'routes.js', 'designTokens.js'].forEach(f => {
    const src = path.join(__dirname, 'src', f);
    if (fs.existsSync(src)) {
        let content = fs.readFileSync(src, 'utf-8');
        content = rewriteImports(content);
        fs.writeFileSync(path.join(distDir, f), content);
        console.log('Copied ' + f);
    }
});

// Copy API files
const apiFiles = fs.readdirSync(apiDir);
apiFiles.forEach(f => {
    const src = path.join(apiDir, f);
    let content = fs.readFileSync(src, 'utf-8');
    content = rewriteImports(content);
    fs.writeFileSync(path.join(distApi, f), content);
    console.log('Copied api/' + f);
});

// Compile .vue files
const vueFiles = fs.readdirSync(viewsDir).filter(f => f.endsWith('.vue'));
vueFiles.forEach(f => {
    const src = path.join(viewsDir, f);
    const source = fs.readFileSync(src, 'utf-8');
    const { descriptor, errors } = compiler.parse(source);
    
    if (errors.length) {
        console.error('Error parsing ' + f + ':', errors);
        return;
    }

    // Extract script content
    let scriptContent = descriptor.script ? descriptor.script.content : descriptor.scriptSetup?.content || 'export default {}';
    
    // Extract template and compile it
    let renderCode = '';
    if (descriptor.template) {
        const result = compiler.compileTemplate({
            source: descriptor.template.content,
            filename: f,
            id: descriptor.styles.length > 0 ? 'data-v-' + f : undefined,
        });
        if (result.code) {
            renderCode = result.code;
        }
    }

    // Combine template render + script
    let output = '';
    
    // If using <script setup>, rewrite to options API or keep as is
    if (descriptor.scriptSetup) {
        // For <script setup>, we compile with the SFC compiler
        const { code } = compiler.compileScript(descriptor, { 
            id: f.replace('.vue', ''),
            isProd: false,
            templateOptions: {
                compilerOptions: {
                    mode: 'module'
                }
            }
        });
        output = code;
    } else {
        output = scriptContent;
    }

    // Add render function from template if available
    if (renderCode && !output.includes('render')) {
        // Inject render function
        output = output.replace(/export\s+default\s*{/, `$&\n  render: ${renderCode.replace('export function render', 'function render')},\n`);
    }

    // Rewrite imports
    output = rewriteImports(output);

    const outFile = path.join(distViews, f.replace('.vue', '.js'));
    fs.writeFileSync(outFile, output);
    console.log('Compiled ' + f + ' -> ' + outFile);
});

console.log('Done compiling!');
