document.addEventListener("DOMContentLoaded", () => {
    const tablaFactura = document.querySelector("#tablaFactura tbody");
    const totalFactura = document.getElementById("totalFactura");
    const btnGuardar = document.getElementById("btnGuardarFactura");
    const tablaProductosFactura = document.querySelector("#tablaProductosFactura tbody");

    const inputBuscarCliente = document.getElementById("inputBuscarClienteFactura");
    const btnBuscarCliente = document.getElementById("btnBuscarClienteFactura");
    const btnCF = document.getElementById("btnCF");

    const nombreCliente = document.getElementById("nombreClienteFactura");
    const nitCliente = document.getElementById("nitClienteFactura");
    const direccionCliente = document.getElementById("direccionClienteFactura");

    const inputBuscarProductoNombre = document.createElement("input");
    const inputBuscarProductoID = document.createElement("input");

    let clienteSeleccionado = null;
    let total = 0;
    let productosDisponibles = [];
    let modoCF = false;

    // ------------------ BOTÓN CF ------------------
    btnCF.addEventListener("click", () => {
        modoCF = !modoCF;
        if (modoCF) {
            clienteSeleccionado = {
                idCliente: 1020,
                nombre: "Consumidor",
                apellido: "Final",
                nit: "CF",
                direccion: "Ciudad"
            };
            nombreCliente.value = `${clienteSeleccionado.nombre} ${clienteSeleccionado.apellido}`;
            nitCliente.value = clienteSeleccionado.nit;
            direccionCliente.value = clienteSeleccionado.direccion;

            nombreCliente.disabled = true;
            nitCliente.disabled = true;
            direccionCliente.disabled = true;
            inputBuscarCliente.disabled = true;
            btnBuscarCliente.disabled = true;
            btnCF.textContent = "Editar Cliente";
        } else {
            nombreCliente.disabled = false;
            nitCliente.disabled = false;
            direccionCliente.disabled = false;
            inputBuscarCliente.disabled = false;
            btnBuscarCliente.disabled = false;

            nombreCliente.value = "";
            nitCliente.value = "";
            direccionCliente.value = "";
            clienteSeleccionado = null;

            btnCF.textContent = "CF";
        }
    });

    // ------------------ BUSCAR CLIENTE POR NIT ------------------
    btnBuscarCliente.addEventListener("click", async () => {
        const nit = inputBuscarCliente.value.trim();
        if (!nit) return alert("Ingrese el NIT del cliente");

        try {
            const res = await fetch(`http://localhost:8080/cliente/nit/${nit}`);
            if (!res.ok) return alert("Cliente no encontrado o error en la conexión");

            const data = await res.json();
            const cliente = data.Cliente || data.cliente;
            if (!cliente) return alert("Cliente no encontrado");

            nombreCliente.value = `${cliente.nombre || ""} ${cliente.apellido || ""}`;
            nitCliente.value = cliente.nit || "";
            direccionCliente.value = cliente.direccion || "";

            clienteSeleccionado = {
                idCliente: cliente.idCliente,
                nombre: cliente.nombre || "",
                apellido: cliente.apellido || "",
                nit: cliente.nit || "",
                direccion: cliente.direccion || ""
            };

            if (modoCF) {
                modoCF = false;
                nombreCliente.disabled = false;
                nitCliente.disabled = false;
                direccionCliente.disabled = false;
                inputBuscarCliente.disabled = false;
                btnBuscarCliente.disabled = false;
                btnCF.textContent = "CF";
            }

        } catch (e) {
            console.error(e);
            alert("Error al buscar cliente por NIT");
        }
    });

    // ------------------ INPUT BUSQUEDA PRODUCTOS ------------------
    const contenedorBusqueda = document.querySelector("#tablaProductosFactura").parentElement;

    inputBuscarProductoNombre.type = "text";
    inputBuscarProductoNombre.placeholder = "Buscar producto por nombre";
    inputBuscarProductoNombre.style.marginBottom = "10px";

    inputBuscarProductoID.type = "number";
    inputBuscarProductoID.placeholder = "Buscar producto por ID";
    inputBuscarProductoID.style.marginBottom = "10px";

    contenedorBusqueda.prepend(inputBuscarProductoID);
    contenedorBusqueda.prepend(inputBuscarProductoNombre);

    inputBuscarProductoNombre.addEventListener("input", () => {
        const filtro = inputBuscarProductoNombre.value.toLowerCase();
        renderizarProductos(productosDisponibles.filter(p => (p.nombre || "").toLowerCase().includes(filtro)));
    });

    inputBuscarProductoID.addEventListener("input", () => {
        const id = parseInt(inputBuscarProductoID.value);
        if (isNaN(id)) {
            renderizarProductos(productosDisponibles);
        } else {
            renderizarProductos(productosDisponibles.filter(p => p.idProducto === id));
        }
    });

    // ------------------ CARGAR PRODUCTOS ------------------
    async function cargarProductosDisponibles() {
        try {
            const res = await fetch("http://localhost:8080/producto");
            const data = await res.json();
            productosDisponibles = data.producto || data.Productos || [];
            renderizarProductos(productosDisponibles);
        } catch (e) {
            console.error(e);
            alert("Error al cargar productos disponibles");
        }
    }

    // ------------------ RENDERIZAR PRODUCTOS ------------------
    function renderizarProductos(productos) {
        tablaProductosFactura.innerHTML = "";
        productos.forEach(prod => {
            const precio = parseFloat(prod.precioVenta || 0).toFixed(2);
            const stock = prod.stock ?? 0;
            const tr = document.createElement("tr");
            tr.innerHTML = `
                <td>${prod.idProducto}</td>
                <td>${prod.nombre || ""}</td>
                <td>${precio}</td>
                <td>${stock}</td>
                <td><button class="btnAgregar" data-id="${prod.idProducto}">Agregar</button></td>
            `;
            tablaProductosFactura.appendChild(tr);
        });
    }

    // ------------------ AGREGAR PRODUCTO AL CARRITO ------------------
    tablaProductosFactura.addEventListener("click", (e) => {
        if (!e.target.classList.contains("btnAgregar")) return;

        const idProducto = e.target.dataset.id;
        const producto = productosDisponibles.find(p => p.idProducto == idProducto);
        if (!producto) return alert("Producto no encontrado");

        const existente = [...tablaFactura.querySelectorAll("tr")]
            .find(tr => tr.children[0].textContent == producto.idProducto);
        if (existente) return alert("El producto ya está en el carrito");

        const precio = parseFloat(producto.precioVenta || 0).toFixed(2);
        const stock = producto.stock ?? 0;

        const tr = document.createElement("tr");
        tr.innerHTML = `
            <td>${producto.idProducto}</td>
            <td>${producto.nombre || ""}</td>
            <td>${precio}</td>
            <td><input type="number" value="1" min="1" max="${stock}" class="cantidad"></td>
            <td class="subtotal">${precio}</td>
            <td><button class="btnEliminar">X</button></td>
        `;
        tablaFactura.appendChild(tr);
        actualizarTotal();

        tr.querySelector(".cantidad").addEventListener("input", () => {
            let cantidad = parseInt(tr.querySelector(".cantidad").value) || 1;
            if (cantidad > stock) cantidad = stock;
            tr.querySelector(".cantidad").value = cantidad;
            tr.querySelector(".subtotal").textContent = (cantidad * (producto.precioVenta || 0)).toFixed(2);
            actualizarTotal();
        });

        tr.querySelector(".btnEliminar").addEventListener("click", () => {
            tr.remove();
            actualizarTotal();
        });
    });

    // ------------------ GUARDAR FACTURA ------------------
    btnGuardar.addEventListener("click", async () => {
        if (!clienteSeleccionado) return alert("Debe seleccionar o usar CF antes de guardar la factura");

        actualizarTotal();

        const productos = [];
        tablaFactura.querySelectorAll("tr").forEach(tr => {
            const tds = tr.querySelectorAll("td");
            productos.push({
                idProducto: parseInt(tds[0].textContent),
                cantidad: parseInt(tr.querySelector(".cantidad").value),
                precioUnitario: parseFloat(tds[2].textContent)
            });
        });

        if (productos.length === 0) return alert("Debe agregar al menos un producto");

        const factura = { idCliente: clienteSeleccionado.idCliente, productos, total };

        try {
            // Guardar factura
            const res = await fetch("http://localhost:8080/factura", {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify(factura)
            });

            const data = await res.json();
            alert(data.Mensaje || data.mensaje || "Factura registrada correctamente");

            // GENERAR PDF
            generarPDF(tablaFactura, totalFactura, nombreCliente, nitCliente, direccionCliente);

            // Actualizar stock de productos
            for (const prod of productos) {
                const productoOriginal = productosDisponibles.find(p => p.idProducto === prod.idProducto);
                if (!productoOriginal) continue;

                const productoActualizar = {
                    idProducto: productoOriginal.idProducto,
                    nombre: productoOriginal.nombre,
                    descripcion: productoOriginal.descripcion,
                    stock: (productoOriginal.stock ?? 0) - prod.cantidad,
                    idCategoria: productoOriginal.idCategoria,
                    precioVenta: productoOriginal.precioVenta
                };

                await fetch(`http://localhost:8080/producto/${prod.idProducto}`, {
                    method: "PUT",
                    headers: { "Content-Type": "application/json" },
                    body: JSON.stringify(productoActualizar)
                });
            }

            // Limpiar carrito
            tablaFactura.innerHTML = "";
            total = 0;
            totalFactura.textContent = "0.00";

            if (!modoCF) {
                nombreCliente.value = "";
                nitCliente.value = "";
                direccionCliente.value = "";
            }

            clienteSeleccionado = null;
            cargarProductosDisponibles();

        } catch (e) {
            console.error(e);
            alert("Error al guardar la factura");
        }
    });

    // ------------------ ACTUALIZAR TOTAL ------------------
    function actualizarTotal() {
        total = 0;
        tablaFactura.querySelectorAll(".subtotal").forEach(sub => {
            total += parseFloat(sub.textContent);
        });
        totalFactura.textContent = total.toFixed(2);
    }

    // ------------------ CARGA INICIAL ------------------
    cargarProductosDisponibles();

    // ------------------ ESTILO SCROLL TABLA ------------------
    const contenedorTabla = document.querySelector("#tablaProductosFactura").parentElement;
    contenedorTabla.style.maxHeight = "300px";
    contenedorTabla.style.overflowY = "auto";
});

