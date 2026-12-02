# Hangman

Aplicación de escritorio para jugar al ahorcado contra el computador. El jugador escribe su nombre, inicia una partida y debe descubrir una palabra secreta seleccionada desde un archivo de texto antes de cometer seis errores. Las letras se capturan directamente desde el teclado y las posiciones descubiertas se muestran en casillas dinámicas.

## Información del proyecto

| Dato | Información |
|---|---|
| Nombre del estudiante | Juan Felipe Vidal |
| Código estudiantil | 2439854 |
| Curso | 750014C FPOE |
| Tecnología | Java + JavaFX |
| Arquitectura | Modelo–Vista–Controlador |

## Requisitos

- JDK 17.
- IntelliJ IDEA con soporte para proyectos Maven.
- No es necesario instalar JavaFX por separado; Maven administra las dependencias del proyecto.

## Archivos de datos

Mantener los archivos junto a la raíz del proyecto:

- `palabras.txt`: contiene una palabra por línea, en minúsculas y sin tildes.
- `historial.txt`: almacena las partidas finalizadas.

Cada partida termina con una línea en el siguiente formato:

```text
nombre,palabra,resultado,errores
```

Ejemplo:

```text
Sara,palabra,Victoria,2
```

El archivo de historial puede no existir antes de la primera partida. La aplicación lo crea al guardar el primer resultado.

## Cómo ejecutar

### Desde IntelliJ IDEA

1. Abrir la carpeta del proyecto o importar `pom.xml` como proyecto Maven.
2. Configurar el proyecto con JDK 17 y esperar a que Maven descargue las dependencias.
3. En la ventana **Maven**, abrir **Plugins → javafx → javafx:run**.

### Desde una terminal

Ejecutar el siguiente comando desde la raíz del proyecto.

**Windows PowerShell**

```powershell
.\mvnw.cmd javafx:run
```

**macOS o Linux**

```bash
./mvnw javafx:run
```

## Cómo jugar

1. Escribir el nombre del jugador.
2. Pulsar **Nueva partida**.
3. Pulsar letras del teclado directamente sobre la ventana.
4. Las letras correctas aparecen en todas sus posiciones.
5. Las letras incorrectas descuentan un intento la primera vez que se prueban.
6. Repetir una letra o presionar una tecla inválida no reduce los intentos.
7. Al descubrir la palabra se muestra **Victoria**. Al cometer seis errores se muestra **Derrota**.
8. Finalizada la partida, puede iniciar una nueva.

Pulsar **Ver historial** permite consultar las partidas guardadas.

## Funcionalidades

- Selección aleatoria de una palabra desde `palabras.txt`.
- Validación del nombre: no puede estar vacío ni contener comas.
- Tablero dinámico con una casilla por cada letra.
- Captura de letras desde el teclado, sin campo de texto ni botón de confirmación.
- Reconocimiento de letras repetidas dentro de la palabra.
- Contador de seis intentos que conserva el estado ante repeticiones y datos inválidos.
- Revelación completa de la palabra al finalizar.
- Bloqueo de jugadas después de una victoria o derrota.
- Reinicio completo de la partida.
- Registro persistente de victoria o derrota en `historial.txt`.
- Consulta del historial desde la interfaz.
- Mensajes claros ante archivos inexistentes, vacíos o inaccesibles.

## Etapas implementadas

| Versión | Alcance |
|---|---|
| 1 — Reescritura y base | Nueva aplicación Hangman, validación del nombre, lectura del diccionario y tablero dinámico. |
| 2 — Jugable | Captura de letras, aciertos, errores, repetición, victoria, derrota y reinicio. |
| 3 — Entrega y pulido | Historial persistente, consulta de partidas, interfaz completa y pruebas automatizadas. |

Las historias de usuario, criterios de aceptación y escenarios de prueba se encuentran en `hangman_historias_usuario.md`.

## Estructura principal

| Archivo o carpeta | Rol |
|---|---|
| `src/main/java/.../model/Partida.java` | Conserva la palabra, las letras probadas, los intentos y el estado de la partida. |
| `src/main/java/.../model/ServicioPartida.java` | Valida el nombre y crea una nueva partida. |
| `src/main/java/.../model/RepositorioPalabras.java` | Lee `palabras.txt` y selecciona una palabra válida. |
| `src/main/java/.../model/RepositorioHistorial.java` | Guarda y carga los registros de partidas. |
| `src/main/java/.../model/RegistroPartida.java` | Construye la línea que se escribe en el historial. |
| `src/main/java/.../model/ResultadoIntento.java` | Representa el resultado de cada letra procesada. |
| `src/main/java/.../controller/HangmanController.java` | Conecta la interfaz con la lógica del modelo y procesa eventos de teclado. |
| `src/main/java/.../HangmanApplication.java` y `Launcher.java` | Inician la aplicación JavaFX. |
| `src/main/java/module-info.java` | Declara los módulos y paquetes usados por JavaFX. |
| `src/main/resources/.../view/hangman-view.fxml` | Define la distribución de la ventana. |
| `src/test/java/` | Contiene las pruebas automatizadas del modelo y los archivos. |
| `palabras.txt` | Contiene las palabras que puede seleccionar el juego. |
| `historial.txt` | Conserva las partidas finalizadas. |

## Pruebas automatizadas

Desde la raíz del proyecto:

**Windows PowerShell**

```powershell
.\mvnw.cmd test
```

**macOS o Linux**

```bash
./mvnw test
```
