const { createContext, useContext, useEffect, useReducer, useState, useMemo, useCallback } = React;
const VERSION = 'v1.2';

/* ============================================================
   1. CAPA DE DATOS SIMULADA (equivale a PostgreSQL + Express)
   ============================================================ */
const FUNDACIONES = [
  { id: 1, nombre: 'Fundación Huellitas', ciudad: 'Bogotá' },
  { id: 2, nombre: 'Refugio Patitas del Magdalena', ciudad: 'Girardot' },
];
const SEMILLA = () => ({
  usuarios: [
    { id: 1, nombre: 'Administrador PetCare', correo: 'admin@petcare.co', password: 'petcare123', rol: 'Administrador', activo: true, ciudad: 'Bogotá', creado: '2026-08-04' },
    { id: 2, nombre: 'Fundación Huellitas', correo: 'fundacion@petcare.co', password: 'petcare123', rol: 'Fundación', fundacionId: 1, activo: true, ciudad: 'Bogotá', creado: '2026-08-05' },
    { id: 3, nombre: 'Laura Gómez', correo: 'adoptante@petcare.co', password: 'petcare123', rol: 'Adoptante', activo: true, ciudad: 'Bogotá', creado: '2026-09-12' },
    { id: 4, nombre: 'Andrés Rojas', correo: 'andres.rojas@correo.co', password: 'petcare123', rol: 'Adoptante', activo: true, ciudad: 'Soacha', creado: '2026-09-30' },
    { id: 5, nombre: 'Refugio Patitas', correo: 'patitas@petcare.co', password: 'petcare123', rol: 'Fundación', fundacionId: 2, activo: true, ciudad: 'Girardot', creado: '2026-08-20' },
  ],
  mascotas: [
    { id: 1, nombre: 'Toby', raza: 'Criollo', edadMeses: 24, sexo: 'Macho', tamano: 'Mediano', salud: ['Vacunado'], estado: 'Disponible', fundacionId: 1, descripcion: 'Juguetón y muy sociable con otros perros. Camina bien con correa.', ap: { pelaje: '#C98B4E', orejas: 'caidas', mancha: false } },
    { id: 2, nombre: 'Luna', raza: 'Criolla', edadMeses: 5, sexo: 'Hembra', tamano: 'Pequeño', salud: ['Desparasitado'], estado: 'En proceso', fundacionId: 1, descripcion: 'Cachorra curiosa, rescatada en Kennedy. Necesita familia con tiempo para educarla.', ap: { pelaje: '#3B2F2A', orejas: 'paradas', mancha: false } },
    { id: 3, nombre: 'Max', raza: 'Labrador mestizo', edadMeses: 48, sexo: 'Macho', tamano: 'Grande', salud: ['Vacunado', 'Desparasitado', 'Esterilizado'], estado: 'Disponible', fundacionId: 1, descripcion: 'Tranquilo y obediente. Ideal para casa con patio.', ap: { pelaje: '#E3C48F', orejas: 'caidas', mancha: false } },
    { id: 4, nombre: 'Canela', raza: 'Beagle mestiza', edadMeses: 36, sexo: 'Hembra', tamano: 'Mediano', salud: ['Vacunado', 'Esterilizado'], estado: 'Adoptado', fundacionId: 2, descripcion: 'Muy olfateadora y cariñosa con niños.', ap: { pelaje: '#B5652E', orejas: 'caidas', mancha: true } },
    { id: 5, nombre: 'Rocky', raza: 'Pastor alemán mestizo', edadMeses: 96, sexo: 'Macho', tamano: 'Grande', salud: ['Vacunado', 'Desparasitado'], estado: 'Disponible', fundacionId: 2, descripcion: 'Perro senior, calmado. Busca un hogar para sus años dorados.', ap: { pelaje: '#7A5534', orejas: 'paradas', mancha: true } },
    { id: 6, nombre: 'Nala', raza: 'Criolla', edadMeses: 14, sexo: 'Hembra', tamano: 'Pequeño', salud: ['Vacunado', 'Desparasitado', 'Esterilizado'], estado: 'Disponible', fundacionId: 1, descripcion: 'Activa y alegre, se adapta bien a apartamento.', ap: { pelaje: '#EFE6D6', orejas: 'paradas', mancha: true } },
    { id: 7, nombre: 'Bruno', raza: 'Bóxer mestizo', edadMeses: 8, sexo: 'Macho', tamano: 'Mediano', salud: ['Vacunado'], estado: 'Disponible', fundacionId: 2, descripcion: 'Cachorro enérgico, necesita paseos largos todos los días.', ap: { pelaje: '#9A5B33', orejas: 'caidas', mancha: true } },
    { id: 8, nombre: 'Kira', raza: 'Husky mestiza', edadMeses: 60, sexo: 'Hembra', tamano: 'Grande', salud: ['Vacunado', 'Esterilizado'], estado: 'Disponible', fundacionId: 1, descripcion: 'Independiente y muy expresiva. Prefiere clima frío como el de Bogotá.', ap: { pelaje: '#8E949C', orejas: 'paradas', mancha: false } },
    { id: 9, nombre: 'Copito', raza: 'French poodle mestizo', edadMeses: 120, sexo: 'Macho', tamano: 'Pequeño', salud: ['Vacunado', 'Desparasitado', 'Esterilizado'], estado: 'Disponible', fundacionId: 2, descripcion: 'Abuelito tierno y tranquilo, perfecto para compañía.', ap: { pelaje: '#F4F1EC', orejas: 'caidas', mancha: false } },
  ],
  solicitudes: [
    { id: 1, usuarioId: 4, mascotaId: 2, estado: 'Pendiente', fecha: '2026-10-21', telefono: '310 555 0142', vivienda: 'Apartamento', patio: 'No', otrasMascotas: 'Un gato adulto', horasSolo: 4, motivo: 'Vivo con mi pareja, trabajamos en modalidad híbrida y queremos darle un hogar a una cachorra.', seguimiento: true },
    { id: 2, usuarioId: 3, mascotaId: 4, estado: 'Aprobada', fecha: '2026-10-02', telefono: '300 555 0199', vivienda: 'Casa', patio: 'Sí', otrasMascotas: 'Ninguna', horasSolo: 3, motivo: 'Tengo experiencia con beagles y mis hijos quieren una compañera de juegos.', seguimiento: true },
  ],
});
const CLAVE_DB = 'petcare_db_v1';
const leerLS = (k, def) => { try { const v = localStorage.getItem(k); return v ? JSON.parse(v) : def; } catch (e) { return def; } };
const escribirLS = (k, v) => { try { localStorage.setItem(k, JSON.stringify(v)); } catch (e) {} };
let db = leerLS(CLAVE_DB, null) || SEMILLA();
const guardarDB = () => escribirLS(CLAVE_DB, db);
const hoy = () => new Date().toISOString().slice(0, 10);
const sigId = (lista) => lista.reduce((m, x) => Math.max(m, x.id), 0) + 1;
const sinPassword = ({ password, ...u }) => u;

/* ============================================================
   2. API REST SIMULADA (rutas Express) + cliente tipo Axios
   ============================================================ */
const bitacora = []; const oyentes = new Set();
const registrar = (e) => { bitacora.unshift(e); bitacora.length = Math.min(bitacora.length, 40); oyentes.forEach(f => f()); };
class ErrorApi extends Error { constructor(estado, mensaje) { super(mensaje); this.estado = estado; } }
const exigirToken = (h) => { if (!h || !h.Authorization) throw new ErrorApi(401, 'Token ausente: inicia sesión.'); const u = db.usuarios.find(x => 'Bearer pc.' + x.id === h.Authorization); if (!u || !u.activo) throw new ErrorApi(401, 'Token inválido o usuario inactivo.'); return u; };
const exigirRol = (u, ...roles) => { if (!roles.includes(u.rol)) throw new ErrorApi(403, 'Tu rol no tiene permiso para esta acción.'); };
const conFundacion = (m) => ({ ...m, fundacion: FUNDACIONES.find(f => f.id === m.fundacionId) });

