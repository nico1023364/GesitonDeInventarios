// =====================================================================
// Frontend del Sistema de Inventario - consume API REST con fetch
// =====================================================================
// CRUD completo en Productos, Proveedores, Clientes.
// Pedidos: crear con multiples productos, descuenta stock, cambia estado.
// Entregas: registro automatico + gestion manual (programar, eliminar,
// filtrar por pedido o cliente).
//
// Endpoints consumidos:
//   GET    /api/productos
//   POST   /api/productos
//   PUT    /api/productos/{id}
//   DELETE /api/productos/{id}
//   GET    /api/proveedores
//   POST   /api/proveedores
//   PUT    /api/proveedores/{id}
//   DELETE /api/proveedores/{id}
//   GET    /api/clientes
//   POST   /api/clientes
//   PUT    /api/clientes/{id}
//   DELETE /api/clientes/{id}
//   GET    /api/pedidos
//   POST   /api/pedidos               <- crea pedido + descuenta stock + crea entrega pendiente
//   PUT    /api/pedidos/{id}/estado   <- registra automaticamente en historial
//   GET    /api/entregas              <- historial completo
//   POST   /api/entregas              <- programar entrega manualmente
//   DELETE /api/entregas/{id}         <- eliminar entrada del historial
//   GET    /api/entregas/cliente/{id} <- filtrar por cliente (requerido por el parcial)
//   GET    /api/entregas/pedido/{id}  <- filtrar por pedido
// =====================================================================

const API = 'api';

// ---------- Toast ----------
function toast(msg, tipo = '') {
    const el = document.getElementById('toast');
    el.textContent = msg;
    el.className = 'show ' + tipo;
    setTimeout(() => { el.className = ''; }, 3000);
}

// ---------- Helper API ----------
async function api(path, opts = {}) {
    const config = {
        headers: { 'Content-Type': 'application/json' },
        ...opts
    };
    const resp = await fetch(API + path, config);
    if (resp.status === 204) return null;
    const data = await resp.json().catch(() => ({}));
    if (!resp.ok) {
        throw new Error(data.error || ('HTTP ' + resp.status));
    }
    return data;
}

// ---------- Tabs ----------
function activarTab(nombre) {
    document.querySelectorAll('.tab-btn').forEach(b => b.classList.remove('active'));
    document.querySelectorAll('.tab-content').forEach(c => c.classList.remove('active'));
    document.querySelector('.tab-btn[data-tab=' + nombre + ']').classList.add('active');
    document.getElementById('tab-' + nombre).classList.add('active');
}

document.querySelectorAll('.tab-btn').forEach(btn => {
    btn.addEventListener('click', () => activarTab(btn.dataset.tab));
});

// =====================================================================
// PROVEEDORES (CRUD completo)
// =====================================================================
async function listarProveedores() {
    try {
        const data = await api('/proveedores');
        const tbody = document.querySelector('#tabla-proveedores tbody');
        tbody.innerHTML = data.map(p => `
            <tr>
                <td>${p.idProveedor}</td>
                <td>${p.nombre}</td>
                <td>${p.contacto || ''}</td>
                <td>${p.telefono || ''}</td>
                <td>${p.email || ''}</td>
                <td class="acciones-cell">
                    <button class="warning small" onclick='editarProveedor(${JSON.stringify(p)})'>Editar</button>
                    <button class="danger small" onclick="eliminarProveedor(${p.idProveedor})">Eliminar</button>
                </td>
            </tr>
        `).join('');
        document.querySelectorAll('select[name=idProveedor]').forEach(s => {
            const valActual = s.value;
            s.innerHTML = '<option value="">-- Seleccione proveedor --</option>' +
                data.map(p => `<option value="${p.idProveedor}">${p.nombre}</option>`).join('');
            s.value = valActual;
        });
    } catch (e) { toast('Error: ' + e.message, 'error'); }
}

