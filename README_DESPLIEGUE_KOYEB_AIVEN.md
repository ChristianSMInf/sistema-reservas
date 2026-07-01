# Despliegue del Sistema de Reservas en Koyeb + Aiven MySQL

Este proyecto es una aplicación Spring Boot con Maven, Java 17 y MySQL.

## 1. Base de datos en Aiven

1. Crear cuenta en Aiven.
2. Crear servicio MySQL Free.
3. Esperar a que el servicio diga `Running`.
4. Entrar al servicio MySQL y copiar estos datos desde `Connection information`:
   - Host
   - Port
   - User, normalmente `avnadmin`
   - Password
   - Database, normalmente `defaultdb`

La URL JDBC debe quedar así:

```text
jdbc:mysql://HOST:PUERTO/defaultdb?sslmode=require
```

Reemplaza `HOST`, `PUERTO` y `defaultdb` con los datos reales de Aiven.

## 2. Subir proyecto a GitHub

1. Crear un repositorio nuevo en GitHub.
2. Subir esta carpeta completa.
3. No subir datos privados ni contraseñas escritas en el código.

## 3. Publicar en Koyeb

1. Crear cuenta en Koyeb.
2. Crear una app o servicio nuevo.
3. Elegir GitHub como origen.
4. Seleccionar el repositorio del sistema.
5. Koyeb debe detectar el Dockerfile.
6. En variables de entorno agregar:

```text
DB_URL=jdbc:mysql://HOST:PUERTO/defaultdb?sslmode=require
DB_USER=avnadmin
DB_PASSWORD=TU_PASSWORD_DE_AIVEN
```

7. Exponer el puerto 8080 con ruta `/`.
8. Presionar Deploy.

## 4. Abrir el sistema

Cuando Koyeb termine el despliegue, entregará una URL parecida a:

```text
https://sistema-reservas-tuusuario.koyeb.app
```

Entra a esa URL desde cualquier computador o celular.

## 5. Nota importante

Este sistema tiene la seguridad básica desactivada para facilitar pruebas. Es útil para una demostración o trabajo académico, pero no debe usarse con datos reales sensibles sin mejorar la seguridad de usuarios, roles y endpoints.