const RUTAS = [
  ['GET', /^\/api\/mascotas$/, () => db.mascotas.map(conFundacion)],
  ['GET', /^\/api\/mascotas\/(\d+)$/, (p) => { const m = db.mascotas.find(x => x.id === +p[1]); if (!m) throw new ErrorApi(404, 'Mascota no encontrada.'); return conFundacion(m); }],
  ['POST', /^\/api\/mascotas$/, (p, b, h) => { const u = exigirToken(h); exigirRol(u, 'Fundación', 'Administrador'); const m = { ...b, id: sigId(db.mascotas), fundacionId: u.fundacionId || b.fundacionId || 1 }; db.mascotas.push(m); return conFundacion(m); }, 201],
  ['PUT', /^\/api\/mascotas\/(\d+)$/, (p, b, h) => { const u = exigirToken(h); exigirRol(u, 'Fundación', 'Administrador'); const m = db.mascotas.find(x => x.id === +p[1]); if (!m) throw new ErrorApi(404, 'Mascota no encontrada.'); if (u.rol === 'Fundación' && m.fundacionId !== u.fundacionId) throw new ErrorApi(403, 'Esta mascota pertenece a otra fundación.'); Object.assign(m, b, { id: m.id, fundacionId: m.fundacionId }); return conFundacion(m); }],
  ['DELETE', /^\/api\/mascotas\/(\d+)$/, (p, b, h) => { const u = exigirToken(h); exigirRol(u, 'Fundación', 'Administrador'); const id = +p[1]; if (db.solicitudes.some(s => s.mascotaId === id && s.estado === 'Pendiente')) throw new ErrorApi(409, 'No se puede eliminar: tiene solicitudes pendientes.'); db.mascotas = db.mascotas.filter(x => x.id !== id); return { eliminado: id }; }],
  ['POST', /^\/api\/login$/, (p, b) => { const u = db.usuarios.find(x => x.correo.toLowerCase() === String(b.correo || '').trim().toLowerCase()); if (!u || u.password !== b.contrasena) throw new ErrorApi(401, 'Correo o contraseña incorrectos.'); if (!u.activo) throw new ErrorApi(403, 'Tu cuenta está desactivada. Contacta al administrador.'); return { usuario: sinPassword(u), simbolico: 'pc.' + u.id }; }],
  ['POST', /^\/api\/usuarios$/, (p, b) => { if (db.usuarios.some(x => x.correo.toLowerCase() === b.correo.toLowerCase())) throw new ErrorApi(409, 'Ya existe una cuenta con ese correo.'); const u = { id: sigId(db.usuarios), nombre: b.nombre, correo: b.correo, password: b.contrasena, ciudad: b.ciudad, rol: 'Adoptante', activo: true, creado: hoy() }; db.usuarios.push(u); return { usuario: sinPassword(u), simbolico: 'pc.' + u.id }; }, 201],
  ['GET', /^\/api\/usuarios$/, (p, b, h) => { const u = exigirToken(h); exigirRol(u, 'Administrador'); return db.usuarios.map(sinPassword); }],
  ['PUT', /^\/api\/usuarios\/(\d+)$/, (p, b, h) => { const u = exigirToken(h); exigirRol(u, 'Administrador'); const t = db.usuarios.find(x => x.id === +p[1]); if (!t) throw new ErrorApi(404, 'Usuario no encontrado.'); if (t.id === u.id) throw new ErrorApi(409, 'No puedes desactivar tu propia cuenta.'); t.activo = !!b.activo; return sinPassword(t); }],
  ['GET', /^\/api\/solicitudes$/, (p, b, h) => { const u = exigirToken(h); let l = db.solicitudes; if (u.rol === 'Adoptante') l = l.filter(s => s.usuarioId === u.id); if (u.rol === 'Fundación') l = l.filter(s => db.mascotas.find(m => m.id === s.mascotaId)?.fundacionId === u.fundacionId); return l.map(s => ({ ...s, mascota: conFundacion(db.mascotas.find(m => m.id === s.mascotaId) || { nombre: '(eliminada)', ap: { pelaje: '#999', orejas: 'caidas' } }), adoptante: sinPassword(db.usuarios.find(x => x.id === s.usuarioId)) })).sort((a, z) => z.fecha.localeCompare(a.fecha) || z.id - a.id); }],
  ['POST', /^\/api\/solicitudes$/, (p, b, h) => { const u = exigirToken(h); exigirRol(u, 'Adoptante'); const m = db.mascotas.find(x => x.id === +b.mascotaId); if (!m) throw new ErrorApi(404, 'Mascota no encontrada.'); if (m.estado === 'Adoptado') throw new ErrorApi(409, m.nombre + ' ya fue adoptado.'); if (db.solicitudes.some(s => s.usuarioId === u.id && s.mascotaId === m.id && s.estado === 'Pendiente')) throw new ErrorApi(409, 'Ya tienes una solicitud pendiente para ' + m.nombre + '.'); const s = { ...b, mascotaId: m.id, id: sigId(db.solicitudes), usuarioId: u.id, estado: 'Pendiente', fecha: hoy() }; db.solicitudes.push(s); if (m.estado === 'Disponible') m.estado = 'En proceso'; return s; }, 201],
  ['PUT', /^\/api\/solicitudes\/(\d+)$/, (p, b, h) => { const u = exigirToken(h); exigirRol(u, 'Fundación', 'Administrador'); const s = db.solicitudes.find(x => x.id === +p[1]); if (!s) throw new ErrorApi(404, 'Solicitud no encontrada.'); if (s.estado !== 'Pendiente') throw new ErrorApi(409, 'La solicitud ya fue evaluada.'); const m = db.mascotas.find(x => x.id === s.mascotaId); s.estado = b.estado;
      if (b.estado === 'Aprobada' && m) { m.estado = 'Adoptado'; db.solicitudes.forEach(o => { if (o.mascotaId === m.id && o.id !== s.id && o.estado === 'Pendiente') o.estado = 'Rechazada'; }); }
      if (b.estado === 'Rechazada' && m && !db.solicitudes.some(o => o.mascotaId === m.id && o.estado === 'Pendiente')) m.estado = 'Disponible';
      return s; }],
];
const demora = () => new Promise(r => setTimeout(r, 180 + Math.random() * 320));
async function peticion(metodo, url, cuerpo, config = {}) {
  const t0 = performance.now(); await demora();
  const ruta = RUTAS.find(([m, re]) => m === metodo && re.test(url));
  let estado = 200, datos;
  try {
    if (!ruta) throw new ErrorApi(404, 'Endpoint no encontrado.');
    datos = JSON.parse(JSON.stringify(ruta[2](url.match(ruta[1]), cuerpo || {}, config.headers || {})));
    estado = ruta[3] || 200; guardarDB();
    return { estado, datos };
  } catch (e) {
    estado = e.estado || 500; throw { respuesta: { estado, datos: { mensaje: e.message } } };
  } finally {
    registrar({ hora: new Date().toLocaleTimeString('es-CO', { hour12: false }), metodo, url, estado, ms: Math.round(performance.now() - t0) });
  }
}
// Cliente con la misma forma que Axios: eje.get / eje.post / eje.put / eje.delete
const eje = { get: (u, c) => peticion('GET', u, null, c), post: (u, b, c) => peticion('POST', u, b, c), put: (u, b, c) => peticion('PUT', u, b, c), delete: (u, c) => peticion('DELETE', u, null, c) };
const msgError = (e) => e?.respuesta?.datos?.mensaje || 'Ocurrió un error inesperado.';

/* ============================================================
   3. CONTEXT API + useReducer (AuthContext)
   ============================================================ */
const estadoInicial = { autenticado: false, usuario: null, simbolico: null };
function authReducer(estado, accion) {
  switch (accion.tipo) {
    case 'LOGIN_EXITOSO': return { ...estado, autenticado: true, usuario: accion.cargaUtil.usuario, simbolico: accion.cargaUtil.simbolico };
    case 'CERRAR_SESION': return estadoInicial;
    default: return estado;
  }
}
const ContextoAuth = createContext(null);
const ContextoUI = createContext(null);
function ProveedorAuth({ children }) {
  const [estado, despacho] = useReducer(authReducer, estadoInicial, (ini) => {
    const s = leerLS('petcare_sesion', null);
    const u = s && s.usuario && db.usuarios.find(x => x.id === s.usuario.id && x.activo);
    return u ? { autenticado: true, usuario: sinPassword(u), simbolico: s.simbolico } : ini;
  });
  useEffect(() => { escribirLS('petcare_sesion', estado.autenticado ? { usuario: estado.usuario, simbolico: estado.simbolico } : null); }, [estado]);
  const cabeceras = useMemo(() => ({ headers: estado.simbolico ? { Authorization: 'Bearer ' + estado.simbolico } : {} }), [estado.simbolico]);
  return <ContextoAuth.Provider value={{ estado, despacho, cabeceras }}>{children}</ContextoAuth.Provider>;
}
const useAuth = () => useContext(ContextoAuth);
const useUI = () => useContext(ContextoUI);

