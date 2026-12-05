# Kata 3 - Cliente HTTP y serialización JSON

Ingeniería de Software II - Universidad de Las Palmas de Gran Canaria (ULPGC).

## Objetivo

El objetivo de esta kata es consumir un servicio web mediante HttpClient de Java, deserializar la respuesta JSON utilizando Gson, transformar los datos obtenidos y almacenar el resultado en un fichero JSON con codificación UTF-8.

## Tecnologías utilizadas

- Java 26.
- Maven.
- Gson 2.14.0.
- Java HttpClient.
- IntelliJ IDEA.
- Python 3 para el servidor local de pruebas.
- Git y GitHub.

## Arquitectura

El proyecto sigue una arquitectura basada en puertos y adaptadores, separando las responsabilidades del dominio, la transformación de datos y la infraestructura.

| Clase | Responsabilidad |
|---|---|
| `User` | Representación de un usuario. |
| `Gender` | Enumeración de los géneros. |
| `UserSummary` | Representación del resultado transformado. |
| `UserDto` | Representación de los datos externos de un usuario. |
| `ResponseDto` | Representación de la respuesta JSON del servicio. |
| `UserReader` | Puerto de lectura de usuarios. |
| `UserWriter` | Puerto de escritura del resultado. |
| `JsonRandomUserReader` | Comunicación HTTP y deserialización. |
| `UserTransformer` | Filtrado de usuarios y cálculo del total. |
| `FileUserWriter` | Serialización y escritura del fichero JSON. |
| `Main` | Coordinación de los componentes de la aplicación. |

## Compilación

Para compilar el proyecto es necesario disponer de Java 26 y Maven.

```bash
mvn clean compile
```

## Ejecución

Se puede ejecutar directamente la clase `Main` desde IntelliJ IDEA o mediante el siguiente comando:

```bash
mvn compile exec:java -Dexec.mainClass=software.ulpgc.katas.Main
```

La aplicación admite dos argumentos opcionales:

- URL del servicio web.
- Ruta del fichero JSON de salida.

Por defecto, el resultado se almacena en `users.json`.

## Servicio web

Se utiliza la API pública Random User:

https://randomuser.me/api/?results=20&nat=us,gb

La respuesta contiene un objeto JSON con un array denominado `results`, del que se extraen los campos necesarios para construir los usuarios del dominio.

### Ejemplo de entrada

```json
{
  "results": [
    {
      "gender": "female",
      "name": {
        "first": "Ana",
        "last": "Ruiz"
      },
      "dob": {
        "age": 17
      }
    },
    {
      "gender": "male",
      "name": {
        "first": "John",
        "last": "Smith"
      },
      "dob": {
        "age": 45
      }
    }
  ]
}
```

### Resultado esperado

```json
{
  "names": [
    "John Smith"
  ],
  "total": 1
}
```

La transformación definitiva selecciona únicamente los usuarios mayores de edad, almacenando sus nombres y calculando el número total de usuarios seleccionados.

## Verificación

Para comprobar el funcionamiento con datos conocidos, se ha desarrollado un pequeño servidor HTTP local utilizando Python.

Desde la raíz del proyecto, ejecutar:

```bash
python3 fixtures/server.py
```

En otra terminal, ejecutar la aplicación utilizando el servidor local:

```bash
mvn compile exec:java -Dexec.mainClass=software.ulpgc.katas.Main -Dexec.args="http://127.0.0.1:8765/users users.json"
```

También se pueden introducir estos argumentos en la configuración de ejecución de IntelliJ IDEA.

### Pruebas realizadas

| Escenario | Resultado |
|---|---|
| `/users` | Cuatro usuarios recibidos y tres seleccionados. |
| `/error` | Error HTTP 503. |
| `/invalid` | Respuesta JSON inválida. |
| `/slow` | Tiempo de espera agotado. |
| Servidor detenido | Error de conexión. |

Para reproducir cada prueba, basta con modificar la URL utilizada como argumento de ejecución. Para comprobar el fallo de conexión, se debe detener previamente el servidor local.

### Resultado de la prueba con datos conocidos

```json
{
  "names": [
    "Lucía Martín",
    "John Smith",
    "Mary Brown"
  ],
  "total": 3
}
```

## Gestión de errores

La aplicación diferencia los errores HTTP, los fallos de conexión, los tiempos de espera agotados y las respuestas JSON inválidas.

Se comprueba el código de estado HTTP antes de deserializar la respuesta y se establece un tiempo de espera de cinco segundos.

## Proceso de desarrollo

El desarrollo se ha realizado de forma incremental mediante commits en la rama `develop`.

En la implementación inicial se seleccionaban todos los usuarios con una edad válida. Posteriormente, se modificó la transformación para seleccionar únicamente a los mayores de edad.

Se ha realizado esta variación sobre la implementación inicial, sin completar las tres reconstrucciones del cliente propuestas en el enunciado.

Finalmente, se ha integrado la solución en la rama `main`.

## Vídeo explicativo

https://www.youtube.com/watch?v=2aZJB8z-htA

## Autor

Pablo Santana González

Universidad de Las Palmas de Gran Canaria.