window.editarProveedor = (p) => {
    const f = document.getElementById('form-proveedor');
    f.idProveedor.value = p.idProveedor;
    f.nombre.value      = p.nombre || '';
    f.contacto.value    = p.contacto || '';
    f.telefono.value    = p.telefono || '';
    f.email.value       = p.email || '';
    document.getElementById('titulo-form-proveedor').textContent = 'Editar proveedor #' + p.idProveedor;
    document.getElementById('cancelar-proveedor').style.display = 'inline-block';
    f.closest('.card').classList.add('editing');
    f.scrollIntoView({ behavior: 'smooth', block: 'start' });
};

function resetFormProveedor() {
    const f = document.getElementById('form-proveedor');
    f.reset();
    f.idProveedor.value = '';
    document.getElementById('titulo-form-proveedor').textContent = 'Crear proveedor';
    document.getElementById('cancelar-proveedor').style.display = 'none';
    f.closest('.card').classList.remove('editing');
}

document.getElementById('form-proveedor').addEventListener('submit', async (e) => {
    e.preventDefault();
    const fd = new FormData(e.target);
    const obj = Object.fromEntries(fd);
    const id = obj.idProveedor;
    delete obj.idProveedor;
    try {
        if (id) {
            await api('/proveedores/' + id, { method: 'PUT', body: JSON.stringify(obj) });
            toast('Proveedor actualizado', 'success');
        } else {
            await api('/proveedores', { method: 'POST', body: JSON.stringify(obj) });
            toast('Proveedor creado', 'success');
        }
        resetFormProveedor();
        listarProveedores();
    } catch (err) { toast('Error: ' + err.message, 'error'); }
});

document.getElementById('cancelar-proveedor').addEventListener('click', resetFormProveedor);

window.eliminarProveedor = async (id) => {
    if (!confirm('Eliminar proveedor ' + id + '?')) return;
    try {
        await api('/proveedores/' + id, { method: 'DELETE' });
        toast('Eliminado', 'success');
        listarProveedores();
    } catch (err) { toast('Error: ' + err.message, 'error'); }
};

document.getElementById('btn-listar-proveedores').addEventListener('click', listarProveedores);

// =====================================================================
// PRODUCTOS (CRUD completo)
// =====================================================================
async function listarProductos() {
    try {
        const data = await api('/productos');
        const tbody = document.querySelector('#tabla-productos tbody');
        tbody.innerHTML = data.map(p => `
            <tr>
                <td>${p.idProducto}</td>
                <td>${p.nombre}</td>
                <td>${p.descripcion || ''}</td>
                <td>$${parseFloat(p.precio).toFixed(2)}</td>
                <td>${p.stock}</td>
                <td>${p.proveedor ? p.proveedor.nombre : ''}</td>
                <td class="acciones-cell">
                    <button class="warning small" onclick='editarProducto(${JSON.stringify(p)})'>Editar</button>
                    <button class="danger small" onclick="eliminarProducto(${p.idProducto})">Eliminar</button>
                </td>
            </tr>
        `).join('');
        actualizarSelectsProductos(data);
    } catch (e) { toast('Error: ' + e.message, 'error'); }
}

function actualizarSelectsProductos(productos) {
    document.querySelectorAll('select.select-producto').forEach(s => {
        const valActual = s.value;
        s.innerHTML = '<option value="">-- Producto --</option>' +
            productos.map(p => `<option value="${p.idProducto}">${p.nombre} (stock: ${p.stock})</option>`).join('');
        s.value = valActual;
    });
}

window.editarProducto = (p) => {
    const f = document.getElementById('form-producto');
    f.idProducto.value  = p.idProducto;
    f.nombre.value      = p.nombre || '';
    f.descripcion.value = p.descripcion || '';
    f.precio.value      = p.precio;
    f.stock.value       = p.stock;
    f.idProveedor.value = p.proveedor ? p.proveedor.idProveedor : '';
    document.getElementById('titulo-form-producto').textContent = 'Editar producto #' + p.idProducto;
    document.getElementById('cancelar-producto').style.display = 'inline-block';
    f.closest('.card').classList.add('editing');
    f.scrollIntoView({ behavior: 'smooth', block: 'start' });
};