/* ============================================================
   4. RUTAS (hash) + utilidades de presentación
   ============================================================ */
const VISTAS = ['catalogo', 'perfil-mascota', 'acceso', 'registro', 'mis-solicitudes', 'panel-fundacion', 'panel-admin'];
const leerHash = () => { const h = location.hash.replace('#', ''); return VISTAS.includes(h) ? h : 'catalogo'; };
const navegar = (v) => { if (location.hash !== '#' + v) location.hash = v; window.scrollTo(0, 0); };
function useRuta() {
  const [r, setR] = useState(leerHash());
  useEffect(() => { const f = () => setR(leerHash()); window.addEventListener('hashchange', f); return () => window.removeEventListener('hashchange', f); }, []);
  return r;
}

const edadTexto = (m) => { if (m < 12) return m + (m === 1 ? ' mes' : ' meses'); const a = Math.floor(m / 12); return a + (a === 1 ? ' año' : ' años'); };
const etapa = (m) => m < 12 ? 'Cachorro' : m <= 84 ? 'Adulto' : 'Senior';
const codigo = (id) => 'PC-' + String(id).padStart(4, '0');
const fechaLarga = (f) => new Date(f + 'T12:00:00').toLocaleDateString('es-CO', { day: 'numeric', month: 'short', year: 'numeric' });
const clasePill = (e) => e.replace(' ', '-');
const SALUD = ['Vacunado', 'Desparasitado', 'Esterilizado'];
const PELAJES = ['#C98B4E', '#3B2F2A', '#E3C48F', '#B5652E', '#7A5534', '#EFE6D6', '#8E949C', '#F4F1EC'];
function oscurecer(hex, f) {
  const n = parseInt(hex.slice(1), 16);
  const c = (s) => Math.max(0, Math.min(255, Math.round(((n >> s) & 255) * f)));
  return '#' + [16, 8, 0].map(c).map(x => x.toString(16).padStart(2, '0')).join('');
}

function Perro({ ap, size = 150 }) {
  const { pelaje = '#C98B4E', orejas = 'caidas', mancha = false } = ap || {};
  const oreja = oscurecer(pelaje, 0.78);
  const claro = parseInt(pelaje.slice(1, 3), 16) > 200;
  const hocico = claro ? '#FFFFFF' : oscurecer(pelaje, 1.35);
  return (
    <svg viewBox="0 0 120 120" width={size} height={size} role="img" aria-label="Ilustración del perro">
      <ellipse cx="60" cy="112" rx="34" ry="5" fill="currentColor" opacity=".08" />
      {orejas === 'paradas' && <>
        <path d="M27 54 L33 12 L55 36 Z" fill={oreja} /><path d="M93 54 L87 12 L65 36 Z" fill={oreja} />
        <path d="M33 40 L36 22 L46 34 Z" fill="#E9A6A0" opacity=".7" /><path d="M87 40 L84 22 L74 34 Z" fill="#E9A6A0" opacity=".7" />
      </>}
      <ellipse cx="60" cy="64" rx="35" ry="37" fill={pelaje} />
      {mancha && <ellipse cx="45" cy="56" rx="14" ry="13" fill={oreja} />}
      {orejas === 'caidas' && <>
        <ellipse cx="25" cy="62" rx="12" ry="27" fill={oreja} transform="rotate(14 25 62)" />
        <ellipse cx="95" cy="62" rx="12" ry="27" fill={oreja} transform="rotate(-14 95 62)" />
      </>}
      <ellipse cx="60" cy="84" rx="21" ry="16" fill={hocico} />
      <circle cx="46" cy="58" r="5.2" fill="#FBF6EE" /><circle cx="74" cy="58" r="5.2" fill="#FBF6EE" />
      <circle cx="46.5" cy="58.5" r="3.6" fill="#1B1714" /><circle cx="74.5" cy="58.5" r="3.6" fill="#1B1714" />
      <circle cx="47.6" cy="57.2" r="1.1" fill="#fff" /><circle cx="75.6" cy="57.2" r="1.1" fill="#fff" />
      <ellipse cx="60" cy="76" rx="7.5" ry="5.2" fill="#1B1714" />
      <path d="M60 81 v5 M60 86 q-5 4.5 -9.5 1 M60 86 q5 4.5 9.5 1" stroke="#1B1714" strokeWidth="2" fill="none" strokeLinecap="round" />
    </svg>
  );
}
const Pill = ({ e }) => <span className={'pill ' + clasePill(e)}>{e}</span>;
const Logo = () => (
  <span className="logo-mark"><svg width="18" height="18" viewBox="0 0 24 24" fill="var(--brand-ink)" aria-hidden="true">
    <ellipse cx="12" cy="16" rx="5" ry="4.2" /><circle cx="5.5" cy="10" r="2.3" /><circle cx="9.5" cy="5.8" r="2.3" /><circle cx="14.5" cy="5.8" r="2.3" /><circle cx="18.5" cy="10" r="2.3" />
  </svg></span>
);
const Mini = ({ ap, size }) => <span className="mini" style={{ width: size + 'px' }}><Perro ap={ap} size={size} /></span>;

/* ============================================================
   5. COMPONENTES DE PANTALLA
   ============================================================ */
function TarjetaMascota({ mascota, alAbrir }) {
  return (
    <article className="card">
      <div className="pic">
        <span className="mono">{codigo(mascota.id)}</span>
        <span className="estado"><Pill e={mascota.estado} /></span>
        <Perro ap={mascota.ap} size={150} />
      </div>
      <div className="body">
        <div><h3>{mascota.nombre}</h3><p className="meta">{mascota.raza} · {edadTexto(mascota.edadMeses)} · {mascota.sexo} · {mascota.tamano}</p></div>
        <div className="chips">{SALUD.map(s => <span key={s} className={'chip' + (mascota.salud.includes(s) ? '' : ' off')}>{s}</span>)}</div>
        <div className="foot">
          <span className="muted small-text">{mascota.fundacion?.nombre} · {mascota.fundacion?.ciudad}</span>
          <button className="btn small" onClick={() => alAbrir(mascota.id)}>Ver perfil</button>
        </div>
      </div>
    </article>
  );
}

