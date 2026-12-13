# Minichess (Gardner 5x5) con minimax, poda alfa-beta y heurísticas

Proyecto de **Programación Avanzada** (2.º DAM, RA2 y RA3). Proyecto individual.

**Autor:** Alvaro Serna Lozano

Aplicación de escritorio (Java + Swing) en la que una persona juega al minichess contra el ordenador y puede **comparar, sobre la misma posición, cuatro versiones del algoritmo de búsqueda**: una versión inicial exacta (minimax) y tres versiones con mejoras (poda alfa-beta, ordenación de movimientos y evaluación posicional).

---

## 1. Requisitos

- **JDK 21** (no basta un JRE: hace falta el compilador `javac`).
- Conexión a internet **la primera vez**: el Maven Wrapper descarga Maven y sus plugins.
- No hace falta tener Maven instalado.

Comprueba tu Java con:

```
javac -version
```

Debe mostrar la versión 21. Si dice que `javac` no se reconoce, o si Maven se queja de que no hay compilador ("No compiler is provided in this environment"), la terminal está usando un Java sin compilador. En ese caso apunta `JAVA_HOME` a un JDK 21 en esa terminal:

```
# Windows (cmd), solo para la ventana actual
set JAVA_HOME=C:\ruta\al\jdk-21

# Linux / macOS
export JAVA_HOME=/ruta/al/jdk-21
```

## 2. Cómo ejecutarlo

Descarga o clona el repositorio y **entra en la carpeta `minichess`** (la que contiene `pom.xml` y la carpeta `datos`). Es importante ejecutar desde ahí, porque el programa busca los archivos de ejemplo en `datos/` de forma relativa.

```
git clone https://github.com/Alvarostr/MiniAjedrez.git
cd MiniAjedrez/minichess
```

**Abrir la aplicación (interfaz gráfica):**

```
# Windows
mvnw.cmd compile exec:java

# Linux / macOS (si hace falta: chmod +x mvnw)
./mvnw compile exec:java
```

**Lanzar los experimentos por consola** (comparaciones de nodos, evaluación y torneos entre motores; tarda unos segundos):

```
mvnw.cmd compile exec:java -Dexec.mainClass=minichess.Experimentos
```

En PowerShell, el argumento `-Dexec.mainClass=...` debe ir entre comillas.

> Probado en Windows con JDK 21.

## 3. Uso de la aplicación

Juegas con las **blancas** (abajo) y el ordenador con las negras.

- **Mover:** haz clic en una pieza tuya (se marca en amarillo y aparecen puntos verdes en sus destinos legales) y después en el destino.
- **Algoritmo del ordenador:** elige entre las cuatro versiones (ver apartado 5).
- **Profundidad de búsqueda:** número de medias jugadas que mira por adelantado el ordenador (1 a 6).
- **Registro de jugadas:** muestra cada jugada en notación `e1-d1` y, en las del ordenador, el valor de la posición, los **nodos explorados** y el tiempo.
- **Comparar algoritmos (posición actual):** ejecuta las cuatro versiones sobre la posición que hay en pantalla (turno de las blancas) y muestra una tabla con jugada elegida, valor, nodos, tiempo y porcentaje de nodos respecto a minimax.
- **Cargar posición desde archivo...** y **Editar posición...:** permiten cambiar la posición de partida (ver apartado 4).
- **Nueva partida:** vuelve a la posición inicial.

## 4. Datos de ejemplo y formato de las posiciones

En la carpeta `datos/` hay cuatro posiciones de ejemplo:

| Archivo | Descripción |
|---|---|
| `inicial.txt` | Posición inicial de Gardner |
| `medio-juego-1.txt` | Posición con capturas posibles (un caballo negro en c3 ataca a la dama y al caballo blancos) |
| `mate-en-1.txt` | Mate en una jugada para las blancas |
| `final-coronacion.txt` | Un peón blanco a un paso de coronar |

**Formato** (también es el que se muestra en *Editar posición...*):

