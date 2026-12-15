// One-time, deterministic import of the user's existing prototype photo bundle.
// Usage: node import-prototype-photos.js <prototype-root> <android-assets-dir>
const fs = require('fs');
const path = require('path');

const [sourceRoot, destination] = process.argv.slice(2);
if (!sourceRoot || !destination) throw new Error('Expected source root and Android assets directory');
const photos = require(path.resolve(sourceRoot, 'photo-sources.js')).photos;
if (Object.keys(photos).length !== 100) throw new Error('Expected exactly 100 prototype photos');
fs.mkdirSync(destination, { recursive: true });
const copied = new Set();
for (const [id, photo] of Object.entries(photos)) {
  for (const key of ['box', 'view']) {
    const value = photo[key];
    if (!Array.isArray(value) || value.length !== 4 || value.some(v => !Number.isInteger(v)) ||
        value[0] < 0 || value[1] < 0 || value[2] <= 0 || value[3] <= 0 ||
        value[0] + value[2] > photo.width || value[1] + value[3] > photo.height) {
      throw new Error(`Invalid ${key} bounds for ${id}`);
    }
  }
  const name = path.basename(photo.image);
  const source = path.resolve(sourceRoot, photo.image);
  if (!fs.existsSync(source)) throw new Error(`Missing photo: ${photo.image}`);
  if (!copied.has(name)) {
    fs.copyFileSync(source, path.join(destination, name));
    copied.add(name);
  }
  photo.image = name;
}
fs.writeFileSync(path.join(destination, 'photos.json'), JSON.stringify(photos));
fs.copyFileSync(path.resolve(sourceRoot, 'assets', 'SIGN_PHOTOS.md'), path.join(destination, 'SIGN_PHOTOS.md'));
console.log(`Imported ${Object.keys(photos).length} photo records and ${copied.size} image files`);