const FILTROS_VACIOS = { q: '', etapa: '', tamano: '', salud: '', estado: 'activos' };
function Catalogo() {
  const { abrirMascota } = useUI();
  const [mascotas, setMascotas] = useState([]);
  const [cargando, setCargando] = useState(true);
  const [error, setError] = useState('');
  const [f, setF] = useState(FILTROS_VACIOS);
  // useEffect: consumir la API REST al montar la vista
  useEffect(() => {
    eje.get('/api/mascotas')
      .then(respuesta => { setMascotas(respuesta.datos); setCargando(false); })
      .catch(e => { setError(msgError(e)); setCargando(false); });
  }, []);
  const q = f.q.trim().toLowerCase();
  const visibles = mascotas.filter(m =>
    (f.estado === 'todos' || (f.estado === 'activos' ? m.estado !== 'Adoptado' : m.estado === f.estado)) &&
    (!q || m.nombre.toLowerCase().includes(q) || m.raza.toLowerCase().includes(q)) &&
    (!f.etapa || etapa(m.edadMeses) === f.etapa) && (!f.tamano || m.tamano === f.tamano) && (!f.salud || m.salud.includes(f.salud)));
  const set = (k) => (e) => setF({ ...f, [k]: e.target.value });
  const cuenta = (e) => cargando ? '–' : mascotas.filter(m => m.estado === e).length;
  return <>
    <section className="hero">
      <div>
        <span className="label">Adopción responsable de caninos</span>
        <h1 className="mt6">Encuentra al perro que está esperando tu hogar</h1>
        <p>Catálogo centralizado de las fundaciones aliadas. Filtra por edad, tamaño y estado de salud, y envía tu postulación en línea.</p>
      </div>
      <div className="hero-stats">
        <div className="stat"><b>{cuenta('Disponible')}</b><span>disponibles</span></div>
        <div className="stat"><b>{cuenta('En proceso')}</b><span>en proceso</span></div>
        <div className="stat"><b>{FUNDACIONES.length}</b><span>fundaciones</span></div>
      </div>
    </section>
    <form className="filters" onSubmit={e => e.preventDefault()} aria-label="Filtros del catálogo">
      <div className="field search"><label htmlFor="f-q">Buscar por nombre o raza</label><input id="f-q" type="search" placeholder="Ej: Toby, labrador…" value={f.q} onChange={set('q')} /></div>
      <div className="field"><label htmlFor="f-etapa">Edad</label><select id="f-etapa" value={f.etapa} onChange={set('etapa')}><option value="">Todas</option><option>Cachorro</option><option>Adulto</option><option>Senior</option></select></div>
      <div className="field"><label htmlFor="f-tam">Tamaño</label><select id="f-tam" value={f.tamano} onChange={set('tamano')}><option value="">Todos</option><option>Pequeño</option><option>Mediano</option><option>Grande</option></select></div>
      <div className="field"><label htmlFor="f-salud">Estado de salud</label><select id="f-salud" value={f.salud} onChange={set('salud')}><option value="">Cualquiera</option>{SALUD.map(s => <option key={s}>{s}</option>)}</select></div>
      <div className="field"><label htmlFor="f-estado">Disponibilidad</label><select id="f-estado" value={f.estado} onChange={set('estado')}><option value="activos">Sin adoptar</option><option value="Disponible">Solo disponibles</option><option value="Adoptado">Adoptados</option><option value="todos">Todos</option></select></div>
      <button type="button" className="btn ghost" onClick={() => setF(FILTROS_VACIOS)}>Limpiar</button>
    </form>
    {cargando ? <div className="loading" aria-label="Cargando catálogo">{[1, 2, 3, 4].map(i => <div key={i} className="skeleton" />)}</div>
      : error ? <div className="empty">{error}</div>
      : visibles.length === 0 ? <div className="empty"><h3>Ningún perro coincide con esos filtros</h3><p className="mt6">Prueba con otra edad o tamaño, o pulsa «Limpiar».</p></div>
      : <>
        <p className="muted result-count">{visibles.length} {visibles.length === 1 ? 'perro' : 'perros'} en el catálogo</p>
        <div className="grid">{visibles.map(m => <TarjetaMascota key={m.id} mascota={m} alAbrir={abrirMascota} />)}</div>
      </>}
  </>;
}

function Campo({ id, etiqueta, error, hint, children, className = '' }) {
  return (
    <div className={'field ' + className + (error ? ' invalid' : '')}>
      <label htmlFor={id}>{etiqueta}</label>
      {children}
      {error ? <span className="err" role="alert">{error}</span> : hint ? <span className="hint">{hint}</span> : null}
    </div>
  );
}

function FormPostulacion({ mascota, alEnviar }) {
  const { cabeceras } = useAuth(); const { aviso } = useUI();
  const [v, setV] = useState({ telefono: '', vivienda: '', patio: '', otrasMascotas: '', horasSolo: '', motivo: '', seguimiento: false });
  const [err, setErr] = useState({}); const [enviando, setEnviando] = useState(false);
  const set = (k) => (e) => { setV({ ...v, [k]: e.target.type === 'checkbox' ? e.target.checked : e.target.value }); setErr(x => ({ ...x, [k]: undefined })); };
  const validar = () => {
    const x = {};
    if (!/^3\d{2}\s?\d{3}\s?\d{4}$/.test(v.telefono.trim())) x.telefono = 'Escribe un celular colombiano de 10 dígitos (ej: 310 555 0142).';
    if (!v.vivienda) x.vivienda = 'Selecciona el tipo de vivienda.';
    if (!v.patio) x.patio = 'Indica si la vivienda tiene patio.';
    if (v.horasSolo === '' || +v.horasSolo < 0 || +v.horasSolo > 24) x.horasSolo = 'Indica un número entre 0 y 24.';
    if (v.motivo.trim().length < 30) x.motivo = 'Cuéntanos un poco más (mínimo 30 caracteres).';
    if (!v.seguimiento) x.seguimiento = 'Debes aceptar el seguimiento post-adopción.';
    setErr(x); return Object.keys(x).length === 0;
  };
  const enviar = async (e) => {
    e.preventDefault(); if (!validar()) return; setEnviando(true);
    try {
      await eje.post('/api/solicitudes', { ...v, horasSolo: +v.horasSolo, mascotaId: mascota.id }, cabeceras);
      aviso('Postulación enviada. Verás su estado en «Mis solicitudes».');
      alEnviar();
    } catch (e2) { aviso(msgError(e2), 'error'); setEnviando(false); }
  };
  const largo = v.motivo.trim().length;
  return (
    <form className="panel stack" onSubmit={enviar} noValidate id="form-postulacion">
      <div><h2>Formulario de postulación</h2><p className="muted">Para adoptar a {mascota.nombre}. Los campos sin «opcional» son obligatorios.</p></div>
      <div className="form-grid">
        <Campo id="p-tel" etiqueta="Celular de contacto" error={err.telefono}><input id="p-tel" inputMode="tel" value={v.telefono} onChange={set('telefono')} placeholder="310 555 0142" /></Campo>
        <Campo id="p-viv" etiqueta="Tipo de vivienda" error={err.vivienda}><select id="p-viv" value={v.vivienda} onChange={set('vivienda')}><option value="">Selecciona…</option><option>Casa</option><option>Apartamento</option><option>Finca</option></select></Campo>
        <div className={'field' + (err.patio ? ' invalid' : '')}>
          <span className="label-text">¿Tiene patio o zona verde?</span>
          <div className="radio-row">{['Sí', 'No'].map(o => <label key={o} className="check"><input type="radio" name="patio" id={'p-patio-' + (o === 'Sí' ? 'si' : 'no')} value={o} checked={v.patio === o} onChange={set('patio')} /> {o}</label>)}</div>
          {err.patio && <span className="err">{err.patio}</span>}
        </div>
        <Campo id="p-horas" etiqueta="Horas que pasaría solo al día" error={err.horasSolo}><input id="p-horas" type="number" min="0" max="24" value={v.horasSolo} onChange={set('horasSolo')} /></Campo>
        <Campo id="p-otras" className="full" etiqueta="Otras mascotas en casa (opcional)" hint="Especie y edad, si aplica."><input id="p-otras" value={v.otrasMascotas} onChange={set('otrasMascotas')} /></Campo>
        <Campo id="p-motivo" className="full" etiqueta="¿Por qué quieres adoptar?" error={err.motivo} hint={largo + ' de 30 caracteres mínimos'}><textarea id="p-motivo" value={v.motivo} onChange={set('motivo')} /></Campo>
        <div className={'full field' + (err.seguimiento ? ' invalid' : '')}>
          <label className="check"><input id="p-seg" type="checkbox" checked={v.seguimiento} onChange={set('seguimiento')} /> Acepto visitas y reportes de seguimiento post-adopción durante los primeros 6 meses.</label>
          {err.seguimiento && <span className="err">{err.seguimiento}</span>}
        </div>
      </div>
      <div><button className="btn" disabled={enviando}>{enviando ? 'Enviando…' : 'Enviar postulación'}</button></div>
    </form>
  );
}

