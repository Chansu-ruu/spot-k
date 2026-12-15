# Third-party notices

## Three.js — 3D avatar renderer

The committed `avatar-3d.js` includes Three.js 0.186.1, bundled using esbuild 0.28.2. The original portrait geometry, procedural textures and customization code are in `avatar-model.js` and `avatar-3d-src.js`. No third-party character models or reference-image pixels are distributed.

Source: https://github.com/mrdoob/three.js
Documentation: https://threejs.org/docs/pages/WebGLRenderer.html

The MIT License

Copyright © 2010-2026 three.js authors

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in
all copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN
THE SOFTWARE.

## OCR dependencies

Ganpan uses unmodified packages installed by `npm ci`; their source, license files and bundled notices remain in `node_modules`. No API service or voice model from Typecast is included.

| Component | Pinned version | Declared license | Source |
| --- | --- | --- | --- |
| Tesseract.js | 7.0.0 | Apache-2.0 | https://github.com/naptha/tesseract.js |
| Tesseract.js-core | See package-lock.json | Apache-2.0 | https://github.com/naptha/tesseract.js-core |
| @tesseract.js-data/kor | 1.0.0 | MIT (npm package metadata) | https://github.com/naptha/tessdata |
| @tesseract.js-data/eng | 1.0.0 | MIT (npm package metadata) | https://github.com/naptha/tessdata |

The language packages distribute Tesseract trained data. Upstream model project and license: https://github.com/tesseract-ocr/tessdata (Apache-2.0). Preserve applicable upstream notices when bundling these models into a released application.

Tesseract.js's distribution also includes third-party dependency notices in `dist/tesseract.min.js.LICENSE.txt` and `dist/worker.min.js.LICENSE.txt`. Complete package versions are recorded in `package-lock.json`. When creating a deployment bundle, include each applicable license and these notices alongside the redistributed engine/model assets; this source checkout installs rather than commits the third-party binaries.

The English explanations in `sign-dictionary.js` are authored for this prototype; they are not copied from a commercial dictionary.
