const tabs = document.querySelectorAll('.tab_btn');
const all_content = document.querySelectorAll('.content');

tabs.forEach((tab, index) => {
    tab.addEventListener('click', (e) => {
        tabs.forEach(t => t.classList.remove('active'));
        tab.classList.add('active');

        const line = document.querySelector('.line');
        line.style.width = e.target.offsetWidth + "px";
        line.style.left = e.target.offsetLeft + "px";

        all_content.forEach(content => content.classList.remove('active'));
        all_content[index].classList.add('active');

        // Si es la pestaña de usuarios, cargar tabla
        if (index === 1) cargarUsuarios();
    });
});

const tablaUsuariosBody = document.querySelector("#tablaUsuarios tbody");
const btnReset = document.getElementById("btnReset");
btnReset.disabled = true; // desactivado al inicio

// ------------------ FUNCIONES PRINCIPALES ------------------

// Cargar todos los usuarios
async function cargarUsuarios() {
    try {
        const res = await fetch("http://localhost:8080/usuario");
        const data = await res.json();

        if (!data || data.Estado !== 1) throw new Error("Error al cargar usuarios");

        tablaUsuariosBody.innerHTML = "";

        // Usamos la propiedad que devuelve el backend (Usuerios)
        const usuarios = data.Usuerios || [];
        usuarios.forEach(usuario => agregarFilaUsuario(usuario));

        // Fila vacía para crear nuevo usuario
        agregarFilaNuevoUsuario();

        btnReset.disabled = true; // desactiva la busqueda

    } catch (error) {
        console.error(error);
        alert("Error al cargar usuarios");
    }
}

// Agregar fila de usuario existente
function agregarFilaUsuario(usuario) {
    const tr = document.createElement("tr");

    tr.innerHTML = `
        <td>${usuario.idUsuario}</td>
        <td><input type="text" value="${usuario.nombre}" data-field="nombre"></td>
        <td><input type="text" value="${usuario.apellido}" data-field="apellido"></td>
        <td><input type="text" value="${usuario.userName}" data-field="userName"></td>
        <td><input type="password" value="${usuario.password}" data-field="password" placeholder="********"></td>
        <td>
            <select data-field="estado">
                <option value="1" ${usuario.estado == 1 ? "selected" : ""}>Activo</option>
                <option value="0" ${usuario.estado == 0 ? "selected" : ""}>Inactivo</option>
            </select>
        </td>
        <td>
            <select data-field="idRol">
                <option value="1" ${usuario.idRol == 1 ? "selected" : ""}>Admin</option>
                <option value="2" ${usuario.idRol == 2 ? "selected" : ""}>Vendedor</option>
            </select>
        </td>
        <td><button class="button-save" onclick="guardarUsuario(this, ${usuario.idUsuario})">Guardar</button></td>
    `;
    tablaUsuariosBody.appendChild(tr);
}

// Fila vacía para crear nuevo usuario
function agregarFilaNuevoUsuario() {
    const trNuevo = document.createElement("tr");
    trNuevo.innerHTML = `
        <td>Nuevo</td>
        <td><input type="text" placeholder="Nombre" data-field="nombre"></td>
        <td><input type="text" placeholder="Apellido" data-field="apellido"></td>
        <td><input type="text" placeholder="Username" data-field="userName"></td>
        <td><input type="password" placeholder="Contraseña" data-field="password"></td>
        <td>
            <select data-field="estado">
                <option value="1">Activo</option>
                <option value="0">Inactivo</option>
            </select>
        </td>
        <td>
            <select data-field="idRol">
                <option value="1">Admin</option>
                <option value="2">Vendedor</option>
            </select>
        </td>
        <td><button class="button-save" onclick="guardarUsuario(this)">Crear</button></td>
    `;
    tablaUsuariosBody.appendChild(trNuevo);
}

// Guardar o crear usuario
async function guardarUsuario(btn, idUsuario) {
    const tr = btn.closest("tr");
    const inputs = tr.querySelectorAll("input, select");

    const usuario = {};
    inputs.forEach(inp => {
        if(inp.dataset.field === "idRol" || inp.dataset.field === "estado") 
            usuario[inp.dataset.field] = parseInt(inp.value);
        else 
            usuario[inp.dataset.field] = inp.value;
    });

    try {
        const metodo = idUsuario ? "PUT" : "POST";
        const url = idUsuario ? `http://localhost:8080/usuario/${idUsuario}` : "http://localhost:8080/usuario";

        const res = await fetch(url, {
            method: metodo,
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(usuario)
        });

        const data = await res.json();
        alert(data.Mensaje || data.mensaje);

        cargarUsuarios(); // refrescar tabla
    } catch (error) {
        console.error(error);
        alert("Error al guardar usuario");
    }
}

// ------------------ BUSCAR POR ID ------------------
document.getElementById("btnBuscarId").addEventListener("click", async () => {
    const id = document.getElementById("inputBuscarId").value;
    if (!id) return alert("Ingrese un ID");

    try {
        const res = await fetch(`http://localhost:8080/usuario/${id}`);
        const data = await res.json();

        console.log("Respuesta API:", data);

        const usuario = data.Usuario || data.usuario;
        if (!data || data.Estado !== 1 || !usuario) {
            alert("Usuario no encontrado");
            return;
        }

        tablaUsuariosBody.innerHTML = "";
        agregarFilaUsuario(usuario);

        // Activar botón mostrar todos
        btnReset.disabled = false;

    } catch (error) {
        console.error(error);
        alert("Error al buscar usuario");
    }
});

// Mostrar todos los usuarios
btnReset.addEventListener("click", () => {
    cargarUsuarios();
    btnReset.disabled = true; // desactivar hasta nueva búsqueda
});
