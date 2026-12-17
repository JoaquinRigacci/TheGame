# The Game (Quick and Easy)

Trabajo Práctico Integrador de **Programación Orientada a Objetos (11076)**, Universidad Nacional de Luján.

Alumno: Joaquin Rigacci

Implementación en Java del juego de cartas cooperativo *The Game (Quick and Easy)*, para jugar en red de 2 a 5 jugadores. Usa el patrón MVC con Observer, RMI (librería `rmi-mvc` de la cátedra) y dos interfaces sobre el mismo modelo: una gráfica (Swing) y una de consola (JavaFX).

---

## Requisitos

| Requisito | Versión |
|---|---|
| JDK | 21 o superior (desarrollado con JDK 26) |
| JavaFX SDK | Desarrollado con 27.0.1.1 (se descarga de https://gluonhq.com/products/javafx/) |
| Librería RMI-MVC | Incluida en `lib/LibreriaRMIMVC.jar` |
| IDE | Desarrollado con IntelliJ IDEA |

---

## Configuración en IntelliJ IDEA

1. **Librerías** (*File → Project Structure → Libraries*):
   - Agregar `lib/LibreriaRMIMVC.jar`.
   - Agregar la carpeta `lib` del SDK de JavaFX.
2. **VM options de `AppCliente`** (*Run → Edit Configurations → AppCliente → Modify options → Add VM options*). Reemplazar la ruta por la del SDK de JavaFX instalado:

   ```
   --module-path "C:\javafx-sdk-27.0.1.1\lib" --add-modules javafx.controls --enable-native-access=javafx.graphics
   ```

3. **Varios clientes a la vez:** en la misma configuración, *Modify options → Allow multiple instances*.

`AppServidor` no usa JavaFX, así que no necesita VM options.

---

## Ejecución

### 1. Servidor

Ejecutar `ar.edu.unlu.thegame.AppServidor`.

- **IP:** `127.0.0.1` para jugar en la misma computadora, o la IP de la red local para jugar entre varias computadoras.
- **Puerto:** por ejemplo `8888`.

### 2. Un cliente por jugador

Ejecutar `ar.edu.unlu.thegame.AppCliente` una vez por jugador. En cada uno:

| Diálogo | Valor |
|---|---|
| IP de este cliente | `127.0.0.1` (o la IP de red de esa computadora) |
| Puerto de este cliente | **Uno distinto para cada cliente**: `9001`, `9002`, `9003`… |
| IP del servidor | La que se eligió en el servidor |
| Puerto del servidor | El que se eligió en el servidor (`8888`) |
| Vista | **Gráfica** o **Consola** |

En una misma partida se pueden combinar clientes con vista gráfica y con vista consola.

Para jugar entre varias computadoras de la misma red, puede ser necesario permitir Java en el firewall (redes privadas).

---

## Reglas del juego

- El mazo tiene **50 cartas**: números del 1 al 10 en 5 colores (rojo, azul, verde, amarillo y blanco).
- Hay dos pilas en la mesa:
  - **Ascendente (base 1):** se juega una carta **mayor** que la del tope, o **del mismo color**.
  - **Descendente (base 10):** se juega una carta **menor** que la del tope, o **del mismo color**.
- Cada jugador tiene hasta **2 cartas** en la mano.
- En su turno, cada jugador juega **al menos 1 y como máximo 2 cartas**. Al terminar el turno, repone su mano desde el mazo.
- **Victoria:** se juegan todas las cartas del mazo y de las manos.
- **Derrota:** al jugador que le toca no puede jugar ninguna de sus cartas.

### Puntaje y Top 5

- El **puntaje** es la cantidad de **cartas que quedaron sin jugar** (mazo + manos). Menos es mejor; **0 es victoria**.
- En caso de empate en el puntaje, queda mejor la partida que duró **menos turnos**.
- El **Top 5** se guarda en un archivo y se muestra al terminar cada partida.

---

## Cómo jugar

### Vista gráfica

1. Escribir el nombre.
2. En la sala de espera: **Iniciar partida** (cuando estén todos) o **Cargar partida**.
3. Durante la partida: hacer clic en una carta de la mano para seleccionarla y después en la pila donde jugarla. **Terminar turno** pasa el turno. **Guardar partida** guarda la partida actual.

### Vista consola

Escribir el nombre para unirse. Después, los comandos son:

| Comando | Acción |
|---|---|
| `iniciar` | Empieza la partida |
| `jugar <carta> <asc\|desc>` | Juega la carta indicada de la mano. Ejemplo: `jugar 2 asc` |
| `terminar` | Termina el turno |
| `guardar` | Guarda la partida |
| `cargar` | Continúa la partida guardada |
| `ayuda` | Muestra los comandos |

### Guardar y cargar una partida

1. Durante la partida, guardar.
2. Más tarde (aunque se haya cerrado el servidor), iniciar el servidor y los clientes, unirse **con los mismos nombres** que tenían los jugadores y elegir **Cargar partida**.

Se guarda una sola partida: guardar de nuevo reemplaza la anterior.

---

## Estructura del proyecto

```
src/ar/edu/unlu/thegame/
├── AppServidor.java          Inicia el servidor RMI con el modelo
├── AppCliente.java           Inicia un cliente: vista + controlador
├── modelo/                   Lógica del juego (no depende de las vistas)
│   ├── JuegoTheGame          Modelo remoto observable
│   ├── IJuegoTheGame         Interfaz remota del modelo
│   ├── Carta, Color, Mazo, Jugador, Turno
│   ├── PilaDescarte, TipoPila
│   ├── EventoJuego           Eventos que se notifican a los observadores
│   ├── Ranking, ResultadoPartida   Top 5
│   └── EstadoPartida         Datos de una partida guardada
├── controlador/
│   └── ControladorTheGame    Une cada vista con el modelo remoto
├── vista/
│   ├── Vista                 Interfaz común de las vistas
│   ├── VistaGrafica          Interfaz gráfica (Swing)
│   └── VistaConsolaFX        Interfaz de consola (JavaFX)
├── servicios/
│   ├── Serializador          Lectura y escritura de objetos en archivos
│   └── AddableObjectOutputStream
└── recursos/                 Imagen de fondo y tipografía
```

### Archivos que genera el juego

El servidor crea estos archivos en su directorio de trabajo (en IntelliJ, la raíz del proyecto):

| Archivo | Contenido |
|---|---|
| `ranking.dat` | Top 5 |
| `partida.dat` | Partida guardada |

Se pueden borrar para empezar de cero.

## Diagrama UML
El diagrama de clases está en `docs/UML_TheGame.pdf`.