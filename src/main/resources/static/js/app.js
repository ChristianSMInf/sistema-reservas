function obtenerUsuario() {
    return {
        id: localStorage.getItem("usuarioId"),
        nombre: localStorage.getItem("usuario"),
        rol: localStorage.getItem("rol")
    };
}

function crearModalSistema() {
    let modal = document.getElementById("modalSistema");

    if (modal) {
        return modal;
    }

    modal = document.createElement("div");
    modal.id = "modalSistema";
    modal.className = "system-modal-overlay";
    modal.style.display = "none";

    modal.innerHTML = `
        <div class="system-message-card">
            <div id="modalSistemaIcono" class="system-message-icon info">i</div>
            <h2 id="modalSistemaTitulo">Sistema de Reservas UV</h2>
            <p id="modalSistemaTexto"></p>

            <div id="modalSistemaAcciones" class="system-message-actions"></div>
        </div>
    `;

    document.body.appendChild(modal);
    return modal;
}

function mostrarMensaje(mensaje, tipo = "info", tituloPersonalizado = null) {
    return new Promise(resolve => {
        const modal = crearModalSistema();

        const icono = document.getElementById("modalSistemaIcono");
        const titulo = document.getElementById("modalSistemaTitulo");
        const texto = document.getElementById("modalSistemaTexto");
        const acciones = document.getElementById("modalSistemaAcciones");

        const titulos = {
            success: "Operación realizada",
            error: "Atención",
            warning: "Aviso del sistema",
            info: "Sistema de Reservas UV"
        };

        const iconos = {
            success: "✓",
            error: "!",
            warning: "!",
            info: "i"
        };

        icono.className = "system-message-icon " + tipo;
        icono.innerText = iconos[tipo] || "i";

        titulo.innerText = tituloPersonalizado || titulos[tipo] || "Sistema de Reservas UV";
        texto.innerText = mensaje;

        acciones.innerHTML = `
            <button type="button" class="btn-primary" id="modalSistemaAceptar">
                Aceptar
            </button>
        `;

        modal.style.display = "flex";

        document.getElementById("modalSistemaAceptar").onclick = function() {
            modal.style.display = "none";
            resolve(true);
        };
    });
}

function confirmarAccion(mensaje, titulo = "Confirmar acción") {
    return new Promise(resolve => {
        const modal = crearModalSistema();

        const icono = document.getElementById("modalSistemaIcono");
        const tituloModal = document.getElementById("modalSistemaTitulo");
        const texto = document.getElementById("modalSistemaTexto");
        const acciones = document.getElementById("modalSistemaAcciones");

        icono.className = "system-message-icon warning";
        icono.innerText = "!";

        tituloModal.innerText = titulo;
        texto.innerText = mensaje;

        acciones.innerHTML = `
            <button type="button" class="btn-secondary" id="modalSistemaCancelar">
                Cancelar
            </button>
            <button type="button" class="btn-danger" id="modalSistemaConfirmar">
                Confirmar
            </button>
        `;

        modal.style.display = "flex";

        document.getElementById("modalSistemaCancelar").onclick = function() {
            modal.style.display = "none";
            resolve(false);
        };

        document.getElementById("modalSistemaConfirmar").onclick = function() {
            modal.style.display = "none";
            resolve(true);
        };
    });
}

async function mensajeYRedirigir(mensaje, url, tipo = "success") {
    await mostrarMensaje(mensaje, tipo);
    window.location.href = url;
}

function validarSesion() {
    const usuario = obtenerUsuario();

    if (!usuario.id) {
        window.location.href = "/login.html";
        return null;
    }

    const nombreUsuario = document.getElementById("nombreUsuario");
    if (nombreUsuario) {
        nombreUsuario.innerText = usuario.nombre || "";
    }

    return usuario;
}

function validarAdmin() {
    const usuario = validarSesion();

    if (!usuario || usuario.rol !== "ADMIN") {
        mostrarMensaje("Acceso restringido. Debe iniciar sesión con un usuario administrador.", "error")
            .then(() => {
                window.location.href = "/index.html";
            });
        return null;
    }

    return usuario;
}

function cerrarSesion() {
    localStorage.clear();
    window.location.href = "/index.html";
}


function escaparHtml(texto) {
    const div = document.createElement("div");
    div.textContent = texto == null ? "" : String(texto);
    return div.innerHTML;
}

function alternarSelectorPersonalizado(idSelector) {
    const selector = document.getElementById(idSelector);

    document.querySelectorAll(".custom-select.open").forEach(item => {
        if (item.id !== idSelector) {
            item.classList.remove("open");
        }
    });

    selector.classList.toggle("open");
}

function cerrarSelectoresPersonalizados() {
    document.querySelectorAll(".custom-select.open").forEach(item => {
        item.classList.remove("open");
    });
}

document.addEventListener("click", function(event) {
    if (!event.target.closest(".custom-select")) {
        cerrarSelectoresPersonalizados();
    }
});
