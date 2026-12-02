# Miniproyecto 2: Hangman — El ahorcado

**Tecnología:** Java + JavaFX, patrón Modelo–Vista–Controlador (MVC).

Esta guía reúne el alcance, las reglas acordadas, las historias de usuario, los criterios de aceptación y las pruebas previstas. El plan tiene tres versiones incrementales: reescritura y base, juego jugable, y entrega/pulido.

## 1. Qué es el proyecto

Aplicación de escritorio en la que una persona juega contra el computador. El computador selecciona al azar una palabra desde `palabras.txt`; el jugador intenta descubrirla letra por letra y gana antes de cometer seis errores.

Además de la mecánica del juego, el proyecto debe demostrar:

- Separación de responsabilidades entre Modelo, Vista y Controlador.
- Lectura de palabras desde un archivo de texto.
- Registro persistente de partidas terminadas y consulta del historial.
- Pruebas progresivas por versión y una matriz con los resultados.

## 2. Reglas del juego

**Inicio:** al pulsar «Nueva partida», se valida el nombre del jugador: debe tener contenido y no contener comas. Si es válido, se lee `palabras.txt`, se elige una palabra al azar y se muestra una casilla por cada letra, con seis intentos disponibles.

**Turnos:** el jugador introduce letras directamente con el teclado; no escribe cada intento en un campo ni confirma con un botón. Si la letra aparece en la palabra, se revelan todas sus posiciones. Por ejemplo, al adivinar `a` en `palabra`, se muestra `_ a _ a _ _ a`.

**Errores e intentos:** una letra que no aparece en la palabra descuenta un intento solo la primera vez que se prueba. Repetir una letra o pulsar un dato inválido informa lo ocurrido y no descuenta intentos.

**Fin de partida:** al revelar todas las letras, el resultado es «Victoria». Al llegar a seis errores, el resultado es «Derrota». En ambos casos se revela la palabra secreta y se dejan de procesar jugadas hasta iniciar otra partida.

**Archivos:**

- `palabras.txt`: una palabra por línea, en minúsculas y sin tildes. Se vuelve a leer al iniciar cada partida. Si falta, no se puede leer o no contiene palabras utilizables, se informa el problema y «Nueva partida» queda disponible para reintentar.
- `historial.txt`: al terminar cada partida se agrega exactamente una línea, sin reemplazar las anteriores. El formato es `nombre,palabra,resultado,errores`; por ejemplo: `Sara,palabra,Victoria,2`.
- «Ver historial» presenta los registros del archivo. Si todavía no existe, informa que no hay partidas guardadas. Si falla el guardado, se informa el error, pero la victoria o derrota permanece visible.

## 3. Referencia para la interfaz

La imagen entregada sirve como referencia de distribución; no identifica la palabra secreta. Sus siete casillas y las tres letras `A` visibles no deben usarse para deducir ni fijar una palabra.

La pantalla debe organizar:

1. El rótulo «Nombre del jugador», su campo de texto y el botón «Nueva partida».
2. Una zona de juego separada visualmente, con el rótulo «Palabra secreta».
3. Una casilla gráfica por cada letra de la palabra. Las casillas se crean según la longitud de la palabra y muestran las letras descubiertas; pueden implementarse con `Label`.
4. El mensaje «Pulsa una letra en el teclado», el contador dinámico de intentos —por ejemplo, «Intentos restantes: 6 de 6»— y un mensaje del último evento. Si se adivina una letra, este puede indicar cuántas veces aparece, por ejemplo, «La letra A aparece 3 veces».
5. El botón «Ver historial», separado de la zona de juego.

Las letras mostradas en las casillas y mensajes pueden presentarse en mayúsculas, aunque internamente se comparen en minúsculas. El juego no requiere un campo ni un botón para introducir cada letra.

## 4. Decisiones y límites de alcance

