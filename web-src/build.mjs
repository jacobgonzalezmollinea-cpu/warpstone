import { build } from 'esbuild';
import { readFileSync, writeFileSync, mkdirSync, copyFileSync, cpSync, existsSync } from 'node:fs';
import { dirname, join } from 'node:path';
import { fileURLToPath } from 'node:url';

const aqui = dirname(fileURLToPath(import.meta.url));
const assets = join(aqui, '..', 'android', 'assets');

/* 1. El motor se incrusta como texto para que el HTML exportado sea autónomo. */
const runtime = readFileSync(join(aqui, 'runtime.js'), 'utf8');
mkdirSync(join(aqui, 'generado'), { recursive: true });
writeFileSync(join(aqui, 'generado', 'runtime-source.js'), 'export default ' + JSON.stringify(runtime) + ';\n');

/* 2. Bundle del editor. */
mkdirSync(assets, { recursive: true });
await build({
  entryPoints: [join(aqui, 'main.js')],
  bundle: true,
  minify: true,
  format: 'iife',
  target: ['chrome90'],
  outfile: join(assets, 'bundle.js'),
  logLevel: 'info'
});

/* 3. Copiar estáticos. */
const iconoApp = join(aqui, '..', 'android', 'res', 'mipmap-xxxhdpi', 'ic_launcher.png');
if (existsSync(iconoApp)) copyFileSync(iconoApp, join(assets, 'icono-app.png'));
copyFileSync(join(aqui, 'index.html'), join(assets, 'index.html'));
copyFileSync(join(aqui, 'estilos.css'), join(assets, 'estilos.css'));
copyFileSync(join(aqui, 'runtime.js'), join(assets, 'runtime.js'));

/* 4. Recursos de Blockly (cursores, iconos), para que no pida nada a internet. */
cpSync(join(aqui, '..', 'node_modules', 'blockly', 'media'), join(assets, 'media'), { recursive: true });
console.log('assets listos');
