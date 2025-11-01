const container = document.querySelector(".container");
const btnSignIn = document.getElementById("btn-sign-in");
const btnSignUp = document.getElementById("btn-sign-up");

btnSignIn.addEventListener("click", () => {
    container.classList.remove("toggle");
});

btnSignUp.addEventListener("click", () => {
    container.classList.add("toggle");
});

/*login del usuario*/
const loginButton = document.querySelector(".sign-up .button");
const usernameInput = document.querySelector(".sign-up input[type='text']");
const passwordInput = document.querySelector(".sign-up input[type='password']");

loginButton.addEventListener("click", async (e) => {
    e.preventDefault();

    const userName = usernameInput.value;
    const password = passwordInput.value;

    try {
        const response = await fetch("http://localhost:8080/usuario");
        const data = await response.json();

        if (data.Estado === 1) {
            const usuarios = data.Usuerios; 
            const usuario = usuarios.find(u => u.userName === userName && u.password === password);

            if (usuario) {
                // Obtener roles
                const rolResponse = await fetch("http://localhost:8080/rol");
                const rolData = await rolResponse.json();
                
                if (rolData.Estado === 1) {
                    const roles = rolData.Roles;
                    const rolUsuario = roles.find(r => r.idRol === usuario.idRol);

                    alert(`Bienvenido ${usuario.userName}, tu rol es: ${rolUsuario.nombreRol}`);

                    // Redirigir según nombre del rol (ignorando idRol)
                    const rol = rolUsuario.nombreRol.toLowerCase();
                    if (rol === "administrador") {
                        window.location.href = "paginaAdmin.html"; 
                    } else if (rol === "vendedor") {
                        window.location.href = "paginaVendedor.html"; 
                    } else {
                        alert("Rol no reconocido");
                    }
                } else {
                    alert("No se pudieron obtener los roles");
                }
            } else {
                alert("Usuario o contraseña incorrecta");
            }
        } else {
            alert("No se pudieron obtener los usuarios");
        }
    } catch (error) {
        console.error(error);
        alert("Error de conexión con el servidor");
    }
});