function resetFormProducto() {
    const f = document.getElementById('form-producto');
    f.reset();
    f.idProducto.value = '';
    document.getElementById('titulo-form-producto').textContent = 'Crear producto';
    document.getElementById('cancelar-producto').style.display = 'none';
    f.closest('.card').classList.remove('editing');
}

document.getElementById('form-producto').addEventListener('submit', async (e) => {
    e.preventDefault();
    const fd = new FormData(e.target);
    const obj = Object.fromEntries(fd);
    const id = obj.idProducto;
    const body = {
        nombre: obj.nombre,
        descripcion: obj.descripcion,
        precio: parseFloat(obj.precio),
        stock: parseInt(obj.stock),
        proveedor: { idProveedor: parseInt(obj.idProveedor) }
    };
    try {
        if (id) {
            await api('/productos/' + id, { method: 'PUT', body: JSON.stringify(body) });
            toast('Producto actualizado', 'success');
        } else {
            await api('/productos', { method: 'POST', body: JSON.stringify(body) });
            toast('Producto creado', 'success');
        }
        resetFormProducto();
        listarProductos();
    } catch (err) { toast('Error: ' + err.message, 'error'); }
});

document.getElementById('cancelar-producto').addEventListener('click', resetFormProducto);

window.eliminarProducto = async (id) => {
    if (!confirm('Eliminar producto ' + id + '?')) return;
    try {
        await api('/productos/' + id, { method: 'DELETE' });
        toast('Eliminado', 'success');
        listarProductos();
    } catch (err) { toast('Error: ' + err.message, 'error'); }
};

document.getElementById('btn-listar-productos').addEventListener('click', listarProductos);

// =====================================================================
// CLIENTES (CRUD completo)
// =====================================================================
async function listarClientes() {
    try {
        const data = await api('/clientes');
        const tbody = document.querySelector('#tabla-clientes tbody');
        tbody.innerHTML = data.map(c => `
            <tr>
                <td>${c.idCliente}</td>
                <td>${c.nombre}</td>
                <td>${c.direccion || ''}</td>
                <td>${c.telefono || ''}</td>
                <td>${c.email || ''}</td>
                <td class="acciones-cell">
                    <button class="warning small" onclick='editarCliente(${JSON.stringify(c)})'>Editar</button>
                    <button class="danger small" onclick="eliminarCliente(${c.idCliente})">Eliminar</button>
                </td>
            </tr>
        `).join('');
        // Llenar selects de cliente en pedidos y filtros de entregas
        const selects = [
            document.querySelector('#form-pedido select[name=idCliente]'),
            document.getElementById('filtro-cliente')
        ];
        selects.forEach(s => {
            if (!s) return;
            const valActual = s.value;
            const placeholder = s.id === 'filtro-cliente'
                ? '<option value="">-- Todos --</option>'
                : '<option value="">-- Seleccione cliente --</option>';
            s.innerHTML = placeholder +
                data.map(c => `<option value="${c.idCliente}">${c.nombre}</option>`).join('');
            s.value = valActual;
        });
    } catch (e) { toast('Error: ' + e.message, 'error'); }
}

window.editarCliente = (c) => {
    const f = document.getElementById('form-cliente');
    f.idCliente.value = c.idCliente;
    f.nombre.value    = c.nombre || '';
    f.direccion.value = c.direccion || '';
    f.telefono.value  = c.telefono || '';
    f.email.value     = c.email || '';
    document.getElementById('titulo-form-cliente').textContent = 'Editar cliente #' + c.idCliente;
    document.getElementById('cancelar-cliente').style.display = 'inline-block';
    f.closest('.card').classList.add('editing');
    f.scrollIntoView({ behavior: 'smooth', block: 'start' });
};

