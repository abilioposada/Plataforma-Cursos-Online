# API para una Plataforma de Cursos Online

Un instructor puede crear cursos. Un estudiante puede inscribirse en múltiples cursos.

La API debe gestionar la relación de inscripciones y permitir listar los cursos de un estudiante o los estudiantes de un curso

# Integrantes

| CARNET | CORREO | APELLIDOS | NOMBRES |
| --- | --- | --- | --- |
| PR17014 | pr17014@ues.edu.sv | Posada Reina | Manuel Abilio |
| CS12034 | cs12034@ues.edu.sv | Cambara Sandoval | Guillermo |
| GD14019 | gd14019@ues.edu.sv | Gámez Dueñas | Daniel Ernesto |

## Requerimientos

- Docker

### Inicializacion

Abrir terminal y correr el siguiente comando:

```batch|bash
docker compose up --build -d
```
Revisar base de datos en terminal:

```batch|bash
docker exec -it mysql_db_dev mysql -u root -p
```

## Pruebas e integracion continua

Con Java 25 instalado, ejecutar:

```bash
./gradlew test
```

Las pruebas usan H2 en memoria, sin requerir MySQL. La clase de prueba declara
explicitamente `CursosApplication` como configuracion de Spring Boot.

GitHub Actions ejecuta los tests en push y pull requests a `master` y
`desarrollo`, con Java 25. Los workflows usan acciones compatibles con Node.js 24:
`checkout@v5`, `setup-java@v5`, `upload-artifact@v6`,
`download-artifact@v7` y `github-script@v8`.

## Diagramas:

### Entidad-Relacion
[![Entidad-Relacion](./src/main/resources/static/diagramas/Entidad-Relacion.svg "Entidad-Relacion")](https://app.diagrams.net/#G1Zk41vk7w4nlJFcjxgWfQrw3sWo9-ktVV#%7B%22pageId%22%3A%22MpA_bfUj7DACWKivBm2_%22%7D)

### ER
[![ER](./src/main/resources/static/diagramas/ER.svg "ER")](https://app.diagrams.net/#G1Zk41vk7w4nlJFcjxgWfQrw3sWo9-ktVV#%7B%22pageId%22%3A%22zYdk7aZqAQoJcKxQO6y5%22%7D)

### Casos de Uso
[![Casos de Uso](./src/main/resources/static/diagramas/Diagrama-de-Uso.svg "Casos de Uso")](https://app.diagrams.net/#G1Zk41vk7w4nlJFcjxgWfQrw3sWo9-ktVV#%7B%22pageId%22%3A%22GL8w39yK3QvlQB7dP-3l%22%7D)
