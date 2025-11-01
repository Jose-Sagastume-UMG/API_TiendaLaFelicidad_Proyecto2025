document.addEventListener("DOMContentLoaded", () => {

    const tablaClientesBody = document.querySelector("#tablaClientes tbody");
    const btnResetCliente = document.getElementById("btnResetCliente");
    btnResetCliente.disabled = true;

    // ------------------ CARGAR CLIENTES ------------------
    async function cargarClientes() {
        try {
            const res = await fetch("http://localhost:8080/cliente");
            const data = await res.json();

            console.log("Datos recibidos:", data); // Para depuración

            if (!data || data.Estado !== 1) throw new Error("Error al cargar clientes");

            tablaClientesBody.innerHTML = "";

            const clientes = data.Clientes || [];
            clientes.forEach(cliente => agregarFilaCliente(cliente));

            agregarFilaNuevoCliente();
            btnResetCliente.disabled = true;

        } catch (error) {
            console.error(error);
            alert("Error al cargar clientes");
        }
    }

    // ------------------ FILAS ------------------
    function agregarFilaCliente(cliente) {
        const tr = document.createElement("tr");
        tr.innerHTML = `
            <td>${cliente.idCliente}</td>
            <td><input type="text" value="${cliente.nombre}" data-field="nombre"></td>
            <td><input type="text" value="${cliente.apellido}" data-field="apellido"></td>
            <td><input type="text" value="${cliente.nit}" data-field="nit"></td>
            <td><input type="text" value="${cliente.direccion}" data-field="direccion"></td>
            <td><input type="text" value="${cliente.telefono}" data-field="telefono"></td>
            <td><input type="email" value="${cliente.correo}" data-field="correo"></td>
            <td><button class="button-save" onclick="guardarCliente(this, ${cliente.idCliente})">Guardar</button></td>
        `;
        tablaClientesBody.appendChild(tr);
    }

    function agregarFilaNuevoCliente() {
        const tr = document.createElement("tr");
        tr.innerHTML = `
            <td>Nuevo</td>
            <td><input type="text" placeholder="Nombre" data-field="nombre"></td>
            <td><input type="text" placeholder="Apellido" data-field="apellido"></td>
            <td><input type="text" placeholder="NIT" data-field="nit"></td>
            <td><input type="text" placeholder="Dirección" data-field="direccion"></td>
            <td><input type="text" placeholder="Teléfono" data-field="telefono"></td>
            <td><input type="email" placeholder="Correo" data-field="correo"></td>
            <td><button class="button-save" onclick="guardarCliente(this)">Crear</button></td>
        `;
        tablaClientesBody.appendChild(tr);
    }

    // ------------------ GUARDAR CLIENTE ------------------
    window.guardarCliente = async function(btn, idCliente) {
        const tr = btn.closest("tr");
        const inputs = tr.querySelectorAll("input");

        const cliente = {};
        inputs.forEach(inp => cliente[inp.dataset.field] = inp.value);

        try {
            const metodo = idCliente ? "PUT" : "POST";
            const url = idCliente ? `http://localhost:8080/cliente/${idCliente}` : "http://localhost:8080/cliente";

            const res = await fetch(url, {
                method: metodo,
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify(cliente)
            });

            const data = await res.json();
            alert(data.Mensaje || data.mensaje);

            cargarClientes();
        } catch (error) {
            console.error(error);
            alert("Error al guardar cliente");
        }
    };

    // ------------------ BUSCAR POR ID ------------------
    document.getElementById("btnBuscarClienteId").addEventListener("click", async () => {
        const id = document.getElementById("inputBuscarClienteId").value;
        if (!id) return alert("Ingrese un ID");

        try {
            const res = await fetch(`http://localhost:8080/cliente/${id}`);
            const data = await res.json();

            const cliente = data.Cliente || data.cliente;
            if (!data || data.Estado !== 1 || !cliente) {
                alert("Cliente no encontrado");
                return;
            }

            tablaClientesBody.innerHTML = "";
            agregarFilaCliente(cliente);
            btnResetCliente.disabled = false;

        } catch (error) {
            console.error(error);
            alert("Error al buscar cliente");
        }
    });

    // ------------------ MOSTRAR TODOS ------------------
    btnResetCliente.addEventListener("click", () => {
        cargarClientes();
        btnResetCliente.disabled = true;
    });

    // ------------------ CARGA INICIAL ------------------
    cargarClientes();

});