// ------------------ GENERAR PDF ------------------
function generarPDF(tablaFactura, totalFactura, nombreCliente, nitCliente, direccionCliente) {
    const { jsPDF } = window.jspdf;
    const doc = new jsPDF();

    const fecha = new Date();
    const fechaStr = fecha.toLocaleString();

    doc.setFontSize(18);
    doc.text("Tienda La Felicidad", 105, 20, null, null, "center");

    doc.setFontSize(12);
    doc.text(`Fecha: ${fechaStr}`, 14, 30);
    doc.text(`Cliente: ${nombreCliente.value}`, 14, 36);
    doc.text(`NIT: ${nitCliente.value}`, 14, 42);
    doc.text(`Dirección: ${direccionCliente.value}`, 14, 48);
    doc.text(`Vendedor: ${sessionStorage.getItem("nombreVendedor") || "Admin"}`, 14, 54);

    const startY = 64;
    doc.text("Productos:", 14, startY - 6);

    let currentY = startY;
    tablaFactura.querySelectorAll("tr").forEach(tr => {
        const tds = tr.querySelectorAll("td");
        const linea = `ID: ${tds[0].textContent} | ${tds[1].textContent} | Cant: ${tr.querySelector(".cantidad").value} | Precio: Q${tds[2].textContent} | Subtotal: Q${tds[4].textContent}`;
        doc.text(linea, 14, currentY);
        currentY += 6;
    });

    doc.text(`Total: Q${totalFactura.textContent}`, 14, currentY + 6);
    doc.save(`Factura_${fecha.getTime()}.pdf`);
}