function PerfilMascota() {
  const { mascotaSel } = useUI(); const { estado } = useAuth();
  const [m, setM] = useState(null); const [error, setError] = useState(''); const [abierto, setAbierto] = useState(false);
  useEffect(() => {
    if (!mascotaSel) { navegar('catalogo'); return; }
    eje.get('/api/mascotas/' + mascotaSel).then(r => setM(r.datos)).catch(e => setError(msgError(e)));
  }, [mascotaSel]);
  useEffect(() => { if (abierto) document.getElementById('form-postulacion')?.scrollIntoView({ behavior: 'smooth', block: 'start' }); }, [abierto]);
  if (error) return <div className="empty">{error} <button className="btn link" onClick={() => navegar('catalogo')}>Volver al catálogo</button></div>;
  if (!m) return <div className="skeleton tall" />;
  const rol = estado.usuario?.rol;
  let accion = null;
  if (m.estado === 'Adoptado') accion = <div className="notice info">{m.nombre} ya encontró un hogar. Revisa el catálogo para conocer otros perros disponibles.</div>;
  else if (!estado.autenticado) accion = <div className="notice">Para postularte necesitas una cuenta de adoptante. <button className="btn link" onClick={() => navegar('acceso')}>Inicia sesión</button> o <button className="btn link" onClick={() => navegar('registro')}>crea tu cuenta</button>.</div>;
  else if (rol !== 'Adoptante') accion = <div className="notice info">Estás conectado como {rol}. Solo las cuentas de adoptante pueden enviar postulaciones.</div>;
  else if (!abierto) accion = <div className="row-wrap"><button className="btn" onClick={() => setAbierto(true)}>Quiero adoptar a {m.nombre}</button>{m.estado === 'En proceso' && <span className="muted small-text">Ya tiene postulaciones en revisión; aún puedes enviar la tuya.</span>}</div>;
  return <>
    <button className="btn link self-start" onClick={() => navegar('catalogo')}>← Volver al catálogo</button>
    <section className="profile">
      <div className="pic"><Perro ap={m.ap} size={240} /></div>
      <div>
        <div className="row-wrap"><span className="mono muted">{codigo(m.id)}</span><Pill e={m.estado} /></div>
        <h1 className="mt6">{m.nombre}</h1>
        <p className="muted">{m.fundacion?.nombre} · {m.fundacion?.ciudad}</p>
        <div className="facts">
          <div><span className="label">Raza</span><b>{m.raza}</b></div>
          <div><span className="label">Edad</span><b>{edadTexto(m.edadMeses)} · {etapa(m.edadMeses)}</b></div>
          <div><span className="label">Sexo</span><b>{m.sexo}</b></div>
          <div><span className="label">Tamaño</span><b>{m.tamano}</b></div>
        </div>
        <span className="label">Carnet de salud</span>
        <div className="chips carnet">{SALUD.map(s => <span key={s} className={'chip' + (m.salud.includes(s) ? '' : ' off')}>{m.salud.includes(s) ? '✓ ' : ''}{s}</span>)}</div>
        <p className="prose">{m.descripcion}</p>
        <div className="mt18">{accion}</div>
      </div>
    </section>
    {abierto && rol === 'Adoptante' && m.estado !== 'Adoptado' && <FormPostulacion mascota={m} alEnviar={() => navegar('mis-solicitudes')} />}
  </>;
}

const INICIO_ROL = { Adoptante: 'catalogo', 'Fundación': 'panel-fundacion', Administrador: 'panel-admin' };
const ROLES_VISTA = { 'mis-solicitudes': ['Adoptante'], 'panel-fundacion': ['Fundación'], 'panel-admin': ['Administrador'] };
const destinoPermitido = (vista, rol) => !!vista && (!ROLES_VISTA[vista] || ROLES_VISTA[vista].includes(rol));
let cerrandoSesion = false;
function Acceso() {
  const { despacho } = useAuth(); const { aviso, destino, setDestino } = useUI();
  const [correo, setCorreo] = useState(''); const [contrasena, setContrasena] = useState('');
  const [error, setError] = useState(''); const [enviando, setEnviando] = useState(false);
  const enviar = async (e) => {
    e.preventDefault(); setError('');
    if (!correo.trim() || !contrasena) { setError('Escribe tu correo y tu contraseña.'); return; }
    setEnviando(true);
    try {
      const respuesta = await eje.post('/api/login', { correo, contrasena });
      despacho({ tipo: 'LOGIN_EXITOSO', cargaUtil: respuesta.datos });
      aviso('Bienvenido, ' + respuesta.datos.usuario.nombre + '.');
      const rol = respuesta.datos.usuario.rol;
      const ir = destinoPermitido(destino, rol) ? destino : INICIO_ROL[rol];
      setDestino(null); navegar(ir);
    } catch (e2) { setError(msgError(e2)); setEnviando(false); }
  };
  const demos = [['Adoptante', 'adoptante@petcare.co'], ['Fundación', 'fundacion@petcare.co'], ['Administrador', 'admin@petcare.co']];
  return (
    <section className="auth">
      <div><h1>Iniciar sesión</h1><p className="muted mt6">Accede según tu rol: adoptante, fundación o administrador.</p></div>
      {destino && <div className="notice">Inicia sesión para continuar a esa sección.</div>}
      <form className="panel stack" onSubmit={enviar} noValidate>
        <Campo id="l-correo" etiqueta="Correo electrónico"><input id="l-correo" type="email" autoComplete="username" value={correo} onChange={e => setCorreo(e.target.value)} /></Campo>
        <Campo id="l-pass" etiqueta="Contraseña"><input id="l-pass" type="password" autoComplete="current-password" value={contrasena} onChange={e => setContrasena(e.target.value)} /></Campo>
        {error && <div className="field invalid"><span className="err" role="alert">{error}</span></div>}
        <button className="btn" disabled={enviando}>{enviando ? 'Validando…' : 'Ingresar'}</button>
        <p className="muted small-text">¿No tienes cuenta? <button type="button" className="btn link" onClick={() => navegar('registro')}>Regístrate como adoptante</button></p>
      </form>
      <div className="panel">
        <span className="label">Cuentas de prueba del prototipo</span>
        <p className="muted small-text demo-note">Contraseña de todas: <span className="mono">petcare123</span>. Pulsa una para llenar el formulario.</p>
        <div className="demo">{demos.map(([r, c]) => <button key={r} type="button" onClick={() => { setCorreo(c); setContrasena('petcare123'); setError(''); }}><span><b>{r}</b><br /><span className="mono muted">{c}</span></span><span className="muted">Usar →</span></button>)}</div>
      </div>
    </section>
  );
}

function Registro() {
  const { despacho } = useAuth(); const { aviso, destino, setDestino } = useUI();
  const [v, setV] = useState({ nombre: '', correo: '', ciudad: '', contrasena: '', confirmar: '' });
  const [err, setErr] = useState({}); const [enviando, setEnviando] = useState(false);
  const set = (k) => (e) => { setV({ ...v, [k]: e.target.value }); setErr(x => ({ ...x, [k]: undefined })); };
  const enviar = async (e) => {
    e.preventDefault(); const x = {};
    if (v.nombre.trim().length < 3) x.nombre = 'Escribe tu nombre completo.';
    if (!/^[^\s@]+@[^\s@]+\.[^\s@]{2,}$/.test(v.correo.trim())) x.correo = 'Escribe un correo válido (ej: nombre@correo.co).';
    if (!v.ciudad.trim()) x.ciudad = 'Indica tu ciudad o municipio.';
    if (v.contrasena.length < 8 || !/\d/.test(v.contrasena)) x.contrasena = 'Usa al menos 8 caracteres e incluye un número.';
    if (v.confirmar !== v.contrasena) x.confirmar = 'Las contraseñas no coinciden.';
    setErr(x); if (Object.keys(x).length) return; setEnviando(true);
    try {
      const r = await eje.post('/api/usuarios', { nombre: v.nombre.trim(), correo: v.correo.trim(), ciudad: v.ciudad.trim(), contrasena: v.contrasena });
      despacho({ tipo: 'LOGIN_EXITOSO', cargaUtil: r.datos });
      aviso('Cuenta creada. Ya puedes postularte a una adopción.');
      const ir = destinoPermitido(destino, 'Adoptante') ? destino : 'catalogo'; setDestino(null); navegar(ir);
    } catch (e2) { setErr({ correo: msgError(e2) }); setEnviando(false); }
  };
  return (
    <section className="auth">
      <div><h1>Crear cuenta de adoptante</h1><p className="muted mt6">Con tu cuenta podrás enviar postulaciones y seguir su estado.</p></div>
      <form className="panel stack" onSubmit={enviar} noValidate>
        <Campo id="r-nombre" etiqueta="Nombre completo" error={err.nombre}><input id="r-nombre" autoComplete="name" value={v.nombre} onChange={set('nombre')} /></Campo>
        <Campo id="r-correo" etiqueta="Correo electrónico" error={err.correo}><input id="r-correo" type="email" autoComplete="email" value={v.correo} onChange={set('correo')} /></Campo>
        <Campo id="r-ciudad" etiqueta="Ciudad o municipio" error={err.ciudad}><input id="r-ciudad" value={v.ciudad} onChange={set('ciudad')} /></Campo>
        <Campo id="r-pass" etiqueta="Contraseña" error={err.contrasena} hint="Mínimo 8 caracteres, con al menos un número."><input id="r-pass" type="password" autoComplete="new-password" value={v.contrasena} onChange={set('contrasena')} /></Campo>
        <Campo id="r-conf" etiqueta="Confirmar contraseña" error={err.confirmar}><input id="r-conf" type="password" autoComplete="new-password" value={v.confirmar} onChange={set('confirmar')} /></Campo>
        <button className="btn" disabled={enviando}>{enviando ? 'Creando cuenta…' : 'Crear cuenta'}</button>
        <p className="muted small-text">¿Ya tienes cuenta? <button type="button" className="btn link" onClick={() => navegar('acceso')}>Inicia sesión</button></p>
      </form>
    </section>
  );
}

