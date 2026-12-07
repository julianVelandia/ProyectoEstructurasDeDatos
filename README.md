# Proyecto Estructuras de Datos

Universidad Nacional de Colombia, sede Bogotá

![Pantalla de la competencia](img/pantalla.png)

## Qué deben hacer

Programar en Java el bot de un camión que recorre un mapa de carreteras de unos 2500 nodos y debe pasar por 10 checkpoints en orden. En cada intersección su bot decide por qué vía seguir, cuándo recargar combustible y cuándo usar un boost. Gana el equipo con el menor puntaje, que es el tiempo de carrera más las penalizaciones.

Durante la carrera aparecen cierres de vías, trancones y cambios de peaje que no se conocen de antemano, así que su bot debe replanificar.

El código base está en [`src/Bot.java`](src/Bot.java) y solo trae comentarios que explican qué hace cada método. Ustedes escriben el algoritmo.

## Reglas principales

1. Las clases de `src/` como `RaceInfo`, `RaceState`, `Edge`, `Event` y `Action` no se modifican. Ahí están documentados todos los datos y las fórmulas de tiempo y combustible.
2. Se entrega un solo archivo `Bot.java`, sin `package`, con la clase pública `Bot` y los métodos `init` y `next`.
3. Solo Java 21 estándar, sin librerías externas, sin red, sin archivos, sin hilos.
4. El tanque tiene capacidad para 1800 de combustible y solo se recarga en estaciones. Si se acaba, la carrera termina.
5. Pasar por un peaje suma su valor al puntaje, exceder el peso máximo de una vía suma 40 y una acción inválida suma 10.
6. Cada decisión debe tomar menos de 200 ms.


## Cómo probar

Necesitan JDK 21 o superior. El simulador aplica exactamente las mismas reglas que el juez.

```bash
javac -encoding UTF-8 -d out src/*.java
java -cp out Simulador
java -cp out Simulador mapas/practica-1.txt --traza
```

Los mapas de la carpeta `mapas` son de práctica. El mapa de la competencia es otro, así que no dejen nada fijo en el código.

## Cómo enviar

1. Un integrante inscribe al equipo con el QR que se muestra en clase.
2. Envían el contenido completo de `Bot.java` en el [Form de envío](https://docs.google.com/forms/d/e/1FAIpQLSd4hD0fs020DCMIdvqZvLBI3E5xhXBj4FgXXBg2v1vfD5H06Q/viewform) con su correo @unal.edu.co.
3. Cada equipo tiene 5 intentos y cuenta el mejor. Un envío que no compila también gasta un intento.


## Video final

Al terminar, cada equipo graba un video y lo sube a YouTube. En el video dicen de qué grupo son, hablan todos los integrantes y explican el algoritmo que utilizaron.

El video vale la mitad de la nota del proyecto.

En clase les digo cuando se entrega

## Uso de IA

Pueden usar cualquier herramienta de IA.