function resetFormCliente() {
    const f = document.getElementById('form-cliente');
    f.reset();
    f.idCliente.value = '';
    document.getElementById('titulo-form-cliente').textContent = 'Crear cliente';
    document.getElementById('cancelar-cliente').style.display = 'none';
    f.closest('.card').classList.remove('editing');
}

document.getElementById('form-cliente').addEventListener('submit', async (e) => {
    e.preventDefault();
    const fd = new FormData(e.target);
    const obj = Object.fromEntries(fd);
    const id = obj.idCliente;
    delete obj.idCliente;
    try {
        if (id) {
            await api('/clientes/' + id, { method: 'PUT', body: JSON.stringify(obj) });
            toast('Cliente actualizado', 'success');
        } else {
            await api('/clientes', { method: 'POST', body: JSON.stringify(obj) });
            toast('Cliente creado', 'success');
        }
        resetFormCliente();
        listarClientes();
    } catch (err) { toast('Error: ' + err.message, 'error'); }
});

document.getElementById('cancelar-cliente').addEventListener('click', resetFormCliente);

window.eliminarCliente = async (id) => {
    if (!confirm('Eliminar cliente ' + id + '?')) return;
    try {
        await api('/clientes/' + id, { method: 'DELETE' });
        toast('Eliminado', 'success');
        listarClientes();
    } catch (err) { toast('Error: ' + err.message, 'error'); }
};

document.getElementById('btn-listar-clientes').addEventListener('click', listarClientes);

// =====================================================================
// PEDIDOS (crear, cambiar estado, ver entregas)
// =====================================================================
let _productosCache = [];
let _pedidosCache = [];

async function cargarProductosParaPedido() {
    try {
        _productosCache = await api('/productos');
        actualizarSelectsProductos(_productosCache);
    } catch (e) { console.warn(e); }
}

function agregarLineaPedido() {
    const cont = document.getElementById('lineas-pedido');
    const div = document.createElement('div');
    div.className = 'linea-pedido';
    div.innerHTML = `
        <select class="select-producto" required>
            <option value="">-- Producto --</option>
            ${_productosCache.map(p => `<option value="${p.idProducto}">${p.nombre} (stock: ${p.stock})</option>`).join('')}
        </select>
        <input type="number" class="input-cantidad" min="1" placeholder="Cantidad" required>
        <button type="button" class="danger" onclick="this.parentElement.remove()">X</button>
    `;
    cont.appendChild(div);
}

document.getElementById('btn-agregar-linea').addEventListener('click', agregarLineaPedido);

document.getElementById('form-pedido').addEventListener('submit', async (e) => {
    e.preventDefault();
    const idCliente = parseInt(e.target.idCliente.value);
    const lineas = document.querySelectorAll('#lineas-pedido .linea-pedido');
    if (lineas.length === 0) {
        toast('Agregue al menos un producto', 'error');
        return;
    }
    const detalles = [];
    for (const l of lineas) {
        const idProducto = parseInt(l.querySelector('.select-producto').value);
        const cantidad   = parseInt(l.querySelector('.input-cantidad').value);
        if (!idProducto || !cantidad) { toast('Linea invalida', 'error'); return; }
        detalles.push({ idProducto, cantidad });
    }
    try {
        const pedido = await api('/pedidos', {
            method: 'POST',
            body: JSON.stringify({ idCliente, detalles })
        });
        toast('Pedido #' + pedido.idPedido + ' creado. Stock actualizado y entrega registrada.', 'success');
        e.target.reset();
        document.getElementById('lineas-pedido').innerHTML = '';
        listarPedidos();
        listarProductos();
    } catch (err) { toast('Error: ' + err.message, 'error'); }
});