- Solo se guarda una partida cuando termina en victoria o derrota. Un registro incluye el nombre, la palabra, el resultado y el número de errores.
- Para que el ejemplo `mañana` sea jugable, se acepta `ñ` como letra; se normalizan mayúsculas a minúsculas. Las vocales acentuadas no son intentos válidos porque las palabras del archivo se especifican sin tildes. **Esta es una decisión de interpretación del ejemplo**, que se debe confirmar si el formato esperado por el curso define otro alfabeto.
- Las líneas vacías de `palabras.txt` no son palabras utilizables. Si no queda ninguna palabra válida para elegir, se informa el problema sin iniciar la partida.
- `palabras.txt` y `historial.txt` son archivos de datos, no código fuente. Esta guía asume que están en la raíz del proyecto y se leen desde el directorio de trabajo; la configuración de Maven/IDE debe respetar esa ubicación y permitir sustituir temporalmente el diccionario durante las pruebas.
- El nombre se valida antes de comenzar. Un nombre vacío (también si contiene solo espacios) o que incluya una coma no inicia una partida.
- No se agregan categorías, pistas, cuentas, red, puntajes acumulados, animaciones ni reglas adicionales que no estén en el enunciado.
- La arquitectura MVC mantiene las reglas de la partida fuera de la vista. La vista presenta el estado y entrega las acciones del usuario al controlador; el modelo gestiona la palabra, letras probadas, intentos y resultado.

## 5. Cómo leer el plan

- Cada versión debe dejar una aplicación ejecutable y comprobable; las funcionalidades se construyen sin saltar etapas.
- Las pruebas correspondientes se ejecutan al cerrar cada versión. En la tercera versión se consolidan los resultados de todas ellas en la matriz de pruebas.
- Cada historia usa el formato **Como – Quiero – Para**. Sus criterios de aceptación se expresan como tareas observables.
- Las tareas se etiquetan por necesidad (**Alta**, necesaria para que la versión cumpla su objetivo; **Media**, mejora importante; **Baja**, pulido) y por origen (**Enunciado**, **Boceto**, **Profesora** o **Propuesta**).
- Las pruebas automatizadas cubren principalmente el modelo y las operaciones con archivos; los comportamientos visuales y de teclado se complementan con pruebas manuales de aceptación.

| Versión | Nombre | Resultado esperado | Historias |
|---|---|---|---|
| 1 | Reescritura y base | Aplicación Hangman ejecutable, partida inicializable y tablero dinámico | HU-01 |
| 2 | Jugable | Letras por teclado, progreso, victoria, derrota y reinicio | HU-02 a HU-03 |
| 3 | Entrega y pulido | Historial, mensajes robustos, interfaz final y matriz de pruebas | HU-04 a HU-05 |

---

# VERSIÓN 1: Reescritura y base

**Objetivo:** reemplazar la aplicación de registros que existe actualmente por la base del juego Hangman. Al final se puede iniciar una partida válida, cargar una palabra y presentar el tablero, aunque todavía no se pueda adivinar con el teclado.

## HU-01. Iniciar una partida y ver el tablero

**Como** jugador, **quiero** iniciar una partida con mi nombre y ver el tablero correspondiente a la palabra elegida, **para** saber qué letras debo descubrir y cuántos errores puedo cometer.

**Criterios de aceptación / tareas:**

- **Super tarea A: Reescritura de la aplicación** (Alta | Propuesta)
  - La aplicación abre como Hangman y reemplaza la pantalla y el flujo de registros personales existentes.
  - Se conserva la separación MVC: el modelo mantiene el estado de la partida, el controlador coordina eventos y la vista presenta la información.
  - La aplicación puede ejecutarse desde el proyecto Maven.
- **Super tarea B: Validar e iniciar** (Alta | Enunciado)
  - La pantalla incluye el campo «Nombre del jugador» y el botón «Nueva partida».
  - Un nombre vacío, compuesto solo por espacios o con comas se rechaza con un mensaje; no comienza una partida.
  - Con un nombre válido se lee `palabras.txt`, se elige una palabra al azar y se inicia la partida.
  - Si el archivo falta, está vacío, no se puede leer o no contiene palabras utilizables, se informa el problema; «Nueva partida» sigue disponible para reintentar.
