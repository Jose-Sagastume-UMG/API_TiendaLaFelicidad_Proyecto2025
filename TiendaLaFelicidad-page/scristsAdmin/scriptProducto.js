document.addEventListener("DOMContentLoaded", () => {

    const tablaProductosBody = document.querySelector("#tablaProductos tbody");
    const btnResetProducto = document.getElementById("btnResetProducto");
    btnResetProducto.disabled = true;

    // Rol Vlides
    const role = document.body.dataset.role || "vendedor"; 

    // ------------------ CARGAR PRODUCTOS ------------------
    async function cargarProductos() {
        try {
            const res = await fetch("http://localhost:8080/producto");
            const data = await res.json();

            if (!data || data.Estado !== 1) throw new Error("Error al cargar productos");

            tablaProductosBody.innerHTML = "";

            const productos = data.producto || [];
            productos.forEach(producto => {
                if(role === "admin") agregarFilaProductoEditable(producto);
                else agregarFilaProductoSoloLectura(producto);
            });

            if(role === "admin") agregarFilaNuevoProducto(); // Si es el admin :3

            btnResetProducto.disabled = true;

        } catch (error) {
            console.error(error);
            alert("Error al cargar productos");
        }
    }

    // ------------------ FILAS ------------------
    function agregarFilaProductoEditable(producto) {
        const tr = document.createElement("tr");
        tr.innerHTML = `
            <td>${producto.idProducto}</td>
            <td><input type="text" value="${producto.nombre || ''}" data-field="nombre"></td>
            <td><input type="text" value="${producto.descripcion || ''}" data-field="descripcion"></td>
            <td><input type="text" value="${producto.stock ?? 0}" data-field="stock"></td>
            <td><input type="text" value="${parseFloat(producto.precioVenta || 0).toFixed(2)}" data-field="precioVenta"></td>
            <td><button class="button-save" onclick="guardarProducto(this, ${producto.idProducto})">Guardar</button></td>
        `;
        tablaProductosBody.appendChild(tr);
    }

    function agregarFilaProductoSoloLectura(producto) {
        const tr = document.createElement("tr");
        tr.innerHTML = `
            <td>${producto.idProducto}</td>
            <td>${producto.nombre || ''}</td>
            <td>${producto.descripcion || ''}</td>
            <td>${producto.stock ?? 0}</td>
            <td>${parseFloat(producto.precioVenta || 0).toFixed(2)}</td>
        `;
        tablaProductosBody.appendChild(tr);
    }

    function agregarFilaNuevoProducto() {
        const tr = document.createElement("tr");
        tr.innerHTML = `
            <td>Nuevo</td>
            <td><input type="text" placeholder="Nombre" data-field="nombre"></td>
            <td><input type="text" placeholder="Descripción" data-field="descripcion"></td>
            <td><input type="text" placeholder="Stock" data-field="stock"></td>
            <td><input type="text" placeholder="Precio" data-field="precioVenta"></td>
            <td><button class="button-save" onclick="guardarProducto(this)">Crear</button></td>
        `;
        tablaProductosBody.appendChild(tr);
    }

    // ------------------ GUARDAR PRODUCTO ------------------
    window.guardarProducto = async function(btn, idProducto) {
        if(role !== "admin") return; //aqui estan el regla del html para la validez
        const tr = btn.closest("tr");
        const inputs = tr.querySelectorAll("input");

        const producto = {};
        inputs.forEach(inp => producto[inp.dataset.field] = inp.value || "");

        try {
            const metodo = idProducto ? "PUT" : "POST";
            const url = idProducto ? `http://localhost:8080/producto/${idProducto}` : "http://localhost:8080/producto";

            const res = await fetch(url, {
                method: metodo,
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify(producto)
            });

            const data = await res.json();
            alert(data.Mensaje || data.mensaje);

            cargarProductos();
        } catch (error) {
            console.error(error);
            alert("Error al guardar producto");
        }
    };

    // ------------------ BUSCAR POR ID ------------------
    document.getElementById("btnBuscarProductoId").addEventListener("click", async () => {
        const id = document.getElementById("inputBuscarProductoId").value;
        if (!id) return alert("Ingrese un ID");

        try {
            const res = await fetch(`http://localhost:8080/producto/${id}`);
            const data = await res.json();

            const producto = data.Producto || data.producto;
            if (!data || data.Estado !== 1 || !producto) {
                alert("Producto no encontrado");
                return;
            }

            tablaProductosBody.innerHTML = "";

            if(role === "admin") agregarFilaProductoEditable(producto);
            else agregarFilaProductoSoloLectura(producto);

            btnResetProducto.disabled = role === "admin" ? false : true;

        } catch (error) {
            console.error(error);
            alert("Error al buscar producto");
        }
    });

    // ------------------ MOSTRAR TODOS ------------------
    btnResetProducto.addEventListener("click", () => {
        cargarProductos();
        btnResetProducto.disabled = true;
    });

    // ------------------ CARGA INICIAL ------------------
    cargarProductos();

});