function useSolicitudes() {
  const { cabeceras } = useAuth(); const [lista, setLista] = useState(null); const [ver, setVer] = useState(0);
  useEffect(() => { eje.get('/api/solicitudes', cabeceras).then(r => setLista(r.datos)).catch(() => setLista([])); }, [ver, cabeceras]);
  return [lista, () => setVer(x => x + 1)];
}

const TEXTO_ESTADO = {
  Pendiente: 'La fundación está revisando tu postulación.',
  Aprobada: '¡Aprobada! La fundación te contactará para coordinar la entrega y el seguimiento.',
  Rechazada: 'La fundación no aprobó esta postulación. Puedes postularte a otro perro.',
};
function MisSolicitudes() {
  const [lista] = useSolicitudes(); const { abrirMascota } = useUI();
  return <>
    <div><h1>Mis solicitudes</h1><p className="muted mt6">Estado de tus postulaciones de adopción.</p></div>
    {lista === null ? <div className="skeleton short" />
      : lista.length === 0 ? <div className="empty"><h3>Aún no te has postulado</h3><p className="mt6 mb14">Explora el catálogo y elige al perro que quieres adoptar.</p><button className="btn" onClick={() => navegar('catalogo')}>Ir al catálogo</button></div>
      : <div className="req-list">{lista.map(s => (
        <article key={s.id} className="req">
          <Mini ap={s.mascota.ap} size={72} />
          <div>
            <h3>{s.mascota.nombre}</h3>
            <p className="muted small-text">Solicitud <span className="mono">#{s.id}</span> · enviada el {fechaLarga(s.fecha)} · {s.mascota.fundacion?.nombre}</p>
            <p className="mt6">{TEXTO_ESTADO[s.estado]}</p>
            {s.mascota.id && <button className="btn link mt6 small-text" onClick={() => abrirMascota(s.mascota.id)}>Ver perfil de {s.mascota.nombre}</button>}
          </div>
          <Pill e={s.estado} />
        </article>))}</div>}
  </>;
}

const VACIA = { nombre: '', raza: '', edadMeses: '', sexo: 'Macho', tamano: 'Mediano', salud: [], estado: 'Disponible', descripcion: '', ap: { pelaje: '#C98B4E', orejas: 'caidas', mancha: false } };
function EditorMascota({ inicial, alCerrar, alGuardar }) {
  const [v, setV] = useState(() => { const b = inicial || VACIA; return { ...b, ap: { ...b.ap }, salud: [...b.salud] }; });
  const [err, setErr] = useState({}); const [guardando, setGuardando] = useState(false);
  const set = (k) => (e) => { setV({ ...v, [k]: e.target.value }); setErr(x => ({ ...x, [k]: undefined })); };
  const setAp = (k, val) => setV({ ...v, ap: { ...v.ap, [k]: val } });
  const toggleSalud = (s) => setV({ ...v, salud: v.salud.includes(s) ? v.salud.filter(x => x !== s) : [...v.salud, s] });
  useEffect(() => {
    const f = (e) => { if (e.key === 'Escape') alCerrar(); };
    window.addEventListener('keydown', f); document.getElementById('e-nombre')?.focus();
    return () => window.removeEventListener('keydown', f);
  }, []);
  const guardar = async (e) => {
    e.preventDefault(); const x = {};
    if (!v.nombre.trim()) x.nombre = 'El nombre es obligatorio.';
    if (!v.raza.trim()) x.raza = 'Escribe la raza o «Criollo».';
    if (!(Number.isInteger(+v.edadMeses) && +v.edadMeses >= 1 && +v.edadMeses <= 240)) x.edadMeses = 'Escribe un número entero entre 1 y 240.';
    if (v.descripcion.trim().length < 15) x.descripcion = 'Describe su carácter (mínimo 15 caracteres).';
    setErr(x); if (Object.keys(x).length) return; setGuardando(true);
    const { fundacion, ...datos } = v;
    const ok = await alGuardar({ ...datos, nombre: v.nombre.trim(), raza: v.raza.trim(), descripcion: v.descripcion.trim(), edadMeses: +v.edadMeses, salud: SALUD.filter(s => v.salud.includes(s)) });
    if (!ok) setGuardando(false);
  };
  const edad = +v.edadMeses;
  return (
    <div className="modal-back" onMouseDown={(e) => { if (e.target === e.currentTarget) alCerrar(); }}>
      <form className="modal" role="dialog" aria-modal="true" aria-labelledby="ed-t" onSubmit={guardar} noValidate>
        <header><h2 id="ed-t">{inicial ? 'Editar a ' + inicial.nombre : 'Registrar nueva mascota'}</h2><button type="button" className="btn ghost small" onClick={alCerrar}>Cerrar</button></header>
        <div className="pet-editor">
          <div className="stack-sm">
            <div className="preview"><Perro ap={v.ap} size={140} /></div>
            <span className="label">Pelaje</span>
            <div className="swatches">{PELAJES.map(p => <button key={p} type="button" aria-label={'Color de pelaje ' + p} aria-pressed={v.ap.pelaje === p} style={{ background: p }} onClick={() => setAp('pelaje', p)} />)}</div>
            <div className="field"><label htmlFor="e-orejas">Orejas</label><select id="e-orejas" value={v.ap.orejas} onChange={e => setAp('orejas', e.target.value)}><option value="caidas">Caídas</option><option value="paradas">Paradas</option></select></div>
            <label className="check"><input id="e-mancha" type="checkbox" checked={v.ap.mancha} onChange={e => setAp('mancha', e.target.checked)} /> Mancha en el ojo</label>
            <p className="muted tiny">En el producto final aquí se carga la fotografía; el prototipo usa una ilustración.</p>
          </div>
          <div className="form-grid">
            <Campo id="e-nombre" etiqueta="Nombre" error={err.nombre}><input id="e-nombre" value={v.nombre} onChange={set('nombre')} /></Campo>
            <Campo id="e-raza" etiqueta="Raza" error={err.raza}><input id="e-raza" value={v.raza} onChange={set('raza')} placeholder="Criollo" /></Campo>
            <Campo id="e-edad" etiqueta="Edad aproximada (meses)" error={err.edadMeses} hint={edad >= 1 ? edadTexto(edad) + ' · ' + etapa(edad) : 'Ej: 18'}><input id="e-edad" type="number" min="1" max="240" value={v.edadMeses} onChange={set('edadMeses')} /></Campo>
            <Campo id="e-sexo" etiqueta="Sexo"><select id="e-sexo" value={v.sexo} onChange={set('sexo')}><option>Macho</option><option>Hembra</option></select></Campo>
            <Campo id="e-tam" etiqueta="Tamaño"><select id="e-tam" value={v.tamano} onChange={set('tamano')}><option>Pequeño</option><option>Mediano</option><option>Grande</option></select></Campo>
            <Campo id="e-estado" etiqueta="Estado"><select id="e-estado" value={v.estado} onChange={set('estado')}><option>Disponible</option><option>En proceso</option><option>Adoptado</option></select></Campo>
            <div className="full field"><span className="label-text">Estado médico</span><div className="radio-row">{SALUD.map(s => <label key={s} className="check"><input type="checkbox" id={'e-s-' + s} checked={v.salud.includes(s)} onChange={() => toggleSalud(s)} /> {s}</label>)}</div></div>
            <Campo id="e-desc" className="full" etiqueta="Descripción" error={err.descripcion}><textarea id="e-desc" value={v.descripcion} onChange={set('descripcion')} /></Campo>
          </div>
        </div>
        <div className="modal-actions"><button type="button" className="btn ghost" onClick={alCerrar}>Cancelar</button><button className="btn" disabled={guardando}>{guardando ? 'Guardando…' : inicial ? 'Guardar cambios' : 'Registrar mascota'}</button></div>
      </form>
    </div>
  );
}

