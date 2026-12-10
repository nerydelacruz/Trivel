// «Dorita» estilo juguete — listo para animar.
// Archivo final: Y arriba, frente hacia +Z, origen en el suelo entre los ejes (metros).
// Internamente se modela con el frente hacia +X y luego se orienta.
const TOY_PRESETS = {
  // Colores tomados de las fotos de cada bus. pintura/pinturaTecho/pinturaFrente/decoDefensa/visera = detalles propios de cada camioneta.
  dorita: { nombre: 'Dorita', principal: 0x1E6274, secundario: 0xD9BE8A, techo: 0xF1E4C4, acento: 0xD9453B, capuchon: 'secundario', franja: 'principal', franjaTecho: 'principal', cofre: 'principal', ceja: 'principal',
    parrilla: 'barras', faro: 'redondo', defensa: { mat: 'principal' }, faldon: 'rojo', rack: 'principal', rin: 0xE3E5E8, emblema: 'rojo',
    pintura: [{ t: 'linea', c: '#1E6274', y: 1.335, h: 0.03 }, { t: 'linea', c: '#9B3E2E', y: 1.365, h: 0.018 }, { t: 'linea', c: '#9B3E2E', y: 1.545, h: 0.018 }, { t: 'linea', c: '#1E6274', y: 1.575, h: 0.03 }],
    pinturaFrente: [{ t: 'curva', c: '#D9BE8A', p: [[0.95, 1.62], [2.1, 1.56], [2.95, 1.5], [2.95, 1.3], [2.45, 1.36], [1.7, 1.44], [0.95, 1.46]] }],
    pinturaTecho: [{ t: 'linea', c: '#1E6274', y: 0.2, h: 0.05 }],
    visera: { texto: 'DORITA', fondo: '#1F2A44', colores: ['#F4C430', '#F08A24', '#E8452C'], borde: '#E8452C', estrellas: '#F4C430' },
    decoDefensa: [{ t: 'circulo', c: '#F7F5F0', x: 0.48, y: 0.66, r: 0.085 }, { t: 'circulo', c: '#D9453B', x: 0.48, y: 0.66, r: 0.06 }, { t: 'estrella', c: '#F7F5F0', x: 0.48, y: 0.66, r: 0.045 },
      { t: 'poly', c: '#F7F5F0', p: [[0.98, 0.58], [1.06, 0.66], [0.98, 0.74], [0.94, 0.74], [1.02, 0.66], [0.94, 0.58]] }, { t: 'poly', c: '#D9453B', p: [[0.9, 0.58], [0.98, 0.66], [0.9, 0.74], [0.86, 0.74], [0.94, 0.66], [0.86, 0.58]] }],
    letrero: { texto: 'DORITA', relleno: '#232A45', sombra: '#C8342C', ancho: 2.5 }, rotulo: { izq: 'ANTIGUA', der: 'GUATE' }, placa: 'C835BKQ' },
  esmeralda: { nombre: 'Esmeralda', principal: 0x23403F, secundario: 0x284947, techo: 0x23403F, acento: 0xE5352A, capuchon: 'principal', franja: 'acento', franjaTecho: 'acento', cofre: 'principal', ceja: 'acento',
    parrilla: 'rejilla', faro: 'cuadrado', defensa: { mat: 'cromo' }, faldon: 'cromo', rack: 'alu', rin: 0xE9EAEC, emblema: 'cromo', llamas: '#E5352A', foquitos: true, carga: true,
    pinturaFrente: [{ t: 'curva', c: '#E5352A', p: [[0.95, 1.6], [2.2, 1.56], [2.95, 1.48], [2.95, 1.22], [2.35, 1.38], [2.7, 1.12], [1.9, 1.3], [1.3, 1.08], [1.55, 1.38], [0.95, 1.3]] }],
    pinturaTecho: [{ t: 'curva', c: '#E5352A', p: [[0.75, 0.06], [-0.6, 0.03], [-2.55, 0.16], [-0.9, 0.12], [-1.9, 0.3], [-0.1, 0.19], [0.75, 0.2]] }],
    letrero: { texto: 'ESMERALDA', relleno: '#F4C430', sombra: '#E5352A', contorno: '#1b1d22', ancho: 3.2 }, rotulo: { centro: 'ESMERALDA', fondo: '#F4C430', texto: '#B8241C' }, placa: null },
  azul: { nombre: 'Azul_Antigua', principal: 0x1D4384, secundario: 0x1D4384, techo: 0x1D4384, acento: 0xE3DFA6, capuchon: 'acento', franja: 'acento', franjaTecho: 'acento', cofre: 'principal', ceja: 'acento',
    parrilla: 'horizontal', faro: 'redondo', defensa: { mat: 'cromo' }, faldon: null, rack: 'oscuro', rin: 0xE3E5E8, emblema: 'cromo', bandaCromo: { y0: 1.3, y1: 1.58 },
    pintura: [{ t: 'linea', c: '#E3DFA6', y: 0.98, h: 0.03 }, { t: 'linea', c: '#E3DFA6', y: 1.08, h: 0.03 }, { t: 'linea', c: '#E3DFA6', y: 1.2, h: 0.03 }],
    pinturaFrente: [{ t: 'curva', c: '#E3DFA6', p: [[0.95, 1.6], [2.2, 1.55], [2.95, 1.47], [2.95, 1.4], [2.2, 1.48], [0.95, 1.53]] }],
    visera: { texto: 'ANTIGUA', fondo: '#16306A', colores: ['#F4C430', '#E8452C', '#7FD3F0'], borde: '#E3DFA6' },
    decoDefensa: [{ t: 'curva', c: '#E8452C', p: [[0.55, 0.6], [0.98, 0.58], [1.06, 0.66], [0.98, 0.74], [0.55, 0.72], [0.8, 0.66]] }, { t: 'curva', c: '#F4C430', p: [[0.62, 0.63], [0.94, 0.62], [0.99, 0.66], [0.94, 0.7], [0.62, 0.69], [0.8, 0.66]] }],
    letrero: { texto: 'ANTIGUA', relleno: '#E8452C', sombra: '#F0C53A', ancho: 2.6 }, rotulo: { izq: 'ANTIGUA', der: 'GUATE' }, placa: 'C977BPK' },
  norma: { nombre: 'Norma', principal: 0xE2321F, secundario: 0x16702E, techo: 0x16702E, acento: 0xE2321F, metalico: ['secundario', 'techo'], metal: { metalness: 0.35, roughness: 0.3 }, falda: 'oscuro', capuchon: 'principal', franja: 'cromo', franjaTecho: 'principal', cofre: 'secundario', ceja: 'principal',
    parrilla: 'escudo', faro: 'redondo', faroY: 1.1, defensa: { mat: 'acento', alta: true }, faldon: null, rack: 'oscuro', rin: 0xF4F4F2, emblema: 'rojo', bandaCromo: { y0: 1.42, y1: 1.6 },
    pintura: [{ t: 'poly', c: '#E2321F', p: [[-2.95, 0.72], [-2.95, 1.4], [0.45, 1.1], [0.6, 1.0], [0.6, 0.72]] }, { t: 'linea', c: '#E2321F', y: 1.335, h: 0.02 }],
    pinturaFrente: [{ t: 'curva', c: '#E2321F', p: [[0.95, 1.58], [2.2, 1.53], [2.95, 1.44], [2.95, 1.38], [2.2, 1.47], [0.95, 1.52]] }, { t: 'curva', c: '#E2321F', p: [[1.3, 0.62], [1.3, 0.75], [2.95, 0.75], [2.95, 0.62]] }],
    visera: { texto: 'ANTIGUA GUATE', fondo: '#1B2A24', colores: ['#F4C430', '#E8452C', '#F7F5F0', '#4FC3E8'], borde: '#E2321F' },
    letrero: { texto: 'NORMA', relleno: '#E8EAE6', sombra: '#E2321F', contorno: '#26302B', ancho: 1.9 }, rotulo: { izq: 'ANTIGUA', der: 'GUATE', fondo: '#2F7D4F', texto: '#F4EEDF' }, placa: 'C828BPK' },
  esperanza: { nombre: 'La_Esperanza', principal: 0x00535A, secundario: 0x00535A, techo: 0xB9C0C7, acento: 0xFF6A00, falda: 'oscuro', capuchon: 'principal', franja: 'principal', franjaTecho: 'principal', cofre: 'principal', ceja: 'principal',
    parrilla: 'rejilla', faro: 'cuadrado', defensa: { mat: 'cromo' }, faldon: 'acento', rack: 'oscuro', rin: 0xE9EAEC, emblema: 'cromo', bandaCromo: { y0: 1.3, y1: 1.58 }, llantaTecho: true,
    pintura: [{ t: 'linea', c: '#FF6A00', y: 1.29, h: 0.025 }],
    letrero: { texto: 'ESPERANZA', relleno: '#FF6A00', sombra: '#C0262B', contorno: '#1b1d22', ancho: 3.0 }, rotulo: { centro: 'LA ESPERANZA', fondo: '#1b1d22', texto: '#E0352B' }, placa: 'C445BCY' },
  patzunera: { nombre: 'Veloz_Patzunera', principal: 0xF2C641, secundario: 0xF2C641, techo: 0xF2C641, acento: 0xCC1A35, capuchon: 'secundario', franja: 'oscuro', franjaTecho: 'acento', cofre: 'principal', guardafango: 'acento', ceja: 'acento',
    parrilla: 'horizontal', faro: 'cuadrado', defensa: { mat: 'acento' }, faldon: null, tuboDefensa: true, rack: 'alu', rin: 0xE9EAEC, emblema: 'cromo',
    pintura: [
      { t: 'curva', c: '#CC1A35', p: [[-2.95, 1.34], [-1.0, 1.33], [0.25, 1.34], [0.5, 1.22], [0.25, 1.06], [-0.9, 1.12], [-2.95, 1.1]] },
      { t: 'curva', c: '#24284A', p: [[-1.6, 1.02], [-0.3, 1.0], [0.3, 0.98], [0.42, 0.84], [0.0, 0.84], [-1.1, 0.94]] },
      { t: 'poly', c: '#CC1A35', p: [[0.3, 1.78], [0.62, 1.78], [0.62, 0.72], [0.36, 0.72]] }],
    pinturaFrente: [{ t: 'curva', c: '#F2C641', p: [[0.95, 1.64], [2.2, 1.6], [2.95, 1.56], [2.95, 0.88], [2.65, 1.18], [2.1, 1.38], [1.4, 1.46], [0.95, 1.45]] }],
    pinturaTecho: [{ t: 'curva', c: '#CC1A35', p: [[0.8, 0.13], [-0.4, 0.1], [-2.6, 0.2], [-2.6, 0.26], [-0.4, 0.17], [0.8, 0.2]] }, { t: 'curva', c: '#24284A', p: [[0.8, 0.24], [0.2, 0.22], [-0.6, 0.3], [0.2, 0.29], [0.8, 0.3]] }],
    visera: { texto: 'ALEJANDRA', fondo: '#1F3B8C', colores: ['#F4C430', '#E8452C', '#FFFFFF', '#F08A24'], borde: '#CC1A35', estrellas: '#F4C430' },
    decoDefensa: [{ t: 'poly', c: '#1F5FB8', p: [[0.62, 0.58], [0.72, 0.58], [0.64, 0.66], [0.72, 0.74], [0.62, 0.74], [0.54, 0.66]] }, { t: 'poly', c: '#F08A24', p: [[0.74, 0.6], [0.84, 0.6], [0.78, 0.66], [0.84, 0.72], [0.74, 0.72], [0.68, 0.66]] },
      { t: 'estrella', c: '#F7F5F0', x: 0.36, y: 0.66, r: 0.045 }, { t: 'estrella', c: '#F7F5F0', x: 1.0, y: 0.7, r: 0.035 }],
    letrero: { texto: 'VELOZ PATZUNERA', relleno: '#1C6FA0', sombra: '#CC1A35', contorno: '#F7F5F0', ancho: 3.4 }, rotulo: { izq: 'PATZUN', der: 'GUATE', fondo: '#F4EEDF', texto: '#CC1A35' }, placa: 'C296BMP' },
  sanantonio: { nombre: 'San_Antonio', principal: 0xEE8A2C, secundario: 0xF2F2EE, techo: 0xE4E6E8, acento: 0x1C1E22, falda: 'acento', capuchon: 'principal', franja: 'acento', franjaTecho: 'principal', cofre: 'principal', ceja: 'acento',
    parrilla: 'malla', faro: 'cuadrado', defensa: { mat: 'oscuro' }, faldon: 'principal', rack: 'alu', rin: 0xE9EAEC, emblema: 'cromo',
    pintura: [{ t: 'linea', c: '#7A2A26', y: 1.76, h: 0.06 }, { t: 'linea', c: '#9AA0A6', y: 1.58, h: 0.05 }, { t: 'linea', c: '#7A2A26', y: 1.345, h: 0.03 }],
    decoDefensa: [{ t: 'poly', c: '#E1251B', p: [[0.62, 0.58], [0.72, 0.58], [0.8, 0.66], [0.72, 0.74], [0.62, 0.74], [0.7, 0.66]] }, { t: 'poly', c: '#F7F5F0', p: [[0.46, 0.6], [0.54, 0.6], [0.6, 0.66], [0.54, 0.72], [0.46, 0.72], [0.52, 0.66]] }, { t: 'poly', c: '#EE8A2C', p: [[0.94, 0.58], [1.06, 0.58], [1.06, 0.6], [0.94, 0.6]] }],
    letrero: { texto: 'San Antonio', relleno: '#E1251B', sombra: '#26292E', contorno: '#FFFFFF', ancho: 3.0 }, rotulo: { centro: 'SAN ANTONIO', fondo: '#F4EEDF', texto: '#E1251B' }, placa: 'C063BDV' },
  figueroa: { nombre: 'Figueroa', principal: 0xD21F1B, secundario: 0xD21F1B, techo: 0xF5C21B, acento: 0xF5C21B, falda: 'oscuro', capuchon: 'principal', franja: 'cromo', franjaTecho: 'acento', cofre: 'principal', ceja: 'acento',
    parrilla: 'rejilla', faro: 'redondo', defensa: { mat: 'cromo' }, faldon: 'oscuro', rack: 'oscuro', rin: 0xE9EAEC, emblema: 'rojo', ventanas: 'redondas', marcoVentana: 'acento', llantaTecho: true,
    pintura: [{ t: 'linea', c: '#F5C21B', y: 1.585, h: 0.05 }, { t: 'linea', c: '#E9EAEC', y: 1.45, h: 0.2 }, { t: 'linea', c: '#F5C21B', y: 1.315, h: 0.05 }, { t: 'linea', c: '#D21F1B', y: 1.555, h: 0.012 }, { t: 'linea', c: '#D21F1B', y: 1.345, h: 0.012 }],
    letrero: { texto: 'FIGUEROA', relleno: '#D21F1B', sombra: '#1F3B8C', ancho: 3.0 }, rotulo: { centro: 'CHIMALTENANGO', fondo: '#F5C21B', texto: '#B0120F' }, placa: null },
};
function buildToyBus(THREE, opts) {
  opts = opts || {};
  const C = Object.assign({}, TOY_PRESETS[opts.preset || 'dorita'], opts.config || {});
  if (opts.ligero) { // versión liviana: menos segmentos en curvas y biseles
    const B = THREE, k = (n, min) => Math.max(min, Math.round(n * 0.4));
    THREE = Object.assign({}, B, {
      ExtrudeGeometry: class extends B.ExtrudeGeometry { constructor(sh, o) { o = Object.assign({}, o); if (o.bevelSegments) o.bevelSegments = Math.min(o.bevelSegments, 2); o.curveSegments = k(o.curveSegments || 12, 4); super(sh, o); } },
      SphereGeometry: class extends B.SphereGeometry { constructor(r, w = 32, h = 16, ...rest) { super(r, k(w, 6), k(h, 4), ...rest); } },
      CylinderGeometry: class extends B.CylinderGeometry { constructor(a, b, h, rs = 32, ...rest) { super(a, b, h, k(rs, 8), ...rest); } },
      TorusGeometry: class extends B.TorusGeometry { constructor(r, t, rs = 12, ts = 48, ...rest) { super(r, t, k(rs, 5), k(ts, 12), ...rest); } },
      LatheGeometry: class extends B.LatheGeometry { constructor(pts, seg = 12, ...rest) { super(pts, k(seg, 16), ...rest); } },
      TubeGeometry: class extends B.TubeGeometry { constructor(path, ts = 64, r = 1, rs = 8, closed = false) { super(path, k(ts, 40), r, k(rs, 6), closed); } },
    });
  }
  if (opts.primary !== undefined) C.principal = opts.primary;
  if (opts.secondary !== undefined) C.secundario = opts.secondary;
  const FONT = 'Anton, Impact, "Arial Black", sans-serif';
  const phys = (color, name, o) => new THREE.MeshPhysicalMaterial(Object.assign({ color, name, roughness: 0.42, metalness: 0, clearcoat: 0.35, clearcoatRoughness: 0.25 }, o || {}));
  const std = (color, name, o) => new THREE.MeshStandardMaterial(Object.assign({ color, name, roughness: 0.5, metalness: 0 }, o || {}));
  const M = {
    principal: phys(C.principal, 'Color_principal'),
    secundario: phys(C.secundario, 'Color_secundario'),
    acento: phys(C.acento, 'Color_acento'),
    carga: std(0xE5C437, 'Carga', { roughness: 0.95 }),
    foquito: std(0xFFD95A, 'Foquitos', { emissive: 0xFFC21F, emissiveIntensity: 0.9, roughness: 0.3 }),
    techo: phys(C.techo, 'Color_techo'),
    oscuro: std(0x2C2F35, 'Gris_oscuro', { roughness: 0.55 }),
    interior: std(0x1E2228, 'Interior', { roughness: 0.8 }),
    cromo: std(0xffffff, 'Cromo', { metalness: 0.9, roughness: 0.18 }),
    alu: std(0xD5D9DE, 'Aluminio', { metalness: 0.55, roughness: 0.32 }),
    caucho: std(0x2A2C30, 'Caucho', { roughness: 0.78 }),
    rin: std(C.rin, 'Rin', { metalness: 0.3, roughness: 0.35 }),
    rojo: phys(0xE1251B, 'Rojo_detalle'),
    micaRoja: std(0xB8282B, 'Mica_roja', { emissive: 0x7a1012, emissiveIntensity: 0.35, roughness: 0.2 }),
    micaAmbar: std(0xF09A35, 'Mica_ambar', { emissive: 0xc0600e, emissiveIntensity: 0.35, roughness: 0.2 }),
    faro: std(0xFBF8EE, 'Faro', { emissive: 0xfff4d8, emissiveIntensity: 0.3, roughness: 0.1, metalness: 0.2 }),
    onAmbar: std(0xFFB347, 'Luz_encendida_ambar', { emissive: 0xFF9A1F, emissiveIntensity: 2.2, roughness: 0.3 }),
    onRoja: std(0xFF4A4A, 'Luz_encendida_roja', { emissive: 0xFF2020, emissiveIntensity: 2.2, roughness: 0.3 }),
  };

  // carrocería de acero pulido (Norma): el material sigue llamándose igual, solo cambia a metálico
  for (const k of C.metalico || []) Object.assign(M[k], { metalness: 0.88, roughness: 0.24, clearcoat: 0.6, clearcoatRoughness: 0.15 }, C.metal || {});
  const mat = (k) => (typeof k === 'string' ? M[k] : k);
  // ---------- utilidades ----------
  const staticG = new THREE.Group(); // piezas fijas de la carrocería, coordenadas absolutas (se unen al final)
  function put(geo, mat, x, y, z, parent) { const m = new THREE.Mesh(geo, mat); m.position.set(x || 0, y || 0, z || 0); (parent || staticG).add(m); return m; }
  function rrect(w, h, r, cx, cy) {
    cx = cx || 0; cy = cy || 0; r = Math.max(0.0005, Math.min(r, w / 2 - 1e-4, h / 2 - 1e-4)); const s = new THREE.Shape(), x = cx - w / 2, y = cy - h / 2;
    s.moveTo(x + r, y); s.lineTo(x + w - r, y); s.quadraticCurveTo(x + w, y, x + w, y + r); s.lineTo(x + w, y + h - r);
    s.quadraticCurveTo(x + w, y + h, x + w - r, y + h); s.lineTo(x + r, y + h); s.quadraticCurveTo(x, y + h, x, y + h - r);
    s.lineTo(x, y + r); s.quadraticCurveTo(x, y, x + r, y); return s;
  }
  // caja redondeada: extruida a lo largo de su dimensión menor, con bisel
  function rboxGeo(dx, dy, dz, r) {
    const d = [dx, dy, dz], ax = d.indexOf(Math.min(...d)), b = Math.min(r, d[ax] * 0.48);
    let sw, sh; if (ax === 0) { sw = dz; sh = dy; } else if (ax === 1) { sw = dx; sh = dz; } else { sw = dx; sh = dy; }
    const g = new THREE.ExtrudeGeometry(rrect(sw - 2 * b, sh - 2 * b, Math.max(0.001, r - b)), { depth: Math.max(0.0005, d[ax] - 2 * b), bevelEnabled: true, bevelThickness: b, bevelSize: b, bevelSegments: 4, curveSegments: 8 });
    g.translate(0, 0, -Math.max(0.0005, d[ax] - 2 * b) / 2);
    if (ax === 0) g.rotateY(Math.PI / 2); else if (ax === 1) g.rotateX(-Math.PI / 2);
    return g;
  }
  function rbox(x0, x1, y0, y1, z0, z1, r, mat, parent) { return put(rboxGeo(Math.abs(x1 - x0), Math.abs(y1 - y0), Math.abs(z1 - z0), r), mat, (x0 + x1) / 2, (y0 + y1) / 2, (z0 + z1) / 2, parent); }
  function tubeGeo(a, b, r) {
    const A = new THREE.Vector3(...a), B = new THREE.Vector3(...b), d = B.clone().sub(A);
    const g = new THREE.CylinderGeometry(r, r, d.length(), 14); g.applyQuaternion(new THREE.Quaternion().setFromUnitVectors(new THREE.Vector3(0, 1, 0), d.clone().normalize()));
    g.translate((A.x + B.x) / 2, (A.y + B.y) / 2, (A.z + B.z) / 2); return g;
  }
  function tube(a, b, r, mat) { return put(tubeGeo(a, b, r), mat); }
  function lensGeo(r, dir, flat) { const g = new THREE.SphereGeometry(r, 24, 12, 0, Math.PI * 2, 0, Math.PI / 2); g.scale(1, flat || 0.5, 1); g.rotateZ(dir > 0 ? -Math.PI / 2 : Math.PI / 2); return g; }
  function canvas(w, h, draw) { const c = document.createElement('canvas'); c.width = w; c.height = h; draw(c.getContext('2d'), w, h); return c; }
  function ctex(w, h, draw) { const t = new THREE.CanvasTexture(canvas(w, h, draw)); t.colorSpace = THREE.SRGBColorSpace; t.anisotropy = 8; return t; }
  function decalMat(name, tex, o) { return new THREE.MeshStandardMaterial(Object.assign({ name, map: tex, transparent: true, alphaTest: 0.4, roughness: 0.3 }, o || {})); }
  function plane(w, h, mat, x, y, z, rotY, parent) { const m = put(new THREE.PlaneGeometry(w, h), mat, x, y, z, parent); m.rotation.y = rotY || 0; return m; }
  const star = (g, cx, cy, r, col) => { g.fillStyle = col; g.beginPath(); for (let i = 0; i < 10; i++) { const a = -Math.PI / 2 + i * Math.PI / 5, rr = i % 2 ? r * 0.45 : r; g.lineTo(cx + Math.cos(a) * rr, cy + Math.sin(a) * rr); } g.closePath(); g.fill(); };

  // ---------- proporciones de juguete ----------
  const R = 0.62, FAX = 2.15, RAX = -1.85, CX = (FAX + RAX) / 2;
  const BX0 = -3.15, BX1 = 1.3, HW = 1.15, YB = 0.7, YS = 2.62, YT = 3.06, RC = 0.24;
  const FX0 = BX0 + RC, FX1 = BX1 - RC; // tramo plano de los costados
  const ZW = 1.03; // centro de las ruedas en z (sobresalen un poco, como juguete)
  function profile(yb, off) {
    off = off || 0; const hw = HW + off, yt = YT + off, ys = YS, s = new THREE.Shape();
    s.moveTo(-hw, yb); s.lineTo(hw, yb); s.lineTo(hw, ys);
    s.bezierCurveTo(hw, ys + 0.36, hw - 0.26, yt, hw - 0.78, yt); s.lineTo(-hw + 0.78, yt);
    s.bezierCurveTo(-hw + 0.26, yt, -hw, ys + 0.36, -hw, ys); s.closePath(); return s;
  }
  function extrudeX(shape, x0, x1, b, mat) {
    const g = new THREE.ExtrudeGeometry(shape, { depth: x1 - x0 - 2 * b, bevelEnabled: b > 0, bevelThickness: b, bevelSize: b, bevelSegments: 6, curveSegments: 24 });
    g.rotateY(Math.PI / 2); g.translate(x0 + b, 0, 0); return mat ? put(g, mat) : g;
  }
  function extrudeZ(shape, z0, depth, mat, bevel) {
    const g = new THREE.ExtrudeGeometry(shape, Object.assign({ depth, bevelEnabled: false, curveSegments: 28 }, bevel || {})); g.translate(0, 0, z0); return put(g, mat);
  }

  // ---------- carrocería: crema abajo, techo blanco arriba (misma pieza, se separa por altura) ----------
  {
    const g = extrudeX(profile(YB + RC, -RC), BX0, BX1, RC).toNonIndexed();
    const p = g.attributes.position, n = g.attributes.normal, uv = g.attributes.uv, top = [], low = [];
    for (let i = 0; i < p.count; i += 3) {
      let cy = 0, nx = 0; for (let k = 0; k < 3; k++) { cy += p.getY(i + k) / 3; nx += Math.abs(n.getX(i + k)) / 3; }
      (cy > YS + 0.001 && nx < 0.97 ? top : low).push(i);
    }
    const pick = (list) => { const P = [], N = [], U = []; for (const i of list) for (let k = 0; k < 3; k++) { P.push(p.getX(i + k), p.getY(i + k), p.getZ(i + k)); N.push(n.getX(i + k), n.getY(i + k), n.getZ(i + k)); U.push(uv.getX(i + k), uv.getY(i + k)); } const gg = new THREE.BufferGeometry(); gg.setAttribute('position', new THREE.Float32BufferAttribute(P, 3)); gg.setAttribute('normal', new THREE.Float32BufferAttribute(N, 3)); gg.setAttribute('uv', new THREE.Float32BufferAttribute(U, 2)); return gg; };
    put(pick(low), M.secundario); put(pick(top), M.techo);
  }
  // capuchones delantero y trasero (siguen la curva del techo)
  const capShape = (cut) => new THREE.Shape(profile(YB + RC, -RC + 0.014).getPoints(40).filter((q) => q.y >= cut));
  extrudeX(capShape(2.85), BX1 - 0.45, BX1 + 0.2, RC, mat(C.capuchon));
  extrudeX(capShape(2.85), BX0 - 0.16, BX0 + 0.45, RC, mat(C.capuchon));
  // faldón inferior en color principal (envuelve las esquinas)
  {
    const s = new THREE.Shape(); const y0 = YB + RC, y1 = 1.32 - RC; const hw = HW + 0.006 - RC;
    s.moveTo(-hw, y0); s.lineTo(hw, y0); s.lineTo(hw, y1); s.lineTo(-hw, y1); s.closePath();
    extrudeX(s, BX0 - 0.006, BX1 + 0.006, RC, mat(C.falda || 'principal'));
  }
  // franjas tipo píldora
  for (const s of [1, -1]) {
    rbox(FX0, FX1, 2.57, 2.66, s * HW, s * (HW + 0.014), 0.045, mat(C.franjaTecho));
    const stripeEnd = s > 0 ? 0.56 : FX1;
    rbox(FX0, stripeEnd, 1.6, 1.73, s * HW, s * (HW + 0.016), 0.065, mat(C.franja));
    if (C.bandaCromo) {
      const { y0, y1 } = C.bandaCromo, segs = y0 < 1.42 ? [[FX0, RAX - 0.86], [RAX + 0.86, stripeEnd]] : [[FX0, stripeEnd]];
      for (const [a, b] of segs) rbox(a, b, y0, y1, s * HW, s * (HW + 0.014), Math.min(0.06, (y1 - y0) / 2), M.cromo);
    }
  }

  // ---------- pasos de rueda traseros (hueco oscuro + ceja redonda) ----------
  const AR = 0.76;
  for (const s of [1, -1]) {
    const sh = new THREE.Shape(); const a = Math.asin((YB - R) / AR);
    sh.moveTo(RAX - AR * Math.cos(a), YB); sh.absarc(RAX, R, AR, Math.PI - a, a, true); sh.closePath();
    extrudeZ(sh, s > 0 ? HW + 0.007 : -HW - 0.009, 0.002, M.interior);
    const lip = put(new THREE.TorusGeometry(AR, 0.055, 14, 56, Math.PI - 2 * a), mat(C.ceja), RAX, R, s * (HW + 0.03)); lip.rotation.z = a;
  }

  // ---------- ventanas tipo píldora ----------
  const glassTex = ctex(128, 144, (g, w, h) => {
    g.clearRect(0, 0, w, h); g.save(); g.beginPath(); g.roundRect(0, 0, w, h, 44); g.clip();
    const gr = g.createLinearGradient(0, 0, 0, h); gr.addColorStop(0, '#6f8396'); gr.addColorStop(0.5, '#33414f'); gr.addColorStop(1, '#273340'); g.fillStyle = gr; g.fillRect(0, 0, w, h);
    g.fillStyle = 'rgba(255,255,255,0.18)'; g.beginPath(); g.moveTo(w * 0.18, 0); g.lineTo(w * 0.46, 0); g.lineTo(w * 0.06, h); g.lineTo(-w * 0.22, h); g.fill(); g.restore();
  });
  const glass = decalMat('Vidrio', glassTex, { roughness: 0.08, metalness: 0.2 });
  function ring(w, h, r, t) { const s = rrect(w + 2 * t, h + 2 * t, r + t); s.holes.push(rrect(w, h, r)); return s; }
  const WY = 2.13, WH = 0.62;
  const roundTex = ctex(128, 128, (g, w, h) => {
    g.clearRect(0, 0, w, h); g.save(); g.beginPath(); g.arc(64, 64, 63, 0, Math.PI * 2); g.clip();
    const gr = g.createLinearGradient(0, 0, 0, h); gr.addColorStop(0, '#6f8396'); gr.addColorStop(0.5, '#33414f'); gr.addColorStop(1, '#273340'); g.fillStyle = gr; g.fillRect(0, 0, w, h);
    g.fillStyle = 'rgba(255,255,255,0.18)'; g.beginPath(); g.moveTo(w * 0.2, 0); g.lineTo(w * 0.5, 0); g.lineTo(w * 0.1, h); g.lineTo(-w * 0.2, h); g.fill(); g.restore();
  });
  const roundGlass = decalMat('Vidrio_redondo', roundTex, { roughness: 0.08, metalness: 0.2 });
  function windowAt(xc, w, s, mat) {
    if (C.ventanas === 'redondas') {
      const r = 0.29; plane(2 * r, 2 * r, roundGlass, xc, WY, s * (HW + 0.008), s > 0 ? 0 : Math.PI);
      const rs = new THREE.Shape(); rs.absarc(0, 0, r + 0.05, 0, Math.PI * 2, false); const hole = new THREE.Path(); hole.absarc(0, 0, r, 0, Math.PI * 2, true); rs.holes.push(hole);
      const fr = extrudeZ(rs, s > 0 ? HW : -HW - 0.02, 0.02, M[C.marcoVentana || 'alu'], { bevelEnabled: true, bevelThickness: 0.012, bevelSize: 0.012, bevelSegments: 3 }); fr.position.x = xc; fr.position.y = WY;
      return;
    }
    plane(w, WH, mat || glass, xc, WY, s * (HW + 0.008), s > 0 ? 0 : Math.PI);
    const fr = extrudeZ(ring(w, WH, 0.2, 0.045), s > 0 ? HW : -HW - 0.02, 0.02, M.alu, { bevelEnabled: true, bevelThickness: 0.012, bevelSize: 0.012, bevelSegments: 3 });
    fr.position.x = xc; fr.position.y = WY;
    rbox(xc - w / 2 - 0.05, xc + w / 2 + 0.05, WY + WH / 2 + 0.07, WY + WH / 2 + 0.115, s * HW, s * (HW + 0.07), 0.022, M.techo);
  }
  const winX = [0.25, -0.45, -1.15, -1.85, -2.55];
  for (const s of [1, -1]) winX.forEach((x) => windowAt(x, 0.56, s));
  windowAt(0.85, 0.42, -1); // piloto

  // ---------- rótulo lateral DORITA ----------
  const L = C.letrero, LW = L.ancho || 2.5, LCX = Math.max(FX0 + LW / 2 + 0.05, -1.15 - (LW - 2.5) / 2);
  const sideTex = ctex(1024, 112, (g, w, h) => {
    const n = L.texto.length, step = Math.min(150, 900 / n), x0 = w / 2 - step * (n - 1) / 2, sx = Math.min(1.35, step / 100);
    g.font = 'italic 104px ' + FONT; g.textAlign = 'center'; g.textBaseline = 'middle'; g.lineJoin = 'round';
    L.texto.split('').forEach((ch, i) => { g.save(); g.translate(x0 + i * step, h / 2 + 4); g.scale(sx, 1); g.transform(1, 0, -0.2, 1, 0, 0);
      if (L.sombra) { g.fillStyle = L.sombra; g.fillText(ch, -4, 6); }
      if (L.contorno) { g.lineWidth = 9; g.strokeStyle = L.contorno; g.strokeText(ch, 0, 0); }
      g.fillStyle = L.relleno; g.fillText(ch, 0, 0); g.restore(); });
  });
  const sideMat = decalMat('Rotulo_lateral', sideTex);
  plane(LW, 0.25, sideMat, LCX, 1.455, HW + 0.022, 0);
  plane(LW, 0.25, sideMat, LCX, 1.455, -HW - 0.022, Math.PI);
  // ---------- pintura propia de cada bus (calcomanías horneadas en texturas) ----------
  // Elementos en metros: x a lo largo del bus (BX0 atrás … BX1 frente), y altura. Tipos:
  //  {t:'poly', c, p:[[x,y]…]}  polígono · {t:'curva', c, p:[…]} curva suave cerrada · {t:'linea', c, y, h, x0, x1} filete
  //  {t:'texto', c, x, y, s, txt, sombra, contorno} · {t:'estrella', c, x, y, r} · {t:'circulo', c, x, y, r}
  function paintItems(g, items, X0, X1, Y0, Y1, w, h) {
    const px = (x) => (x - X0) / (X1 - X0) * w, py = (y) => (Y1 - y) / (Y1 - Y0) * h, k = w / (X1 - X0);
    for (const it of items) {
      g.fillStyle = it.c; g.strokeStyle = it.c;
      if (it.t === 'poly' || it.t === 'curva') {
        const p = it.p.map(([x, y]) => [px(x), py(y)]); g.beginPath();
        if (it.t === 'poly') { p.forEach(([x, y], i) => (i ? g.lineTo(x, y) : g.moveTo(x, y))); }
        else { const n = p.length, mid = (a, b) => [(a[0] + b[0]) / 2, (a[1] + b[1]) / 2]; const m0 = mid(p[n - 1], p[0]); g.moveTo(...m0); for (let i = 0; i < n; i++) { const m = mid(p[i], p[(i + 1) % n]); g.quadraticCurveTo(p[i][0], p[i][1], m[0], m[1]); } }
        g.closePath(); g.fill();
      } else if (it.t === 'linea') {
        const x0 = px(it.x0 !== undefined ? it.x0 : X0 - 1), x1 = px(it.x1 !== undefined ? it.x1 : X1 + 1), yy = py(it.y), hh = it.h * k;
        g.beginPath(); g.roundRect(x0, yy - hh / 2, x1 - x0, hh, hh / 2); g.fill();
      } else if (it.t === 'estrella') star(g, px(it.x), py(it.y), it.r * k, it.c);
      else if (it.t === 'circulo') { g.beginPath(); g.arc(px(it.x), py(it.y), it.r * k, 0, Math.PI * 2); g.fill(); }
      else if (it.t === 'texto') {
        g.save(); g.font = (it.italic === false ? '' : 'italic ') + Math.round(it.s * k) + 'px ' + (it.fuente || FONT); g.textAlign = 'center'; g.textBaseline = 'middle'; g.lineJoin = 'round';
        const xs = px(it.x), ys = py(it.y), cols = Array.isArray(it.c) ? it.c : null; g.translate(xs, ys); g.scale(it.sx || 1, 1);
        const chars = it.txt.split(''), step = (it.paso || it.s * 0.62) * k, x0 = -step * (chars.length - 1) / 2;
        chars.forEach((ch, i) => { const x = x0 + i * step; if (it.sombra) { g.fillStyle = it.sombra; g.fillText(ch, x - it.s * k * 0.04, it.s * k * 0.07); }
          if (it.contorno) { g.lineWidth = it.s * k * 0.12; g.strokeStyle = it.contorno; g.strokeText(ch, x, 0); }
          g.fillStyle = cols ? cols[i % cols.length] : it.c; g.fillText(ch, x, 0); });
        g.restore();
      }
    }
  }
  const flipTex = (t) => { const c = t.clone(); c.wrapS = THREE.RepeatWrapping; c.repeat.x = -1; c.offset.x = 1; c.needsUpdate = true; return c; };
  // costados: zona bajo las ventanas
  if (C.pintura) {
    const X0 = FX0, X1 = FX1, Y0 = YB + 0.02, Y1 = 1.79, w = 1024, h = Math.round(1024 * (Y1 - Y0) / (X1 - X0));
    const side = (der) => { const t = ctex(w, h, (g) => {
      g.clearRect(0, 0, w, h); paintItems(g, C.pintura, X0, X1, Y0, Y1, w, h);
      const px = (x) => (x - X0) / (X1 - X0) * w, py = (y) => (Y1 - y) / (Y1 - Y0) * h, k = w / (X1 - X0);
      g.globalCompositeOperation = 'destination-out'; g.beginPath(); g.arc(px(RAX), py(R), (AR + 0.075) * k, 0, Math.PI * 2); g.fill();
      if (der) g.fillRect(px(0.62 - 0.035), 0, (1.08 - 0.62 + 0.07) * k, h);
      g.globalCompositeOperation = 'source-over'; }); return der ? t : flipTex(t); };
    plane(X1 - X0, Y1 - Y0, decalMat('Pintura_der', side(true)), (X0 + X1) / 2, (Y0 + Y1) / 2, HW + 0.0085, 0);
    plane(X1 - X0, Y1 - Y0, decalMat('Pintura_izq', side(false)), (X0 + X1) / 2, (Y0 + Y1) / 2, -HW - 0.0085, Math.PI);
  }
  // techo: tira curva que sigue el perfil, de costado a costado (v: 0 lado derecho … 1 lado izquierdo)
  if (C.pinturaTecho) {
    const X0 = BX0 + 0.42, X1 = BX1 - 0.42, o = 0.009, pts = [];
    const bz = (p0, p1, p2, p3, t) => { const u = 1 - t; return [u * u * u * p0[0] + 3 * u * u * t * p1[0] + 3 * u * t * t * p2[0] + t * t * t * p3[0], u * u * u * p0[1] + 3 * u * u * t * p1[1] + 3 * u * t * t * p2[1] + t * t * t * p3[1]]; };
    const ys = YS - 0.06; pts.push([HW, ys]);
    for (let i = 0; i <= 16; i++) pts.push(bz([HW, YS], [HW, YS + 0.36], [HW - 0.26, YT], [HW - 0.78, YT], i / 16));
    for (let i = 0; i <= 16; i++) pts.push(bz([-HW + 0.78, YT], [-HW + 0.26, YT], [-HW, YS + 0.36], [-HW, YS], i / 16));
    pts.push([-HW, ys]);
    const L = [0]; for (let i = 1; i < pts.length; i++) L.push(L[i - 1] + Math.hypot(pts[i][0] - pts[i - 1][0], pts[i][1] - pts[i - 1][1]));
    const P = [], U = [], I = [], nx = 24;
    for (let i = 0; i < pts.length; i++) {
      const a = pts[Math.max(0, i - 1)], b = pts[Math.min(pts.length - 1, i + 1)], tx = b[0] - a[0], ty = b[1] - a[1], tl = Math.hypot(tx, ty), nz = ty / tl, ny = -tx / tl;
      for (let j = 0; j <= nx; j++) { const x = X0 + (X1 - X0) * j / nx; P.push(x, pts[i][1] + ny * o, pts[i][0] + nz * o); U.push(j / nx, L[i] / L[L.length - 1]); }
    }
    for (let i = 0; i < pts.length - 1; i++) for (let j = 0; j < nx; j++) { const a = i * (nx + 1) + j, b = a + nx + 1; I.push(a, a + 1, b, a + 1, b + 1, b); }
    const g = new THREE.BufferGeometry(); g.setAttribute('position', new THREE.Float32BufferAttribute(P, 3)); g.setAttribute('uv', new THREE.Float32BufferAttribute(U, 2)); g.setIndex(I); g.computeVertexNormals();
    if (g.attributes.normal.getY(Math.floor(pts.length / 2) * (nx + 1)) < 0) { const nn = g.attributes.normal; for (let i = 0; i < nn.count; i++) nn.setXYZ(i, -nn.getX(i), -nn.getY(i), -nn.getZ(i)); }
    const w = 1024, h = 512, tex = ctex(w, h, (gg) => { gg.clearRect(0, 0, w, h); paintItems(gg, C.pinturaTecho, X0, X1, 1, 0, w, h); if (C.pinturaTechoEspejo !== false) paintItems(gg, C.pinturaTecho, X0, X1, 0, 1, w, h); });
    tex.flipY = false; const m = put(g, decalMat('Pintura_techo', tex, { side: THREE.DoubleSide }));
  }
  // guardafangos delanteros
  if (C.pinturaFrente) {
    const X0 = BX1 - 0.3, X1 = 2.95, Y0 = 0.55, Y1 = 1.66, w = 512, h = Math.round(512 * (Y1 - Y0) / (X1 - X0));
    const fend = (der) => { const t = ctex(w, h, (g) => {
      const px = (x) => (x - X0) / (X1 - X0) * w, py = (y) => (Y1 - y) / (Y1 - Y0) * h;
      g.clearRect(0, 0, w, h); g.save(); g.beginPath(); fenderShape().getPoints(48).forEach((q, i) => (i ? g.lineTo(px(q.x), py(q.y)) : g.moveTo(px(q.x), py(q.y)))); g.closePath(); g.clip();
      paintItems(g, C.pinturaFrente, X0, X1, Y0, Y1, w, h); g.restore(); }); return der ? t : flipTex(t); };
    plane(X1 - X0, Y1 - Y0, decalMat('Pintura_guardafango_der', fend(true)), (X0 + X1) / 2, (Y0 + Y1) / 2, 1.05 + 0.1 + 0.004, 0);
    plane(X1 - X0, Y1 - Y0, decalMat('Pintura_guardafango_izq', fend(false)), (X0 + X1) / 2, (Y0 + Y1) / 2, -1.05 - 0.1 - 0.004, Math.PI);
  }
  // letrero sobre el parabrisas (nombre de la visera)
  if (C.visera) {
    const V = C.visera, tex = ctex(1024, 72, (g, w, h) => {
      g.fillStyle = V.fondo || '#1b1d22'; g.beginPath(); g.roundRect(0, 0, w, h, 14); g.fill();
      if (V.borde) { g.fillStyle = V.borde; g.fillRect(0, h - 9, w, 9); g.fillRect(0, 0, w, 6); }
      const n = V.texto.length, step = Math.min(84, 860 / n), x0 = w / 2 - step * (n - 1) / 2;
      g.font = '58px ' + FONT; g.textAlign = 'center'; g.textBaseline = 'middle'; g.lineJoin = 'round';
      V.texto.split('').forEach((ch, i) => { const c = V.colores[i % V.colores.length]; if (V.contorno) { g.lineWidth = 7; g.strokeStyle = V.contorno; g.strokeText(ch, x0 + i * step, h / 2 + 3); } g.fillStyle = c; g.fillText(ch, x0 + i * step, h / 2 + 3); });
      if (V.estrellas) { star(g, 34, h / 2, 20, V.estrellas); star(g, w - 34, h / 2, 20, V.estrellas); }
    });
    plane(1.76, 0.125, decalMat('Visera_letrero', tex, { transparent: false, alphaTest: 0 }), BX1 + 0.009, 2.355, 0, Math.PI / 2);
  }
  // llamas laterales (Esmeralda)
  if (C.llamas) {
    const fw = FX1 - FX0, fh = 1.06;
    const flame = canvas(1024, 280, (g, w, h) => {
      g.clearRect(0, 0, w, h); g.fillStyle = C.llamas; g.strokeStyle = 'rgba(0,0,0,0.25)'; g.lineWidth = 4;
      const tongues = [[0.3, 0.04, 0.07], [0.46, 0.2, 0.09], [0.6, 0.06, 0.08], [0.74, 0.28, 0.08], [0.86, 0.14, 0.06]];
      for (const [cy, tip, th] of tongues) {
        const L = w * (1 - tip); g.beginPath(); g.moveTo(w, h * (cy - th));
        g.bezierCurveTo(w - L * 0.35, h * (cy - th - 0.16), w - L * 0.65, h * (cy - th + 0.14), w * tip, h * (cy - 0.06));
        g.bezierCurveTo(w - L * 0.6, h * (cy + th + 0.1), w - L * 0.3, h * (cy + th - 0.12), w, h * (cy + th)); g.closePath(); g.fill(); g.stroke();
      }
    });
    const tR = new THREE.CanvasTexture(flame); tR.colorSpace = THREE.SRGBColorSpace;
    const tL = tR.clone(); tL.wrapS = THREE.RepeatWrapping; tL.repeat.x = -1; tL.offset.x = 1; tL.needsUpdate = true;
    plane(fw, fh, decalMat('Llamas', tR), (FX0 + FX1) / 2, 1.25, HW + 0.0105, 0);
    plane(fw, fh, decalMat('Llamas_izq', tL), (FX0 + FX1) / 2, 1.25, -HW - 0.0105, Math.PI);
  }

  // ---------- frente: parabrisas, visera, capuchón ----------
  const wsTex = ctex(512, 160, (g, w, h) => {
    g.clearRect(0, 0, w, h); g.save(); g.beginPath(); g.roundRect(0, 0, w, h, 30); g.clip();
    const gr = g.createLinearGradient(0, 0, 0, h); gr.addColorStop(0, '#6f8396'); gr.addColorStop(0.55, '#33414f'); gr.addColorStop(1, '#273340'); g.fillStyle = gr; g.fillRect(0, 0, w, h);
    g.fillStyle = 'rgba(255,255,255,0.16)'; g.beginPath(); g.moveTo(60, 0); g.lineTo(150, 0); g.lineTo(90, h); g.lineTo(0, h); g.fill();
    g.fillStyle = '#20262d'; g.fillRect(w / 2 - 7, 0, 14, h); g.restore();
  });
  rbox(BX1 - 0.02, BX1 + 0.004, 1.8, 2.47, -0.94, 0.94, 0.12, M.oscuro);
  plane(1.76, 0.57, decalMat('Vidrio_frontal', wsTex, { roughness: 0.08, metalness: 0.2 }), BX1 + 0.006, 2.135, 0, Math.PI / 2);
  rbox(BX1 - 0.04, BX1 + 0.2, 2.44, 2.56, -0.95, 0.95, 0.06, M.oscuro); // visera
  const signTex = ctex(512, 150, (g, w, h) => {
    g.fillStyle = '#20232a'; g.beginPath(); g.roundRect(0, 0, w, h, 40); g.fill();
    const RT = C.rotulo; g.fillStyle = RT.fondo || '#F4EEDF'; g.beginPath(); g.roundRect(14, 14, w - 28, h - 28, 28); g.fill();
    g.font = '70px ' + FONT; g.textBaseline = 'middle'; g.fillStyle = RT.texto || '#2E6F95';
    if (RT.centro) { g.textAlign = 'center'; g.fillText(RT.centro, w / 2, h / 2 + 4); }
    else { g.textAlign = 'left'; g.fillText(RT.izq, 36, h / 2 + 4); g.textAlign = 'right'; g.fillText(RT.der, w - 36, h / 2 + 4); star(g, w / 2 + 14, h / 2 + 2, 16, '#C8342C'); }
  });
  plane(0.66, 0.19, decalMat('Rotulo_destino', signTex, { transparent: false, alphaTest: 0 }), BX1 + 0.202, 2.78, 0, Math.PI / 2);
  for (const s of [1, -1]) {
    for (const [z, mat] of [[0.72, M.micaRoja], [0.5, M.micaAmbar]]) {
      put(new THREE.TorusGeometry(0.085, 0.022, 10, 28).rotateY(Math.PI / 2), M.cromo, BX1 + 0.205, 2.78, s * z);
      put(lensGeo(0.08, 1, 0.55), mat, BX1 + 0.2, 2.78, s * z);
    }
    // espejos
    tube([BX1 - 0.1, 2.32, s * 1.08], [BX1 + 0.26, 2.27, s * 1.38], 0.026, M.cromo);
    tube([BX1 - 0.1, 1.92, s * 1.08], [BX1 + 0.26, 2.0, s * 1.38], 0.026, M.cromo);
    rbox(BX1 + 0.22, BX1 + 0.32, 1.92, 2.36, s * 1.31, s * 1.5, 0.07, M.oscuro);
  }
  if (C.foquitos) for (let z = -0.86; z <= 0.861; z += 0.086) put(new THREE.SphereGeometry(0.028, 10, 8), M.foquito, BX1 + 0.19, 2.42, z);
  [-0.26, 0, 0.26].forEach((z) => { const l = put(new THREE.SphereGeometry(0.055, 16, 10), M.micaAmbar, BX1 + 0.02, YT + 0.02, z); l.scale.set(1, 0.7, 1.3); });

  // ---------- cofre abombado ----------
  const HX = 2.72;
  {
    const s = new THREE.Shape(), x0 = BX1 - 0.06;
    s.moveTo(x0, 0.72); s.lineTo(HX, 0.7); s.lineTo(HX, 1.28);
    s.bezierCurveTo(HX, 1.47, HX - 0.16, 1.52, HX - 0.46, 1.55); s.bezierCurveTo(x0 + 0.62, 1.6, x0 + 0.25, 1.68, x0, 1.7); s.closePath();
    const half = 0.62, bev = 0.2;
    const g = new THREE.ExtrudeGeometry(s, { depth: 2 * half, bevelEnabled: true, bevelThickness: bev, bevelSize: 0.1, bevelSegments: 8, curveSegments: 24 });
    g.translate(0, 0, -half);
    const p = g.attributes.position; for (let i = 0; i < p.count; i++) { const t = Math.min(1, Math.max(0, (p.getX(i) - BX1) / (HX - BX1))); p.setZ(i, p.getZ(i) * (1 - 0.1 * t)); p.setY(i, p.getY(i) + 0.035 * Math.cos(Math.min(1, Math.abs(p.getZ(i)) / (half + bev)) * Math.PI / 2) * Math.min(1, Math.max(0, (p.getY(i) - 1.2) / 0.4))); }
    g.computeVertexNormals(); put(g, mat(C.cofre));
  }
  // guardafangos grandes y redondos
  function fenderShape() {
    const ar = 0.78, s = new THREE.Shape();
    s.moveTo(BX1 - 0.25, R); s.lineTo(FAX - ar, R); s.absarc(FAX, R, ar, Math.PI, 0, true);
    s.lineTo(2.82, R); s.lineTo(2.82, 1.0); s.quadraticCurveTo(2.8, 1.46, FAX + 0.2, 1.5); s.quadraticCurveTo(FAX - 0.6, 1.52, BX1 - 0.25, 1.56); s.closePath(); return s;
  }
  for (const s of [1, -1]) {
    extrudeZ(fenderShape(), s > 0 ? 0.72 : -1.05, 0.33, mat(C.guardafango || C.cofre), { bevelEnabled: true, bevelThickness: 0.1, bevelSize: 0.1, bevelSegments: 6 });
    extrudeZ((() => { const a = new THREE.Shape(); a.absarc(FAX, R, 0.69, 0, Math.PI, false); a.lineTo(FAX - 0.655, R); a.absarc(FAX, R, 0.655, Math.PI, 0, true); a.closePath(); return a; })(), s > 0 ? 0.62 : -1.15, 0.53, M.interior);
    // faro redondo
    const fy = C.faroY || 1.0;
    if (C.faro === 'cuadrado') { rbox(2.86, 2.95, fy - 0.13, fy + 0.13, s * 0.76, s * 1.06, 0.07, M.cromo); rbox(2.93, 2.965, fy - 0.1, fy + 0.1, s * 0.79, s * 1.03, 0.055, M.faro); }
    else { put(new THREE.TorusGeometry(0.13, 0.03, 12, 32).rotateY(Math.PI / 2), M.cromo, 2.93, fy, s * 0.9); put(lensGeo(0.12, 1, 0.5), M.faro, 2.92, fy, s * 0.9); }
  }
  // parrilla de 6 barras gruesas
  if (C.parrilla === 'barras') {
    rbox(2.78, 2.92, 0.78, 1.4, -0.52, 0.52, 0.11, M.cromo);
    rbox(2.9, 2.93, 0.86, 1.32, -0.42, 0.42, 0.06, M.interior);
    for (let i = 0; i < 6; i++) { const z = -0.33 + i * 0.132; rbox(2.88, 2.97, 0.86, 1.32, z - 0.03, z + 0.03, 0.03, M.cromo); }
  } else if (C.parrilla === 'rejilla') {
    rbox(2.78, 2.92, 0.76, 1.44, -0.56, 0.56, 0.09, M.cromo);
    rbox(2.9, 2.93, 0.84, 1.36, -0.47, 0.47, 0.05, M.interior);
    for (const y of [0.93, 1.05, 1.17, 1.29]) rbox(2.88, 2.965, y - 0.024, y + 0.024, -0.47, 0.47, 0.022, M.cromo);
    for (let i = 0; i < 7; i++) { const z = -0.39 + i * 0.13; rbox(2.89, 2.95, 0.84, 1.36, z - 0.016, z + 0.016, 0.014, M.cromo); }
  } else if (C.parrilla === 'horizontal') {
    rbox(2.78, 2.92, 0.74, 1.42, -0.62, 0.62, 0.12, M.cromo);
    rbox(2.9, 2.93, 0.82, 1.34, -0.53, 0.53, 0.06, M.interior);
    for (const y of [0.9, 1.04, 1.18, 1.32]) rbox(2.88, 2.99, y - 0.042, y + 0.042, -0.54, 0.54, 0.042, M.cromo);
  } else if (C.parrilla === 'malla') {
    rbox(2.78, 2.92, 0.74, 1.46, -0.62, 0.62, 0.14, M.cromo);
    const meshTex = ctex(256, 160, (g, w, h) => { g.fillStyle = '#25282d'; g.fillRect(0, 0, w, h); g.strokeStyle = '#cfd4da'; g.lineWidth = 3; for (let x = 4; x < w; x += 13) { g.beginPath(); g.moveTo(x, 0); g.lineTo(x, h); g.stroke(); } for (let y = 4; y < h; y += 13) { g.beginPath(); g.moveTo(0, y); g.lineTo(w, y); g.stroke(); } });
    const mp = plane(1.08, 0.6, decalMat('Malla_parrilla', meshTex, { transparent: false, alphaTest: 0, metalness: 0.6, roughness: 0.35 }), 2.925, 1.1, 0, Math.PI / 2);
    rbox(2.9, 2.96, 1.38, 1.44, -0.16, 0.16, 0.03, M.cromo);
  } else if (C.parrilla === 'escudo') {
    const shield = (k) => { const sh = new THREE.Shape(), W = 0.6 * k, T = 1.12 + 0.46 * k, Y = 1.18, B = 1.18 - 0.36 * k;
      sh.moveTo(-W + 0.08, T); sh.lineTo(W - 0.08, T); sh.quadraticCurveTo(W, T, W, T - 0.08); sh.lineTo(W, Y + 0.02); sh.quadraticCurveTo(W, Y - 0.04, W - 0.06, Y - 0.08);
      sh.lineTo(0.06, B + 0.04); sh.quadraticCurveTo(0, B, -0.06, B + 0.04); sh.lineTo(-W + 0.06, Y - 0.08); sh.quadraticCurveTo(-W, Y - 0.04, -W, Y + 0.02); sh.lineTo(-W, T - 0.08); sh.quadraticCurveTo(-W, T, -W + 0.08, T); return sh; };
    const exX = (shape, x0, d, m, bev) => { const g = new THREE.ExtrudeGeometry(shape, { depth: d, bevelEnabled: true, bevelThickness: bev, bevelSize: bev, bevelSegments: 3, curveSegments: 10 }); g.rotateY(Math.PI / 2); g.translate(x0, 0, 0); return put(g, m); };
    exX(shield(1.1), 2.8, 0.1, mat(C.franja), 0.03);
    const ringS = shield(1.0); ringS.holes.push(shield(0.86)); exX(ringS, 2.86, 0.12, M.cromo, 0.025);
    exX(shield(0.88), 2.9, 0.04, M.interior, 0.01);
    const bottom = (z) => 0.82 + (Math.abs(z) / 0.6) * 0.36;
    for (let i = 0; i < 7; i++) { const z = -0.39 + i * 0.13; rbox(2.95, 3.01, bottom(z) + 0.08, 1.48, z - 0.018, z + 0.018, 0.016, M.cromo); }
    for (const y of [1.0, 1.16, 1.32, 1.46]) { const hw = y >= 1.18 ? 0.47 : Math.max(0.05, (y - 0.82) / 0.36 * 0.6 - 0.12); rbox(2.95, 3.01, y - 0.018, y + 0.018, -hw, hw, 0.016, M.cromo); }
  }
  { const top = C.parrilla === 'escudo' ? 1.66 : C.parrilla === 'barras' ? 1.38 : 1.47; const d = rbox(2.95, 2.99, top - 0.05, top + 0.05, -0.05, 0.05, 0.015, mat(C.emblema)); d.rotation.x = Math.PI / 4; }
  // defensa redonda, placa y faldón rojo
  const DF = C.defensa || {}, BFX = DF.alta ? 3.24 : 3.18, BFY = DF.alta ? 0.66 : 0.66;
  if (DF.alta) { rbox(2.84, BFX, 0.36, 0.86, -1.18, 1.18, 0.2, mat(DF.mat)); for (const s of [1, -1]) put(new THREE.CylinderGeometry(0.065, 0.065, 0.02, 24).rotateZ(Math.PI / 2), M.interior, BFX + 0.002, 0.5, s * 0.45); }
  else rbox(2.88, BFX, 0.48, 0.84, -1.12, 1.12, C.decoDefensa ? 0.07 : 0.15, mat(DF.mat));
  if (C.decoDefensa) { // dibujo pintado al frente de la defensa (chevrones, estrellas, medallones)
    const y0 = DF.alta ? 0.42 : 0.53, y1 = DF.alta ? 0.8 : 0.79, X0 = -1.08, X1 = 1.08, w = 1024, h = Math.round(1024 * (y1 - y0) / (X1 - X0));
    const tex = ctex(w, h, (g) => { g.clearRect(0, 0, w, h); const items = C.decoDefensa.concat(C.decoDefensa.filter((it) => it.espejo !== false).map((it) => Object.assign({}, it, it.p ? { p: it.p.map(([x, y]) => [-x, y]) } : { x: -it.x })));
      paintItems(g, items, X0, X1, y0, y1, w, h); });
    plane(X1 - X0, y1 - y0, decalMat('Defensa_pintura', tex), BFX + 0.003, (y0 + y1) / 2, 0, Math.PI / 2);
  }
  if (C.tuboDefensa) { // barra cromada doble con remaches bajo la defensa
    const x = BFX - 0.04;
    for (const y of [0.4, 0.3]) tube([x, y, -1.02], [x, y, 1.02], 0.032, M.cromo);
    for (const z of [-0.95, -0.5, 0.5, 0.95]) tube([x - 0.12, 0.27, z], [x, 0.45, z], 0.03, M.cromo);
    for (let z = -0.9; z <= 0.91; z += 0.15) put(new THREE.SphereGeometry(0.03, 10, 8), M.cromo, x + 0.03, 0.3, z);
  }
  const plateTex = ctex(256, 120, (g, w, h) => { g.fillStyle = '#F7F7F4'; g.beginPath(); g.roundRect(0, 0, w, h, 18); g.fill(); g.fillStyle = '#1c2a6b'; g.textAlign = 'center'; g.textBaseline = 'middle';
    if (C.placa) { g.font = 'bold 54px Arial, sans-serif'; g.fillText(C.placa, w / 2, h / 2 + 6); } else { g.font = 'bold 30px Arial, sans-serif'; g.fillText('GUATEMALA', w / 2, h / 2); } });
  plane(0.36, 0.17, decalMat('Placa', plateTex), BFX + 0.004, BFY, 0, Math.PI / 2);
  if (C.faldon) rbox(2.86, 3.08, 0.36, 0.5, -0.98, 0.98, 0.06, mat(C.faldon));
  for (const s of [1, -1]) put(lensGeo(0.07, 1, 0.5), M.micaAmbar, BFX, BFY, s * 0.85);

  // ---------- puerta (lado derecho): hueco + dos hojas con bisagra ----------
  const DX0 = 0.62, DX1 = 1.08, DY0 = 0.76, DY1 = 2.44, DZ = HW + 0.03;
  rbox(DX0 - 0.02, DX1 + 0.02, DY0 - 0.02, DY1 + 0.02, HW + 0.002, HW + 0.012, 0.06, M.interior);
  rbox(DX0, DX1, DY0 - 0.1, DY0 + 0.02, HW - 0.25, HW + 0.01, 0.03, M.alu);
  rbox(DX0 - 0.06, DX1 + 0.06, DY1 + 0.05, DY1 + 0.1, HW, HW + 0.07, 0.022, M.techo);
  const doorNodes = [];
  function doorLeaf(name, hingeX, dir) {
    const n = new THREE.Group(); n.name = name; n.position.set(hingeX, 0, DZ); doorNodes.push(n);
    const w = (DX1 - DX0) / 2 - 0.006, cx = dir * w / 2;
    const fr = new THREE.Mesh(new THREE.ExtrudeGeometry(ring(w - 0.08, (DY1 - DY0) - 0.08, 0.05, 0.04), { depth: 0.02, bevelEnabled: true, bevelThickness: 0.008, bevelSize: 0.008, bevelSegments: 2, curveSegments: 8 }), M.alu);
    fr.position.set(cx, (DY0 + DY1) / 2, -0.01); n.add(fr);
    const mid = new THREE.Mesh(rboxGeo(w - 0.06, 0.05, 0.02, 0.02), M.alu); mid.position.set(cx, 1.55, 0); n.add(mid);
    for (const [y0, y1] of [[DY0 + 0.05, 1.52], [1.58, DY1 - 0.05]]) { const gp = new THREE.Mesh(new THREE.PlaneGeometry(w - 0.09, y1 - y0), glass); gp.position.set(cx, (y0 + y1) / 2, 0.002); n.add(gp); }
    return n;
  }
  doorLeaf('Puerta_hoja_tras', DX0, 1); doorLeaf('Puerta_hoja_del', DX1, -1);

  // ---------- trasera ----------
  {
    const f = BX0 - 0.004;
    rbox(f - 0.014, f, 1.0, 2.52, -0.46, 0.46, 0.1, M.alu);
    rbox(f - 0.02, f - 0.012, 1.08, 1.8, -0.38, 0.38, 0.07, M.secundario);
    plane(0.76, 0.56, glass, f - 0.02, 2.12, 0, -Math.PI / 2);
    for (const s of [1, -1]) plane(0.36, 0.56, glass, f - 0.002, 2.12, s * 0.7, -Math.PI / 2);
    for (const s of [1, -1]) put(lensGeo(0.07, -1, 0.55), M.micaRoja, BX0 - 0.16, 2.78, s * 0.6);
    rbox(BX0 - 0.26, BX0 + 0.06, 0.45, 0.76, -1.08, 1.08, 0.14, M.oscuro);
    const xl = BX0 - 0.26;
    for (const z of [0.42, 0.78]) { tube([xl, 1.1, z], [xl, 3.32, z], 0.032, mat(C.rack)); tube([BX0, 1.4, z], [xl, 1.4, z], 0.022, mat(C.rack)); tube([BX0 - 0.16, 3.0, z], [xl, 3.0, z], 0.022, mat(C.rack)); }
    for (let y = 1.25; y < 3.3; y += 0.38) tube([xl, y, 0.42], [xl, y, 0.78], 0.024, mat(C.rack));
  }

  // ---------- parrilla de techo gruesa y curva ----------
  {
    const yr = 3.34, xa = BX1 - 0.28, xb = BX0 + 0.32, zr = 0.98, rc = 0.38, r = 0.042;
    const P = new THREE.CurvePath(), V = (x, z) => new THREE.Vector3(x, yr, z), pts = [[xa, zr], [xb, zr], [xb, -zr], [xa, -zr]];
    for (let i = 0; i < 4; i++) {
      const a = pts[i], b = pts[(i + 1) % 4], c = pts[(i + 2) % 4];
      const ab = new THREE.Vector2(b[0] - a[0], b[1] - a[1]).normalize(), bc = new THREE.Vector2(c[0] - b[0], c[1] - b[1]).normalize();
      const e1 = [b[0] - ab.x * rc, b[1] - ab.y * rc], s2 = [b[0] + bc.x * rc, b[1] + bc.y * rc], s1 = [a[0] + ab.x * rc, a[1] + ab.y * rc];
      P.add(new THREE.LineCurve3(V(...s1), V(...e1))); P.add(new THREE.QuadraticBezierCurve3(V(...e1), V(...b), V(...s2)));
    }
    put(new THREE.TubeGeometry(P, 260, r, 12, true), mat(C.rack));
    for (const s of [1, -1]) {
      for (const x of [xa - rc, (xa + xb) / 2 + 0.75, (xa + xb) / 2 - 0.75, xb + rc]) tube([x, 2.96, s * zr], [x, yr, s * zr], 0.034, mat(C.rack));
      tube([xa - 0.1, 3.14, s * 0.45], [xb + 0.1, 3.14, s * 0.45], 0.028, mat(C.rack));
    }
    for (const x of [xa - 0.3, (xa + xb) / 2, xb + 0.3]) tube([x, 3.14, -zr], [x, 3.14, zr], 0.028, mat(C.rack));
    if (C.carga) { rbox(xb + 0.15, xb + 0.95, 3.15, 3.62, -0.72, 0.02, 0.2, M.carga); rbox(xb + 0.75, xb + 1.6, 3.15, 3.55, 0.08, 0.78, 0.2, M.carga); rbox(xb + 1.4, xb + 2.0, 3.15, 3.5, -0.6, 0.0, 0.18, M.carga); }
  }

  // ---------- luces que se encienden (nodos propios para animar) ----------
  const lightNodes = [];
  function glow(name, mat, r, dir, x, y, z) {
    const m = new THREE.Mesh(lensGeo(r, dir, 0.62), mat); m.name = name; m.position.set(x, y, z); m.scale.setScalar(0.001); lightNodes.push(m); return m;
  }
  for (const [s, sd] of [[-1, 'izq'], [1, 'der']]) {
    glow('Luz_dir_' + sd + '_del', M.onAmbar, 0.078, 1, BFX + 0.005, BFY, s * 0.85);
    put(lensGeo(0.07, -1, 0.55), M.micaAmbar, BX0 - 0.006, 1.32, s * 0.72);
    glow('Luz_dir_' + sd + '_tras', M.onAmbar, 0.078, -1, BX0 - 0.008, 1.32, s * 0.72);
    put(lensGeo(0.1, -1, 0.55), M.micaRoja, BX0 - 0.006, 1.08, s * 0.72);
    glow('Luz_freno_' + sd, M.onRoja, 0.108, -1, BX0 - 0.008, 1.08, s * 0.72);
  }

  // ---------- ruedas grandes de juguete ----------
  const tirePts = [[0.38, -0.25], [0.5, -0.25], [0.565, -0.238], [0.605, -0.205], [0.622, -0.14], [0.625, 0], [0.622, 0.14], [0.605, 0.205], [0.565, 0.238], [0.5, 0.25], [0.38, 0.25]].map(([a, b]) => new THREE.Vector2(a, b));
  const tireGeo = new THREE.LatheGeometry(tirePts, 56).rotateX(Math.PI / 2);
  const rimGeo = new THREE.CylinderGeometry(0.38, 0.38, 0.46, 40).rotateX(Math.PI / 2);
  function wheel(name, s) {
    const g = new THREE.Group(); g.name = name;
    const t = new THREE.Mesh(tireGeo, M.caucho); t.name = name + '_llanta'; g.add(t);
    const rim = new THREE.Mesh(rimGeo, M.rin); rim.name = name + '_rin'; g.add(rim);
    const cap = new THREE.Mesh(new THREE.SphereGeometry(0.15, 24, 12, 0, Math.PI * 2, 0, Math.PI / 2).scale(1, 0.45, 1).rotateX(s * Math.PI / 2), M.cromo); cap.name = name + '_tapa'; cap.position.z = s * 0.23; g.add(cap);
    const nutGeo = new THREE.SphereGeometry(0.03, 10, 8);
    const nuts = []; for (let i = 0; i < 5; i++) { const a = i * Math.PI * 2 / 5; const ng = nutGeo.clone(); ng.translate(Math.cos(a) * 0.24, Math.sin(a) * 0.24, s * 0.23); nuts.push(ng); }
    const nm = new THREE.Mesh(mergeGeos(nuts), M.cromo); nm.name = name + '_birlos'; g.add(nm);
    return g;
  }

  if (C.llantaTecho) {
    const sp = put(tireGeo.clone().rotateX(-Math.PI / 2).scale(0.85, 0.85, 0.85), M.caucho, -0.35, 3.38, 0.0);
    put(new THREE.CylinderGeometry(0.33, 0.33, 0.3, 24), M.oscuro, -0.35, 3.38, 0.0);
  }
  // ---------- unir piezas fijas por material ----------
  function toNI(geo) {
    const g = geo.index ? geo.toNonIndexed() : geo.clone();
    if (!g.attributes.normal) g.computeVertexNormals();
    if (!g.attributes.uv) g.setAttribute('uv', new THREE.Float32BufferAttribute(new Float32Array(g.attributes.position.count * 2), 2));
    for (const k of Object.keys(g.attributes)) if (!['position', 'normal', 'uv'].includes(k)) g.deleteAttribute(k);
    g.clearGroups(); return g;
  }
  function mergeGeos(list) {
    const gs = list.map(toNI); let n = 0; gs.forEach((g) => (n += g.attributes.position.count));
    const P = new Float32Array(n * 3), N = new Float32Array(n * 3), U = new Float32Array(n * 2); let o = 0;
    for (const g of gs) { P.set(g.attributes.position.array, o * 3); N.set(g.attributes.normal.array, o * 3); U.set(g.attributes.uv.array, o * 2); o += g.attributes.position.count; }
    const out = new THREE.BufferGeometry(); out.setAttribute('position', new THREE.BufferAttribute(P, 3)); out.setAttribute('normal', new THREE.BufferAttribute(N, 3)); out.setAttribute('uv', new THREE.BufferAttribute(U, 2));
    return indexGeo(out);
  }
  function indexGeo(g) {
    const P = g.attributes.position.array, N = g.attributes.normal.array, U = g.attributes.uv.array, map = new Map(), idx = [], nP = [], nN = [], nU = [];
    const q = (v, s) => Math.round(v * s);
    for (let i = 0; i < P.length / 3; i++) {
      const key = q(P[i * 3], 1e4) + ',' + q(P[i * 3 + 1], 1e4) + ',' + q(P[i * 3 + 2], 1e4) + ',' + q(N[i * 3], 200) + ',' + q(N[i * 3 + 1], 200) + ',' + q(N[i * 3 + 2], 200) + ',' + q(U[i * 2], 1e3) + ',' + q(U[i * 2 + 1], 1e3);
      let k = map.get(key); if (k === undefined) { k = nP.length / 3; map.set(key, k); nP.push(P[i * 3], P[i * 3 + 1], P[i * 3 + 2]); nN.push(N[i * 3], N[i * 3 + 1], N[i * 3 + 2]); nU.push(U[i * 2], U[i * 2 + 1]); }
      idx.push(k);
    }
    const out = new THREE.BufferGeometry(); out.setAttribute('position', new THREE.Float32BufferAttribute(nP, 3)); out.setAttribute('normal', new THREE.Float32BufferAttribute(nN, 3)); out.setAttribute('uv', new THREE.Float32BufferAttribute(nU, 2)); out.setIndex(idx); return out;
  }

  // ---------- jerarquía final ----------
  const root = new THREE.Group(); root.name = C.nombre;
  const model = new THREE.Group(); model.name = 'Orientacion'; model.rotation.y = -Math.PI / 2; model.position.set(0, 0, -CX); root.add(model);
  const body = new THREE.Group(); body.name = 'Carroceria'; body.position.set(CX, R, 0); model.add(body);
  staticG.updateMatrixWorld(true);
  const buckets = new Map();
  staticG.traverse((o) => { if (!o.isMesh) return; const g = toNI(o.geometry).applyMatrix4(o.matrixWorld); g.translate(-CX, -R, 0); if (!buckets.has(o.material)) buckets.set(o.material, []); buckets.get(o.material).push(g); });
  for (const [mat, list] of buckets) { const m = new THREE.Mesh(mergeGeos(list), mat); m.name = 'Carroceria_' + mat.name; m.castShadow = m.receiveShadow = true; body.add(m); }
  for (const n of doorNodes.concat(lightNodes)) { n.position.x -= CX; n.position.y -= R; body.add(n); }
  doorNodes.forEach((n) => n.traverse((o) => { if (o.isMesh) o.castShadow = true; }));
  const wheels = new THREE.Group(); wheels.name = 'Ruedas'; model.add(wheels);
  const chassis = new THREE.Mesh(rboxGeo(FAX - RAX + 1.0, 0.36, 1.0, 0.12), M.oscuro); chassis.name = 'Chasis'; chassis.position.set(CX, 0.62, 0); wheels.add(chassis);
  for (const [s, sd] of [[-1, 'I'], [1, 'D']]) {
    const steer = new THREE.Group(); steer.name = 'Direccion_D' + sd; steer.position.set(FAX, R, s * ZW); wheels.add(steer);
    steer.add(wheel('Rueda_D' + sd, s));
    const rw = wheel('Rueda_T' + sd, s); rw.position.set(RAX, R, s * ZW); wheels.add(rw);
  }
  root.traverse((o) => { if (o.isMesh) { o.castShadow = true; o.receiveShadow = true; } });
  lightNodes.forEach((m) => { m.castShadow = false; });

  // ---------- animaciones ----------
  const Q = (axis, deg) => new THREE.Quaternion().setFromAxisAngle(axis, deg * Math.PI / 180).toArray();
  const AX = new THREE.Vector3(1, 0, 0), AY = new THREE.Vector3(0, 1, 0), AZ = new THREE.Vector3(0, 0, 1);
  const qt = (node, times, quats, interp) => { const t = new THREE.QuaternionKeyframeTrack(node + '.quaternion', times, quats.flat()); if (interp) t.setInterpolation(interp); return t; };
  const vt = (node, prop, times, vals, interp) => { const t = new THREE.VectorKeyframeTrack(node + '.' + prop, times, vals.flat()); if (interp) t.setInterpolation(interp); return t; };
  const bodyPos = [CX, R, 0];
  const ON = [1, 1, 1], OFF = [0.001, 0.001, 0.001];
  const spinTracks = (dur) => ['Rueda_DI', 'Rueda_DD', 'Rueda_TI', 'Rueda_TD'].map((n) => qt(n, [0, dur / 4, dur / 2, 3 * dur / 4, dur], [0, -90, -180, -270, -360].map((d) => Q(AZ, d))));
  const blink = (names, dur) => names.map((n) => vt(n, 'scale', [0, dur / 2], [ON, OFF], THREE.InterpolateDiscrete));
  const clips = [];
  { const T = [0, 0.125, 0.25, 0.375, 0.5, 0.625, 0.75, 0.875, 1]; clips.push(new THREE.AnimationClip('Rodar', 1, [...spinTracks(1), vt('Carroceria', 'position', T, T.map((t) => [CX, R + 0.012 * Math.sin(t * Math.PI * 4), 0]))])); }
  { const T = [0, 0.06, 0.12, 0.18, 0.24, 0.3, 0.36, 0.42, 0.48]; clips.push(new THREE.AnimationClip('Reposo', 0.48, [vt('Carroceria', 'position', T, T.map((t, i) => [CX, R + (i % 2 ? 0.006 : -0.003), 0]))])); }
  clips.push(new THREE.AnimationClip('Rebote', 0.7, [
    vt('Carroceria', 'scale', [0, 0.12, 0.3, 0.48, 0.7], [[1, 1, 1], [1.04, 0.88, 1.04], [0.97, 1.08, 0.97], [1.01, 0.98, 1.01], [1, 1, 1]]),
    vt('Carroceria', 'position', [0, 0.12, 0.3, 0.48, 0.7], [bodyPos, bodyPos, [CX, R + 0.1, 0], [CX, R + 0.01, 0], bodyPos]),
  ]));
  clips.push(new THREE.AnimationClip('Abrir_puerta', 0.7, [qt('Puerta_hoja_tras', [0, 0.7], [Q(AY, 0), Q(AY, 82)]), qt('Puerta_hoja_del', [0, 0.7], [Q(AY, 0), Q(AY, -82)])]));
  clips.push(new THREE.AnimationClip('Cerrar_puerta', 0.7, [qt('Puerta_hoja_tras', [0, 0.7], [Q(AY, 82), Q(AY, 0)]), qt('Puerta_hoja_del', [0, 0.7], [Q(AY, -82), Q(AY, 0)])]));
  clips.push(new THREE.AnimationClip('Frenar', 1.1, [
    qt('Carroceria', [0, 0.25, 0.6, 0.9, 1.1], [Q(AZ, 0), Q(AZ, -3), Q(AZ, 1.2), Q(AZ, -0.3), Q(AZ, 0)]),
    vt('Luz_freno_izq', 'scale', [0, 1.1], [ON, OFF], THREE.InterpolateDiscrete), vt('Luz_freno_der', 'scale', [0, 1.1], [ON, OFF], THREE.InterpolateDiscrete),
  ]));
  for (const [nm, sgn, sd] of [['Doblar_izq', 1, 'izq'], ['Doblar_der', -1, 'der']]) {
    const T = [0, 0.4, 1.2, 1.6], st = [0, 25, 25, 0].map((d) => Q(AY, d * sgn)), roll = [0, 2.5, 2.5, 0].map((d) => Q(AX, d * sgn));
    const bl = []; for (let t = 0; t < 1.6; t += 0.4) bl.push(t);
    clips.push(new THREE.AnimationClip(nm, 1.6, [qt('Direccion_DI', T, st), qt('Direccion_DD', T, st), qt('Carroceria', T, roll),
      ...['Luz_dir_' + sd + '_del', 'Luz_dir_' + sd + '_tras'].map((n) => vt(n, 'scale', bl.concat([1.6]), bl.map((t, i) => (i % 2 ? OFF : ON)).concat([OFF]), THREE.InterpolateDiscrete))]));
  }
  clips.push(new THREE.AnimationClip('Direccional_izq', 0.8, blink(['Luz_dir_izq_del', 'Luz_dir_izq_tras'], 0.8)));
  clips.push(new THREE.AnimationClip('Direccional_der', 0.8, blink(['Luz_dir_der_del', 'Luz_dir_der_tras'], 0.8)));
  clips.push(new THREE.AnimationClip('Intermitentes', 0.8, blink(['Luz_dir_izq_del', 'Luz_dir_izq_tras', 'Luz_dir_der_del', 'Luz_dir_der_tras'], 0.8)));
  root.animations = clips;

  Object.defineProperty(root, 'setColors', { value: (p, s) => { if (p) M.principal.color.set(p); if (s) M.secundario.color.set(s); } });
  Object.defineProperty(root, 'preset', { value: C });
  return root;
}