async function listarPedidos() {
    try {
        const data = await api('/pedidos');
        _pedidosCache = data;
        actualizarSelectsPedidos(data);
        const cont = document.getElementById('contenedor-pedidos');
        if (data.length === 0) { cont.innerHTML = '<p>No hay pedidos.</p>'; return; }
        cont.innerHTML = data.map(p => {
            const estadoClass = 'estado-' + (p.estado || '').replace(' ', '-');
            const detalles = (p.detalles || []).map(d => `
                <tr>
                    <td>${d.producto ? d.producto.nombre : '-'}</td>
                    <td>${d.cantidad}</td>
                    <td>$${parseFloat(d.precioUnitario).toFixed(2)}</td>
                    <td>$${(d.cantidad * parseFloat(d.precioUnitario)).toFixed(2)}</td>
                </tr>
            `).join('');
            const total = (p.detalles || []).reduce(
                (s, d) => s + d.cantidad * parseFloat(d.precioUnitario), 0);
            const fecha = p.fechaPedido ? p.fechaPedido.replace('T', ' ').substring(0, 19) : '';
            return `
                <div class="pedido-card">
                    <h4>Pedido #${p.idPedido}
                        <span class="estado-badge ${estadoClass}">${p.estado}</span>
                    </h4>
                    <p><strong>Cliente:</strong> ${p.cliente ? p.cliente.nombre : '-'}</p>
                    <p><strong>Fecha:</strong> ${fecha}</p>
                    <table>
                        <thead><tr><th>Producto</th><th>Cant.</th><th>Precio Unit.</th><th>Subtotal</th></tr></thead>
                        <tbody>${detalles}</tbody>
                        <tfoot>
                            <tr><th colspan="3" style="text-align:right;">TOTAL</th><th>$${total.toFixed(2)}</th></tr>
                        </tfoot>
                    </table>
                    <div class="pedido-acciones">
                        <button onclick="cambiarEstadoPedido(${p.idPedido}, 'pendiente')" class="secondary small">Pendiente</button>
                        <button onclick="cambiarEstadoPedido(${p.idPedido}, 'en proceso')" class="warning small">En proceso</button>
                        <button onclick="cambiarEstadoPedido(${p.idPedido}, 'entregado')" class="small">Marcar entregado</button>
                        <button onclick="verEntregasDePedido(${p.idPedido})" class="small" style="background:#16a085;">Ver entregas</button>
                    </div>
                </div>
            `;
        }).join('');
    } catch (e) { toast('Error: ' + e.message, 'error'); }
}

function actualizarSelectsPedidos(pedidos) {
    const selects = [
        document.querySelector('#form-entrega select[name=idPedido]'),
        document.getElementById('filtro-pedido')
    ];
    selects.forEach(s => {
        if (!s) return;
        const valActual = s.value;
        const placeholder = s.id === 'filtro-pedido'
            ? '<option value="">-- Todos --</option>'
            : '<option value="">-- Seleccione pedido --</option>';
        s.innerHTML = placeholder +
            pedidos.map(p => {
                const cli = p.cliente ? p.cliente.nombre : '-';
                return `<option value="${p.idPedido}">Pedido #${p.idPedido} - ${cli} (${p.estado})</option>`;
            }).join('');
        s.value = valActual;
    });
}

window.cambiarEstadoPedido = async (id, estado) => {
    try {
        await api('/pedidos/' + id + '/estado?valor=' + encodeURIComponent(estado), {
            method: 'PUT'
        });
        toast('Estado actualizado y registrado en historial', 'success');
        listarPedidos();
    } catch (err) { toast('Error: ' + err.message, 'error'); }
};

// "Ver entregas" desde un pedido: cambia a la pestana de entregas y aplica filtro
window.verEntregasDePedido = async (idPedido) => {
    activarTab('entregas');
    document.getElementById('filtro-pedido').value = idPedido;
    document.getElementById('filtro-cliente').value = '';
    await aplicarFiltroHistorial();
};

document.getElementById('btn-listar-pedidos').addEventListener('click', listarPedidos);