- **Super tarea C: Preparar y mostrar el tablero** (Alta | Boceto, Enunciado)
  - La zona de juego muestra «Palabra secreta» y crea una casilla por cada letra de la palabra, inicialmente oculta.
  - El contador comienza en «Intentos restantes: 6 de 6».
  - Se muestran la indicación para usar el teclado y un área para mensajes del juego.
  - La interfaz permite distinguir la zona del jugador de la zona de juego, como en el boceto.

**Pruebas de la versión 1 — Reescritura y base:**

- Ejecutar la aplicación y comprobar que inicia la nueva pantalla Hangman, no el formulario de registros anterior.
- Iniciar con un nombre válido y un `palabras.txt` válido; comprobar que se muestra una casilla por letra y que el contador inicia en seis.
- Intentar iniciar con nombre vacío y con un nombre que contenga coma; comprobar que no inicia la partida.
- Probar `palabras.txt` ausente, vacío e inaccesible; comprobar el mensaje y que se puede volver a intentar sin cerrar la aplicación.
- Registrar los casos, datos usados, resultado esperado y resultado obtenido en la matriz de pruebas.

---

# VERSIÓN 2: Jugable

**Objetivo:** completar la mecánica del ahorcado: procesar letras desde el teclado, actualizar casillas e intentos y resolver la partida sin permitir jugadas después del resultado.

## HU-02. Adivinar letras desde el teclado

**Como** jugador, **quiero** teclear letras y ver su efecto en el tablero, **para** descubrir la palabra sin usar un campo o botón de confirmación por cada intento.

**Criterios de aceptación / tareas:**

- **Super tarea A: Procesar una letra** (Alta | Enunciado)
  - La partida recibe letras directamente desde el teclado, sin requerir un campo de entrada ni una confirmación.
  - La comparación no distingue entre mayúscula y minúscula; una letra válida se normaliza antes de evaluarse.
  - Si la letra está en la palabra, se revelan todas sus posiciones y se informa cuántas veces aparece.
- **Super tarea B: Gestionar errores y entradas repetidas** (Alta | Enunciado)
  - Una letra incorrecta que no se había probado reduce los intentos restantes en uno.
  - Una letra ya probada informa que está repetida y no cambia los intentos.
  - Una tecla que no representa una letra válida informa que el dato es inválido y no cambia los intentos.
  - El contador y las casillas se actualizan de forma coherente después de cada entrada válida.

## HU-03. Terminar y reiniciar la partida

**Como** jugador, **quiero** que el juego reconozca la victoria o la derrota y permita comenzar otra partida, **para** completar el reto y volver a jugar.

**Criterios de aceptación / tareas:**

- **Super tarea A: Resolver la partida** (Alta | Enunciado)
  - Al descubrir todas las letras, se muestra «Victoria».
  - Al cometer el sexto error, se muestra «Derrota».
  - En ambos resultados se revela la palabra secreta y se conserva visible el estado final.
- **Super tarea B: Bloquear y reiniciar** (Alta | Enunciado)
  - Después de la victoria o derrota, las letras tecleadas no cambian el tablero ni el resultado.
  - «Nueva partida» inicia una palabra nueva y reinicia casillas, letras probadas, contador y mensajes de estado.
  - Una partida nueva vuelve a leer `palabras.txt`.

**Pruebas de la versión 2 — Jugable:**

- Usar temporalmente un `palabras.txt` de una sola palabra, por ejemplo `palabra`; teclear `a` y comprobar que se revelan todas sus posiciones.
- Probar una letra incorrecta por primera vez, volver a teclearla y probar un dato inválido; comparar el contador antes y después de cada acción.
- Completar una victoria y comprobar que se revela la palabra y no se aceptan más jugadas.
- Provocar la derrota al sexto error y comprobar que se revela la palabra y no se aceptan más jugadas.
- Iniciar otra partida y comprobar que las casillas, letras probadas, intentos y mensajes corresponden al nuevo juego.
- Registrar pruebas automatizadas del modelo y pruebas manuales del teclado/interfaz en la matriz.