- 5 filas de 5 casillas; la primera fila del archivo es la fila 5 del tablero.
- Mayúsculas = blancas, minúsculas = negras: `K Q R B N P` (rey, dama, torre, alfil, caballo, peón).
- `.` = casilla vacía.
- Los espacios entre casillas, las líneas vacías y las líneas que empiezan por `#` (comentarios) se ignoran.
- Siempre **mueven las blancas** tras cargar una posición.
- Se valida: debe haber un rey de cada color, no puede haber peones en la primera ni en la última fila y el rey negro no puede estar en jaque (porque mueven las blancas). Si hay un error, se muestra un aviso con la causa.

Ejemplo (`mate-en-1.txt`):

```
# Mate en una jugada para las blancas.
k . . . .
. . . . .
. K . . .
. . . . .
. . . . R
```

## 5. Resumen técnico

### Reglas implementadas (variante simplificada de Gardner)

Tablero 5x5 con las piezas habituales. Simplificaciones: sin enroque, sin captura al paso, los peones avanzan siempre una casilla y **coronan siempre a dama**. Se detectan jaque, jaque mate y ahogado. No se detectan repeticiones de posición.

### Estructuras de datos

| Estructura | Uso | Por qué |
|---|---|---|
| Matriz `Pieza[5][5]` | Tablero | Acceso directo por fila y columna en tiempo constante; el generador de movimientos consulta casillas millones de veces |
| `record` (`Pieza`, `Movimiento`) | Piezas y movimientos | Inmutables, sin código repetitivo, seguros para guardar y comparar |
| `enum` (`TipoPieza`, `Color`, `Algoritmo`) | Tipos cerrados | Un `switch` sobre ellos no puede olvidarse de ningún caso |
| `List<Movimiento>` | Movimientos legales de una posición | Se recorre en orden y se puede reordenar |
| `int[][]` de direcciones y saltos | Generación de movimientos | Una sola función sirve para torre, alfil y dama cambiando la tabla |
| `int[][]` por tipo de pieza (tablas pieza-casilla) | Evaluación posicional | Bonus por casilla en una sola consulta |
| Pila implícita (recursión) con `aplicar`/`deshacer` | Búsqueda | Un único tablero que se modifica y se restaura, sin copiarlo en cada nodo |

### Algoritmo exacto (RA2): minimax

Versión inicial. Explora todo el árbol de jugadas hasta una profundidad dada; en las hojas puntúa la posición con la **evaluación por material** (peón 100, caballo y alfil 300, torre 500, dama 900). Maximiza en los turnos del jugador que busca y minimiza en los del rival. Los mates puntúan ±100000 más la profundidad restante, de modo que se prefiere ganar antes y perder más tarde.

- **Garantiza:** la mejor jugada *dentro de la profundidad explorada* y según la evaluación de material.
- **Limitaciones:** coste exponencial (unos 9-10 movimientos por posición, así que cada nivel multiplica los nodos por unas 9-10 veces) y efecto horizonte (no ve más allá del límite de profundidad).

### Mejoras (RA3)

1. **Poda alfa-beta.** Mantiene dos cotas y deja de explorar una rama cuando no puede cambiar la decisión. Devuelve **exactamente el mismo resultado que minimax** con menos nodos (optimización exacta, no heurística).
2. **Ordenación de movimientos (heurística de priorización, MVV-LVA).** Prueba antes las capturas, empezando por las que ganan más material (víctima más valiosa, atacante menos valioso) y las coronaciones. Mejora la eficacia de la poda sin cambiar el valor devuelto. Es un criterio supuesto: puede no ser el mejor orden.
3. **Evaluación posicional (función de evaluación heurística).** Suma al material un pequeño bonus según la casilla de cada pieza (tablas pieza-casilla): peones avanzados, piezas ligeras y dama centradas, torre en columnas centrales, rey resguardado. Los valores están escritos a mano y no garantizan la jugada óptima.

Las cuatro versiones disponibles en la aplicación son: Minimax (material), AlfaBeta (material), AlfaBeta + ordenación (material) y AlfaBeta + ordenación + posicional.

