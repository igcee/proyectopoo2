# Planificador de menús nutricionales

Segundo Proyecto Programado — Programación Orientada a Objetos (IC2101)
Instituto Tecnológico de Costa Rica, II Semestre 2026

**Integrantes**

- Ian Castro Esquivel
- Samuel Ureña González
- María Paula Monge Naranjo

## Descripción

Aplicación de consola en Java que permite consultar un catálogo de alimentos y armar el menú de un día. El usuario define un presupuesto de kilocalorías, una meta de porciones para cada grupo simple (lácteos, vegetales, frutas, harinas, grasas y proteína) y de 3 a 6 tiempos de comida. El sistema sugiere solo los alimentos que caben en lo que falta, permite sustituir un alimento por otro equivalente y guarda cada menú en un archivo binario para recuperarlo y compararlo después.

## Requisitos

- JDK 17 o superior.
- Opcional: Maven, o un IDE como IntelliJ IDEA, NetBeans o VS Code con la extensión de Java.

## Estructura del proyecto

```
proyectopoo2/
├── datos/
│   └── CatalogoNutricionalXX.txt   catálogo que se carga al iniciar
├── menus/                          menús guardados (.bin)
├── pom.xml
└── src/main/java/
    ├── com/example/Main.java       punto de entrada y menú principal
    ├── vista/                      lectura de datos y presentación en consola
    ├── control/                    controladores del catálogo y del menú
    ├── modelo/                     alimentos, catálogo y menú del día
    │   └── simples/                las 6 familias de alimentos simples
    ├── persistencia/               interfaces y archivos .txt / .bin
    └── excepciones/                excepciones propias del proyecto
```

El proyecto sigue el patrón Modelo-Vista-Controlador. Las vistas solo leen y muestran datos, los controladores coordinan las operaciones y el modelo contiene las reglas. Los controladores dependen de las interfaces `RepositorioCatalogo` y `RepositorioMenu`, no de los archivos concretos.

## Cómo ejecutar

> **Importante:** el programa busca `datos/` y `menus/` en la carpeta desde la que se ejecuta. Siempre hay que ejecutarlo desde la carpeta raíz del proyecto (la que contiene `pom.xml`).

### Desde un IDE

1. Abrir la carpeta `proyectopoo2` como proyecto (en IntelliJ y NetBeans se reconoce como proyecto Maven).
2. Verificar que el directorio de trabajo (*working directory*) de la configuración de ejecución sea la carpeta raíz del proyecto.
3. Ejecutar la clase `com.example.Main`.

### Desde la terminal, con `javac`

En Windows (PowerShell):

```powershell
javac -encoding UTF-8 -d out (Get-ChildItem -Recurse src\main\java -Filter *.java).FullName
java -cp out com.example.Main
```

En Linux o macOS:

```bash
javac -encoding UTF-8 -d out $(find src/main/java -name "*.java")
java -cp out com.example.Main
```

### Desde la terminal, con Maven

```bash
mvn compile
java -cp target/classes com.example.Main
```

Si las tildes se ven como `?` en la consola de Windows, ejecutar `chcp 65001` antes de iniciar el programa.

## Uso

Al iniciar, el programa carga el catálogo y muestra el menú principal:

```
1) Catalogo
2) Menu del dia
3) Ver un diseno guardado
4) Comparar dos disenos
0) Salir
```

**1) Catálogo**

- Buscar alimentos por parte del nombre (sin distinguir mayúsculas).
- Buscar un alimento por su código.
- Listar una familia ordenada por nombre.
- Eliminar un alimento por su código.
- Exportar el catálogo al mismo archivo `.txt`, con la misma estructura.

**2) Menú del día**

1. Se pide el día de la semana (L, K, M, J, V, S o D), la fecha `DD/MM/YYYY`, el presupuesto de kcal, la meta de porciones de cada grupo simple y los tiempos de comida (de 3 a 6).
2. *Agregar alimento:* se elige un tiempo de comida y una cantidad de porciones, y el sistema muestra solo los alimentos que no se pasan del presupuesto ni de ninguna meta pendiente.
3. *Sustituir alimento:* se reemplaza un alimento por otro del catálogo en el mismo tiempo de comida. El cambio se rechaza, explicando el motivo, si las equivalencias no son iguales o si el nuevo total se pasa del presupuesto.
4. *Guardar menú:* guarda el diseño en la carpeta `menus/`.

Después de cada cambio se muestra el resumen: alimentos por tiempo de comida, kcal acumuladas y restantes, y meta, porciones aportadas y pendientes de cada grupo.

**3) Ver un diseño guardado** y **4) Comparar dos diseños**

Muestran un menú recuperado de `menus/` o comparan dos menús lado a lado. Se puede elegir el diseño por su número en la lista o escribir su nombre.

## Archivos de datos

### Catálogo (`datos/CatalogoNutricionalXX.txt`)

Archivo de texto con un alimento por línea y los campos separados por `|`. La primera línea es el encabezado:

```
codigo|familia|nombre|porcion_recomendada|kcal_por_porcion|nivel_glicemico_familia|gluten_o_derivados|alto_en_fibra|alto_en_sodio|alto_en_antioxidantes|equivalencias
```

Las equivalencias solo aplican a compuestos y a algunas bebidas o suplementos, con el formato `GRUPO=porciones,GRUPO=porciones` (por ejemplo `HARINAS=1,PROTEINA=1`). La familia de cada línea determina qué subclase de `Alimento` se crea al cargar el archivo.

### Menús guardados (`menus/*.bin`)

Cada menú se guarda en un archivo binario cuyo nombre es la letra del día seguida de la fecha. El enunciado propone el formato `LNN/NN/NNNN.bin`, pero los sistemas operativos no permiten `/` en un nombre de archivo, así que se reemplaza por `-`. Por ejemplo, el menú del lunes 08/12/2026 se guarda como `L08-12-2026.bin`. Si ya existe un diseño con el mismo día y fecha, se sobrescribe.

Letras de los días: L = lunes, K = martes, M = miércoles, J = jueves, V = viernes, S = sábado, D = domingo.

## Decisiones de diseño

- **Operación de mantenimiento:** de las opciones de RF-02 se implementó *eliminar por código* (RF-02.05).
- **Jerarquía de alimentos:** `Alimento` es abstracta y declara `calcularEquivalencias(cantidad)`. `AlimentoSimple` lo resuelve una vez para las 6 familias simples (cada porción aporta una porción a su propio grupo). `Compuesto` y `BebidaOSuplemento` usan sus equivalencias. `Libre` no aporta a ningún grupo.
- **Sustitución:** dos alimentos se consideran equivalentes si aportan exactamente las mismas porciones a los mismos grupos y tienen al menos una equivalencia. Por eso los alimentos libres y las bebidas sin equivalencias no se pueden sustituir.
- **Manejo de errores:** los datos inválidos lanzan `DatoInvalidoException`, los problemas de archivos lanzan `ErrorArchivoException` y una sustitución rechazada lanza `ErrorSustitucionException`. Si un archivo no se puede leer, se informa el error sin borrarlo.

## Problemas comunes

| Mensaje | Causa y solución |
|---|---|
| `No se encontro el catalogo en "datos/CatalogoNutricionalXX.txt"` | El programa no se está ejecutando desde la carpeta raíz del proyecto. Cambiar el directorio de trabajo a esa carpeta. |
| `El catalogo tiene un error y no se cargo` | Una línea del `.txt` no respeta el formato. El mensaje indica el número de línea. |
| Tildes como `?` | La consola no está en UTF-8. En Windows, ejecutar `chcp 65001`. |