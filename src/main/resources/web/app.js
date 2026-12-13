'use strict';

const $ = id => document.getElementById(id);
const soles = valor => 'S/ ' + Number(valor).toFixed(2);

async function api(ruta, datos) {
  const opciones = datos ? { method: 'POST', body: new URLSearchParams(datos) } : {};
  const respuesta = await fetch('api/' + ruta, opciones);
  const cuerpo = await respuesta.json();
  if (!respuesta.ok) throw new Error(cuerpo.error);
  return cuerpo;
}

function avisar(texto, esError) {
  const caja = $('mensaje');
  caja.textContent = texto;
  caja.className = esError ? 'error' : 'ok';
  caja.hidden = false;
}

function crear(etiqueta, texto) {
  const nodo = document.createElement(etiqueta);
  nodo.textContent = texto;
  return nodo;
}

const items = () => [...document.querySelectorAll('#carta input')]
  .filter(c => Number(c.value) > 0)
  .map(c => `${c.dataset.codigo}:${c.value}`)
  .join(',');

async function actualizarPresupuesto() {
  const seleccion = items();
  const total = seleccion ? (await api('presupuesto', { items: seleccion })).total : 0;
  $('presupuesto').textContent = soles(total);
}

async function cargarPendientes() {
  const pendientes = await api('pedidos');
  $('pendiente').replaceChildren(...pendientes.map(p =>
    new Option(`Pedido ${p.id} · Mesa ${p.mesa} · ${soles(p.total)}`, p.id)));
}

async function iniciar() {
  const [carta, camareros] = await Promise.all([api('carta'), api('camareros')]);
  $('camarero').replaceChildren(...camareros.map(c => new Option(c.nombres, c.dni)));
  $('carta').replaceChildren(...carta.map(plato => {
    const cantidad = document.createElement('input');
    Object.assign(cantidad, { type: 'number', min: 0, value: 0 });
    cantidad.dataset.codigo = plato.codigo;
    cantidad.setAttribute('aria-label', 'Cantidad de ' + plato.nombre);
    cantidad.addEventListener('input', () =>
      actualizarPresupuesto().catch(e => avisar(e.message, true)));
    const celda = document.createElement('td');
    celda.append(cantidad);
    const fila = document.createElement('tr');
    fila.append(crear('td', plato.nombre), crear('td', soles(plato.precio)), celda);
    return fila;
  }));
  await cargarPendientes();
}

$('form-pedido').addEventListener('submit', async evento => {
  evento.preventDefault();
  try {
    const pedido = await api('pedidos', { mesa: $('mesa').value, dni: $('camarero').value, items: items() });
    avisar(`Pedido N° ${pedido.id} registrado por ${soles(pedido.total)}`);
    document.querySelectorAll('#carta input').forEach(c => { c.value = 0; });
    await actualizarPresupuesto();
    await cargarPendientes();
  } catch (e) {
    avisar(e.message, true);
  }
});

$('form-comprobante').addEventListener('submit', async evento => {
  evento.preventDefault();
  try {
    const c = await api('comprobantes', {
      idPedido: $('pendiente').value, tipo: $('tipo').value,
      documento: $('documento').value, razonSocial: $('razon').value
    });
    const datos = [['Comprobante', c.numero], ['Cliente', c.cliente],
      ['Op. gravada', soles(c.baseImponible)], ['IGV 18 %', soles(c.igv)], ['Total', soles(c.total)]];
    $('comprobante').replaceChildren(...datos.flatMap(([k, v]) => [crear('dt', k), crear('dd', v)]));
    $('comprobante').hidden = false;
    avisar(`Comprobante ${c.numero} emitido`);
    await cargarPendientes();
  } catch (e) {
    avisar(e.message, true);
  }
});

iniciar().catch(e => avisar(e.message, true));