function PanelFundacion() {
  const { estado, cabeceras } = useAuth(); const { aviso, abrirMascota } = useUI();
  const [tab, setTab] = useState('mascotas'); const [mascotas, setMascotas] = useState(null); const [ver, setVer] = useState(0);
  const [editor, setEditor] = useState(null); const [borrar, setBorrar] = useState(null); const [filtro, setFiltro] = useState('Pendiente');
  const [solicitudes, recargarSol] = useSolicitudes();
  const fid = estado.usuario.fundacionId;
  useEffect(() => { eje.get('/api/mascotas').then(r => setMascotas(r.datos.filter(m => m.fundacionId === fid))); }, [ver]);
  const refrescar = () => { setVer(x => x + 1); recargarSol(); };
  const guardar = async (datos) => {
    try {
      if (editor.id) { await eje.put('/api/mascotas/' + editor.id, datos, cabeceras); aviso(datos.nombre + ' se actualizó.'); }
      else { await eje.post('/api/mascotas', datos, cabeceras); aviso(datos.nombre + ' quedó publicado en el catálogo.'); }
      setEditor(null); refrescar(); return true;
    } catch (e) { aviso(msgError(e), 'error'); return false; }
  };
  const eliminar = async (m) => {
    try { await eje.delete('/api/mascotas/' + m.id, cabeceras); aviso(m.nombre + ' se eliminó del catálogo.'); refrescar(); }
    catch (e) { aviso(msgError(e), 'error'); }
    setBorrar(null);
  };
  const evaluar = async (s, nuevo) => {
    try {
      await eje.put('/api/solicitudes/' + s.id, { estado: nuevo }, cabeceras);
      aviso('Solicitud #' + s.id + (nuevo === 'Aprobada' ? ' aprobada: ' + s.mascota.nombre + ' pasa a Adoptado.' : ' rechazada.'));
      refrescar();
    } catch (e) { aviso(msgError(e), 'error'); }
  };
  const pend = solicitudes ? solicitudes.filter(s => s.estado === 'Pendiente').length : 0;
  const listaSol = solicitudes ? solicitudes.filter(s => filtro === 'Todas' || s.estado === filtro) : null;
  const fund = FUNDACIONES.find(f => f.id === fid);
  return <>
    <div className="page-head">
      <div><span className="label">Panel de fundación</span><h1 className="mt4">{fund?.nombre}</h1><p className="muted">{fund?.ciudad} · gestión de mascotas y evaluación de solicitudes</p></div>
      <button className="btn" onClick={() => setEditor({})}>+ Registrar mascota</button>
    </div>
    <div className="tabs" role="tablist">
      <button role="tab" aria-selected={tab === 'mascotas'} onClick={() => setTab('mascotas')}>Mascotas<span className="count">{mascotas ? mascotas.length : '…'}</span></button>
      <button role="tab" aria-selected={tab === 'solicitudes'} onClick={() => setTab('solicitudes')}>Solicitudes<span className="count">{pend} pendientes</span></button>
    </div>
    {tab === 'mascotas' ? (mascotas === null ? <div className="skeleton short" /> : mascotas.length === 0 ? <div className="empty">Aún no hay mascotas registradas. Usa «Registrar mascota».</div> : (
      <div className="table-wrap"><table>
        <thead><tr><th>Mascota</th><th>Edad</th><th>Tamaño</th><th>Estado médico</th><th>Estado</th><th>Acciones</th></tr></thead>
        <tbody>{mascotas.map(m => (
          <tr key={m.id}>
            <td><div className="row-pet"><Mini ap={m.ap} size={44} /><span><b>{m.nombre}</b><br /><span className="mono muted">{codigo(m.id)} · {m.raza}</span></span></div></td>
            <td>{edadTexto(m.edadMeses)}</td><td>{m.tamano}</td><td>{m.salud.join(', ') || 'Sin registro'}</td><td><Pill e={m.estado} /></td>
            <td>{borrar === m.id
              ? <div className="confirm"><span>¿Eliminar a {m.nombre}?</span><button className="btn bad small" onClick={() => eliminar(m)}>Sí, eliminar</button><button className="btn ghost small" onClick={() => setBorrar(null)}>Cancelar</button></div>
              : <div className="actions"><button className="btn ghost small" onClick={() => abrirMascota(m.id)}>Ver</button><button className="btn ghost small" onClick={() => setEditor(m)}>Editar</button><button className="btn ghost small" onClick={() => setBorrar(m.id)}>Eliminar</button></div>}</td>
          </tr>))}</tbody>
      </table></div>))
      : <>
        <div className="tabs flat" role="tablist" aria-label="Filtrar solicitudes">{['Pendiente', 'Aprobada', 'Rechazada', 'Todas'].map(x => <button key={x} role="tab" aria-selected={filtro === x} onClick={() => setFiltro(x)}>{x === 'Todas' ? x : x + 's'}</button>)}</div>
        {listaSol === null ? <div className="skeleton short" /> : listaSol.length === 0 ? <div className="empty">No hay solicitudes en este estado.</div>
          : <div className="req-list">{listaSol.map(s => (
            <article key={s.id} className="req">
              <Mini ap={s.mascota.ap} size={72} />
              <div>
                <h3>{s.adoptante?.nombre} → {s.mascota.nombre}</h3>
                <p className="muted small-text">Solicitud <span className="mono">#{s.id}</span> · {fechaLarga(s.fecha)} · {s.adoptante?.correo}</p>
                <div className="kv"><div><span>Celular</span><br />{s.telefono}</div><div><span>Vivienda</span><br />{s.vivienda} · patio: {s.patio}</div><div><span>Horas solo</span><br />{s.horasSolo} h/día</div><div><span>Otras mascotas</span><br />{s.otrasMascotas || 'Ninguna'}</div></div>
                <blockquote>{s.motivo}</blockquote>
              </div>
              <div className="req-side"><Pill e={s.estado} />{s.estado === 'Pendiente' && <div className="actions"><button className="btn ok small" onClick={() => evaluar(s, 'Aprobada')}>Aprobar</button><button className="btn ghost small" onClick={() => evaluar(s, 'Rechazada')}>Rechazar</button></div>}</div>
            </article>))}</div>}
      </>}
    {editor && <EditorMascota inicial={editor.id ? editor : null} alCerrar={() => setEditor(null)} alGuardar={guardar} />}
  </>;
}