// =====================================================================
// GESTION DE ENTREGAS (programar, listar, filtrar, eliminar)
// =====================================================================
function pintarHistorial(data) {
    const tbody = document.querySelector('#tabla-historial tbody');
    if (data.length === 0) {
        tbody.innerHTML = '<tr><td colspan="6">Sin entregas registradas.</td></tr>';
        return;
    }
    tbody.innerHTML = data.map(h => {
        const estadoClass = 'estado-' + (h.estadoEntrega || '').replace(' ', '-');
        return `
            <tr>
                <td>${h.idEntrega}</td>
                <td>${h.pedido ? '#' + h.pedido.idPedido : '-'}</td>
                <td>${h.pedido && h.pedido.cliente ? h.pedido.cliente.nombre : '-'}</td>
                <td>${h.fechaEntrega}</td>
                <td><span class="estado-badge ${estadoClass}">${h.estadoEntrega}</span></td>
                <td class="acciones-cell">
                    <button class="danger small" onclick="eliminarEntrega(${h.idEntrega})">Eliminar</button>
                </td>
            </tr>
        `;
    }).join('');
}

async function listarTodasEntregas() {
    try {
        const data = await api('/entregas');
        document.getElementById('titulo-historial').textContent = 'Historial completo';
        pintarHistorial(data);
    } catch (err) { toast('Error: ' + err.message, 'error'); }
}

async function aplicarFiltroHistorial() {
    const idPedido = document.getElementById('filtro-pedido').value;
    const idCliente = document.getElementById('filtro-cliente').value;
    const titulo = document.getElementById('titulo-historial');
    try {
        let data;
        if (idPedido) {
            data = await api('/entregas/pedido/' + idPedido);
            titulo.textContent = 'Historial del pedido #' + idPedido;
        } else if (idCliente) {
            data = await api('/entregas/cliente/' + idCliente);
            const cli = document.getElementById('filtro-cliente').selectedOptions[0].textContent;
            titulo.textContent = 'Historial del cliente: ' + cli;
        } else {
            data = await api('/entregas');
            titulo.textContent = 'Historial completo';
        }
        pintarHistorial(data);
    } catch (err) { toast('Error: ' + err.message, 'error'); }
}

document.getElementById('btn-aplicar-filtro').addEventListener('click', aplicarFiltroHistorial);

document.getElementById('btn-limpiar-filtro').addEventListener('click', () => {
    document.getElementById('filtro-pedido').value = '';
    document.getElementById('filtro-cliente').value = '';
    listarTodasEntregas();
});

// Si selecciona un pedido, limpia el filtro de cliente y aplica
document.getElementById('filtro-pedido').addEventListener('change', () => {
    if (document.getElementById('filtro-pedido').value) {
        document.getElementById('filtro-cliente').value = '';
    }
});
document.getElementById('filtro-cliente').addEventListener('change', () => {
    if (document.getElementById('filtro-cliente').value) {
        document.getElementById('filtro-pedido').value = '';
    }
});

document.getElementById('form-entrega').addEventListener('submit', async (e) => {
    e.preventDefault();
    const fd = new FormData(e.target);
    const body = {
        idPedido: parseInt(fd.get('idPedido')),
        fechaEntrega: fd.get('fechaEntrega'),
        estadoEntrega: fd.get('estadoEntrega')
    };
    try {
        await api('/entregas', { method: 'POST', body: JSON.stringify(body) });
        toast('Entrega registrada', 'success');
        e.target.reset();
        aplicarFiltroHistorial();
        listarPedidos();
    } catch (err) { toast('Error: ' + err.message, 'error'); }
});

window.eliminarEntrega = async (id) => {
    if (!confirm('Eliminar entrega ' + id + ' del historial?')) return;
    try {
        await api('/entregas/' + id, { method: 'DELETE' });
        toast('Entrega eliminada', 'success');
        aplicarFiltroHistorial();
    } catch (err) { toast('Error: ' + err.message, 'error'); }
};

// =====================================================================
// Cargar datos iniciales
// =====================================================================
(async function init() {
    await listarProveedores();
    await listarProductos();
    await listarClientes();
    await cargarProductosParaPedido();
    await listarPedidos();
    await listarTodasEntregas();
})();