## 6. Resultados de la comparación

Nodos explorados a **profundidad 5**, jugando las blancas:

| Algoritmo | `inicial.txt` | `medio-juego-1.txt` |
|---|---|---|
| Minimax (material) | [por medir] | 164.495 |
| AlfaBeta (material) | 3.888 | 8.256 |
| AlfaBeta + ordenación (material) | 1.088 | 1.532 |
| AlfaBeta + ordenación + posicional | 1.251 | 1.756 |

- En `medio-juego-1.txt`, las tres versiones de material devuelven la misma jugada (b2-c3) y el mismo valor (200). La posicional elige d2-c3, otra captura del mismo caballo, y su valor está en otra escala (incluye los bonus), por lo que solo se comparan jugadas, no valores.
- En `inicial.txt`, alfa-beta con y sin ordenación devuelven el mismo valor y la misma jugada en las profundidades 1 a 6, y la ordenación reduce los nodos entre 1,8 y 4,7 veces (a profundidad 6: 13.526 contra 2.865).
- En medio juego, la poda junto con la ordenación explora unas 107 veces menos nodos que minimax. La versión posicional explora algo más que la de material ordenada, porque con una evaluación más fina la poda corta menos.

**Torneo entre motores** (`Experimentos`): 100 aperturas con 6 jugadas aleatorias reproducibles (semilla fija), cada una jugada dos veces con los colores intercambiados (200 partidas), con un límite de 100 medias jugadas. El motor es el mismo en ambos bandos (alfa-beta con ordenación) y solo cambia la evaluación.

| Profundidad | Gana posicional | Gana material | Ahogado | Sin resolver (límite de jugadas) |
|---|---|---|---|---|
| 3 | 61 | 46 | 4 | 89 |
| 4 | 70 | 37 | 3 | 90 |

Con profundidad 3 la diferencia no es concluyente. Con profundidad 4 hay evidencia favorable a la evaluación posicional, aunque las partidas no son independientes (motores deterministas y aperturas jugadas con ambos colores). Casi la mitad de las partidas no se resuelven en el límite de jugadas, y subir de profundidad 3 a 4 no lo ha reducido.

### Cómo reproducir la comparación

1. Abre la aplicación (apartado 2).
2. Pulsa **Cargar posición desde archivo...** y elige `inicial.txt` o `medio-juego-1.txt`.
3. Selecciona profundidad 5 y pulsa **Comparar algoritmos (posición actual)**.
4. Para los torneos y las tablas por consola, ejecuta `Experimentos` (apartado 2).

Los tiempos varían de un equipo a otro; los nodos explorados son la métrica estable.

## 7. Limitaciones conocidas

- Tras cargar una posición, siempre mueven las blancas.
- Coronación siempre a dama; sin enroque ni captura al paso.
- Sin detección de repeticiones: en los torneos, muchas partidas acaban por límite de jugadas.
- La evaluación posicional usa valores escritos a mano y no distingue entre apertura y final.
- Un solo caso de prueba por posición; los torneos son deterministas y no son partidas independientes.

## 8. Estructura del repositorio

```
MiniAjedrez/
├── README.md
├── .gitignore
└── minichess/
    ├── pom.xml
    ├── mvnw, mvnw.cmd, .mvn/        (Maven Wrapper)
    ├── datos/                        (posiciones de ejemplo)
    └── src/main/java/minichess/
        ├── Experimentos.java         (pruebas y torneos por consola)
        ├── model/                    Color, Movimiento, Pieza, Tabla, TipoPieza
        ├── engine/                   GeneradorMovimientos, Minimax, AlfaBeta,
        │                             Evaluador, OrdenadorMovimientos, Algoritmo,
        │                             Posiciones, Jugador, Partida, Torneo
        └── ui/                       AppMinichess, VentanaPrincipal, PanelTablero
```

La lógica del juego y de la búsqueda (`model`, `engine`) no depende de la interfaz (`ui`), por lo que se puede probar sin ventana, como hace `Experimentos`.