function useBitacora() {
  const [, f] = useState(0);
  useEffect(() => { const o = () => f(x => x + 1); oyentes.add(o); return () => oyentes.delete(o); }, []);
  return bitacora;
}
const ENDPOINTS = [
  { m: 'GET', u: '/api/mascotas', token: false },
  { m: 'GET', u: '/api/mascotas/1', token: false },
  { m: 'GET', u: '/api/solicitudes', token: true },
  { m: 'GET', u: '/api/usuarios', token: true },
  { m: 'GET', u: '/api/usuarios', token: false, nota: 'sin token' },
  { m: 'GET', u: '/api/mascotas/999', token: false, nota: 'id inexistente' },
];
const NOMBRE_HTTP = { 200: 'OK', 201: 'Creado', 401: 'No autorizado', 403: 'Prohibido', 404: 'No encontrado', 409: 'Conflicto' };
function PanelAdmin() {
  const { estado, cabeceras } = useAuth(); const { aviso } = useUI();
  const [usuarios, setUsuarios] = useState(null); const [ver, setVer] = useState(0); const [prueba, setPrueba] = useState({});
  const [solicitudes] = useSolicitudes(); const log = useBitacora(); const [mascotas, setMascotas] = useState([]);
  useEffect(() => {
    eje.get('/api/usuarios', cabeceras).then(r => setUsuarios(r.datos)).catch(e => aviso(msgError(e), 'error'));
    eje.get('/api/mascotas').then(r => setMascotas(r.datos));
  }, [ver]);
  const alternar = async (u) => {
    try { await eje.put('/api/usuarios/' + u.id, { activo: !u.activo }, cabeceras); aviso(u.nombre + (u.activo ? ' quedó desactivado.' : ' quedó activo.')); setVer(x => x + 1); }
    catch (e) { aviso(msgError(e), 'error'); }
  };
  const probar = async (i, ep) => {
    setPrueba(p => ({ ...p, [i]: { t: '…' } }));
    try { const r = await eje.get(ep.u, ep.token ? cabeceras : {}); setPrueba(p => ({ ...p, [i]: { ok: true, t: r.estado + ' ' + NOMBRE_HTTP[r.estado] } })); }
    catch (e) { const c = e.respuesta.estado; setPrueba(p => ({ ...p, [i]: { ok: false, t: c + ' ' + (NOMBRE_HTTP[c] || 'Error') } })); }
  };
  const stats = [
    [usuarios ? usuarios.length : '–', 'usuarios'],
    [mascotas.filter(m => m.estado === 'Disponible').length, 'mascotas disponibles'],
    [solicitudes ? solicitudes.filter(s => s.estado === 'Pendiente').length : '–', 'solicitudes pendientes'],
    [solicitudes ? solicitudes.filter(s => s.estado === 'Aprobada').length : '–', 'adopciones aprobadas'],
  ];
  return <>
    <div><span className="label">Administrador del sistema</span><h1 className="mt4">Auditoría y estado de la plataforma</h1></div>
    <div className="hero-stats left">{stats.map(([n, t]) => <div key={t} className="stat"><b>{n}</b><span>{t}</span></div>)}</div>
    <h2>Usuarios registrados</h2>
    <div className="table-wrap"><table>
      <thead><tr><th>Usuario</th><th>Rol</th><th>Ciudad</th><th>Registro</th><th>Estado</th><th>Acción</th></tr></thead>
      <tbody>{(usuarios || []).map(u => (
        <tr key={u.id}>
          <td><b>{u.nombre}</b><br /><span className="mono muted">{u.correo}</span></td><td>{u.rol}</td><td>{u.ciudad || '—'}</td><td>{fechaLarga(u.creado)}</td>
          <td><Pill e={u.activo ? 'Activo' : 'Inactivo'} /></td>
          <td>{u.id === estado.usuario.id ? <span className="muted small-text">Tu cuenta</span> : <button className="btn ghost small" onClick={() => alternar(u)}>{u.activo ? 'Desactivar' : 'Activar'}</button>}</td>
        </tr>))}</tbody>
    </table></div>
    <div className="admin-grid">
      <section className="panel">
        <h3>Verificación de endpoints</h3>
        <p className="muted small-text panel-sub">Equivale a «Try it out» en la documentación Swagger <span className="mono">/api-docs</span>.</p>
        {ENDPOINTS.map((ep, i) => (
          <div key={i} className="endpoint">
            <span className={'verb ' + ep.m}>{ep.m}</span>
            <span className="mono wrap-any">{ep.u}{ep.token && <span className="muted"> (con token)</span>}{ep.nota && <span className="muted"> ({ep.nota})</span>}</span>
            <span className="row-wrap">{prueba[i] && <span className={'mono ' + (prueba[i].ok ? 'txt-ok' : prueba[i].t === '…' ? 'muted' : 'txt-bad')}>{prueba[i].t}</span>}<button className="btn ghost small" onClick={() => probar(i, ep)}>Probar</button></span>
          </div>))}
      </section>
      <section className="panel">
        <h3>Registro de peticiones HTTP</h3>
        <p className="muted small-text panel-sub">Últimas {log.length} llamadas del cliente a la API en esta sesión.</p>
        <div className="log">{log.map((e, i) => <div key={log.length - i}><span className="muted">{e.hora}</span><span>{e.metodo}</span><span className="wrap-any">{e.url}</span><span className={'s' + String(e.estado)[0]}>{e.estado}</span><span className="muted">{e.ms} ms</span></div>)}</div>
      </section>
    </div>
  </>;
}

function RutaProtegida({ roles, vista, children }) {
  const { estado } = useAuth(); const { setDestino, aviso } = useUI();
  const ok = estado.autenticado && roles.includes(estado.usuario.rol);
  useEffect(() => {
    if (!estado.autenticado) { if (cerrandoSesion) return; setDestino(vista); navegar('acceso'); }
    else if (!ok) { aviso('Tu rol no tiene acceso a esa sección.', 'error'); navegar(INICIO_ROL[estado.usuario.rol]); }
  }, [ok, estado.autenticado]);
  return ok ? children : null;
}

/* ============================================================
   6. APLICACIÓN
   ============================================================ */
function App() {
  const ruta = useRuta(); const { estado, despacho } = useAuth();
  const [mascotaSel, setMascotaSel] = useState(() => leerLS('petcare_mascota', null));
  const [destino, setDestino] = useState(null); const [toasts, setToasts] = useState([]); const [reset, setReset] = useState(false);
  const aviso = useCallback((texto, tipo = 'ok') => {
    const id = Math.random(); setToasts(t => [...t, { id, texto, tipo }]);
    setTimeout(() => setToasts(t => t.filter(x => x.id !== id)), 4200);
  }, []);
  const abrirMascota = (id) => { setMascotaSel(id); escribirLS('petcare_mascota', id); navegar('perfil-mascota'); };
  const salir = () => { cerrandoSesion = true; setDestino(null); despacho({ tipo: 'CERRAR_SESION' }); aviso('Sesión cerrada.'); navegar('catalogo'); setTimeout(() => { cerrandoSesion = false; }, 0); };
  const restablecer = () => { db = SEMILLA(); guardarDB(); escribirLS('petcare_sesion', null); location.hash = 'catalogo'; location.reload(); };
  const rol = estado.usuario?.rol;
  const enlaces = [['catalogo', 'Catálogo']];
  if (rol === 'Adoptante') enlaces.push(['mis-solicitudes', 'Mis solicitudes']);
  if (rol === 'Fundación') enlaces.push(['panel-fundacion', 'Panel fundación']);
  if (rol === 'Administrador') enlaces.push(['panel-admin', 'Panel administrador']);
  const actual = ruta === 'perfil-mascota' ? 'catalogo' : ruta;
  let vista;
  switch (ruta) {
    case 'perfil-mascota': vista = <PerfilMascota key={mascotaSel} />; break;
    case 'acceso': vista = estado.autenticado ? <div className="empty">Ya iniciaste sesión como {estado.usuario.nombre}. <button className="btn link" onClick={() => navegar(INICIO_ROL[rol])}>Continuar</button></div> : <Acceso />; break;
    case 'registro': vista = estado.autenticado ? <div className="empty">Ya tienes una sesión abierta como {estado.usuario.nombre}. Cierra sesión para crear otra cuenta.</div> : <Registro />; break;
    case 'mis-solicitudes': vista = <RutaProtegida roles={['Adoptante']} vista="mis-solicitudes"><MisSolicitudes /></RutaProtegida>; break;
    case 'panel-fundacion': vista = <RutaProtegida roles={['Fundación']} vista="panel-fundacion"><PanelFundacion /></RutaProtegida>; break;
    case 'panel-admin': vista = <RutaProtegida roles={['Administrador']} vista="panel-admin"><PanelAdmin /></RutaProtegida>; break;
    default: vista = <Catalogo />;
  }
  return (
    <ContextoUI.Provider value={{ aviso, abrirMascota, mascotaSel, destino, setDestino }}>
      <header className="topbar"><div className="wrap">
        <button className="logo" onClick={() => navegar('catalogo')}><Logo /> PetCare</button>
        <nav className="nav" aria-label="Principal">{enlaces.map(([v, t]) => <button key={v} aria-current={actual === v ? 'page' : undefined} onClick={() => navegar(v)}>{t}</button>)}</nav>
        <div className="session">{estado.autenticado
          ? <><span className="who">{estado.usuario.nombre}</span><span className="rol-chip">{rol}</span><button className="btn ghost small" onClick={salir}>Cerrar sesión</button></>
          : <><button className="btn ghost small" onClick={() => navegar('registro')}>Registrarse</button><button className="btn small" onClick={() => navegar('acceso')}>Ingresar</button></>}</div>
      </div></header>
      <main className="wrap" key={ruta}>{vista}</main>
      <footer className="wrap">
        <span>PetCare App · Prototipo funcional {VERSION} · datos simulados en el navegador</span>
        {reset
          ? <span className="confirm"><span>¿Borrar los cambios y volver a los datos de ejemplo?</span><button className="btn bad small" onClick={restablecer}>Restablecer</button><button className="btn ghost small" onClick={() => setReset(false)}>Cancelar</button></span>
          : <button className="btn link small-text" onClick={() => setReset(true)}>Restablecer datos de demostración</button>}
      </footer>
      <div className="toasts" aria-live="polite">{toasts.map(t => <div key={t.id} className={'toast' + (t.tipo === 'error' ? ' error' : '')}>{t.texto}</div>)}</div>
    </ContextoUI.Provider>
  );
}

ReactDOM.createRoot(document.getElementById('root')).render(<ProveedorAuth><App /></ProveedorAuth>);