---

# VERSIÓN 3: Entrega y pulido

**Objetivo:** registrar y consultar partidas, completar la interfaz de referencia, hacer visibles los errores de archivo sin perder el resultado y reunir evidencias de prueba.

## HU-04. Guardar y consultar el historial

**Como** jugador, **quiero** que las partidas terminadas se guarden y poder consultar el historial, **para** revisar los resultados de las partidas anteriores.

**Criterios de aceptación / tareas:**

- **Super tarea A: Agregar el resultado al archivo** (Alta | Enunciado)
  - Al terminar una partida se agrega exactamente una línea a `historial.txt`, con los campos y el orden `nombre,palabra,resultado,errores`.
  - Se conservan las líneas anteriores; el resultado es exactamente «Victoria» o «Derrota» y los errores corresponden al contador final.
  - Un fallo de escritura se informa y no oculta ni reinicia el tablero ni el resultado final.
- **Super tarea B: Mostrar el historial** (Alta | Enunciado, Boceto)
  - La interfaz incluye el botón «Ver historial».
  - Al pulsarlo se leen y muestran los registros existentes.
  - Si el archivo todavía no existe, se informa que no hay partidas guardadas.
  - Si no se puede leer el archivo, se informa el error sin alterar la partida actual.

## HU-05. Completar la interfaz y demostrar el funcionamiento

**Como** equipo, **quiero** completar la presentación y verificar el juego con pruebas por versión, **para** entregar una aplicación clara y evidencias verificables de sus requisitos.

**Criterios de aceptación / tareas:**

- **Super tarea A: Ajustar la interfaz al boceto** (Alta | Boceto)
  - Se muestra el nombre y el botón «Nueva partida» en la parte superior, y la zona de juego queda separada visualmente.
  - Las casillas usan controles gráficos, una por letra, y se ajustan a la longitud de cada palabra.
  - Son visibles la indicación de teclado, los intentos restantes, el mensaje del último evento y el botón «Ver historial».
  - Los mensajes distinguen inicio, acierto, error, repetición, dato inválido, victoria, derrota y errores de archivo.
  - La imagen es una referencia de distribución; no se codifica como palabra de prueba ni se presupone qué palabra de siete letras representa.
- **Super tarea B: Consolidar la matriz de pruebas** (Alta | Profesora)
  - Se conserva un registro de pruebas por versión con identificador, HU/versión, precondiciones y datos, acción, resultado esperado, resultado obtenido y estado.
  - Se anotan los casos no ejecutados o bloqueados y la razón; solo se marca aprobada una prueba que se haya ejecutado.
  - Se incluyen los escenarios de diccionario, letras repetidas/incorrectas/inválidas, victoria/derrota, bloqueo después del resultado e historial.

**Pruebas de la versión 3 — Entrega y pulido:**

- Terminar dos partidas y pulsar «Ver historial»; comprobar que se agregó una línea por partida y que la primera se conservó.
- Consultar el historial antes de que exista `historial.txt`; comprobar el mensaje de que aún no hay partidas guardadas.
- Simular un fallo al escribir el historial; comprobar que se informa el error y que el resultado de la partida sigue visible.
- Después de victoria y derrota, teclear otra letra; comprobar que no cambia la partida y que no se agrega otro registro.
- Revisar visualmente la pantalla contra el boceto y repetir las pruebas esenciales de las versiones anteriores.

## 6. Fuera del plan

No forman parte de esta entrega, salvo que se acuerden después: animaciones, sonidos, pistas, categorías de palabras, cuentas de usuario, juego en red, puntajes acumulados o cualquier funcionalidad adicional al flujo de Hangman descrito aquí.
