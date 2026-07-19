## GUIA PARA LAS PRÁCTICAS DE LABORATORIO, TALLER O CAMPO

## Departamento de Ciencias de la Computación.

| DEPARTAMENTO: | DEPARTAMENTO DE CIENCIAS DE LA | CARRERA: | INGENIERIA EN TECNOLOGIAS DE INFORMACIÓN |   |   |
| --- | --- | --- | --- | --- | --- |
|   | COMPUTACIÓN-SD |   |   |   |   |
| ASIGNATURA: | PROGRAMACIÓN AVANZADA | PERÍODO | 202650 | NIVEL: | 7 |
|   |   | LECTIVO: |   |   |   |
| DOCENTE: | JOHN JAVIER CRUZ GARZÓN | NRC: | 29547 | PRÁCTICA N°: | 6 |
| LABORATORIO DONDE SE DESARROLLARÁ LA PRÁCTICA |   | LAB LA 103 |   |   |   |

TEMA DE LA

TDD en Servicios REST y CI/CD: ciclo Red-Green-Refactor aplicado a un endpoint, con flujo colaborativo en Git e integración continua

PRÁCTICA:

## INTRODUCCIÓN:

En el Laboratorio 1 escribiste pruebas después de tener el código (repositorio y controlador ya existían). En esta práctica se invierte el orden: aplicarás Test-Driven Development (TDD) para construir un nuevo endpoint REST siguiendo el ciclo Red, Green, Refactor, tal como se revisó en la lectura de la Unidad 3.

Además, la práctica simula un entorno de desarrollo colaborativo: usarás ramas de Git para aislar tu trabajo y configurarás un pipeline de integración continua (CI) que ejecute automáticamente la batería de pruebas cada vez que se suba código, cerrando el ciclo entre TDD, control de versiones y CI/CD.

## OBJETIVOS:

Objetivo general: Construir un nuevo endpoint REST aplicando el ciclo TDD (Red–Green–Refactor), integrado con un flujo de trabajo colaborativo en Git y validado mediante un pipeline de CI/CD.

## Objetivos específicos:

- Crear una rama de trabajo (feature branch) para aislar el desarrollo del nuevo endpoint.

- Aplicar el ciclo Red,Green, Refactor a nivel de servicio (PedidoService) y a nivel de integración end to end (PedidoController) para un endpoint de creación de pedidos.

- Configurar un pipeline de CI/CD (GitHub Actions) que ejecute automáticamente mvn test en cada push.

- Verificar que el pipeline se ejecute en verde antes de fusionar (merge) la rama de trabajo.

## MATERIALES:

## REACTIVOS:

Dejar en blanco / No aplica

INSUMOS:

Dejar en blanco / No aplica

## EQUIPOS:

- Computadora de escritorio o laptop.

- Acceso a Internet (opcional, para consulta de documentación del lenguaje).

- Guía de laboratorio.

- Entorno de Desarrollo Integrado

## MUESTRA:

Dejar en blanco / No aplica

## INSTRUCCIONES:

- Trabajo individual. Tiempo estimado: 60 minutos en laboratorio.

- Parte del proyecto Spring Boot del Laboratorio 1, con las clases Pedido, PedidoRepository, PedidoService y PedidoController ya existentes.

- Sigue estrictamente el orden RED  GREEN  REFACTOR en cada actividad. No escribas código de producción antes de tener una prueba que falle por su ausencia.


## GUIA PARA LAS PRÁCTICAS DE LABORATORIO, TALLER O CAMPO

- Haz un commit al finalizar cada fase del ciclo (RED, GREEN, REFACTOR), con un mensaje que identifique la fase, por ejemplo: red: test para crear pedido / green: implementa creación de pedido / refactor: extrae validación.

- Al finalizar, guarda evidencia (capturas de pantalla) de los tests en verde y de la ejecución exitosa del pipeline de CI/CD.

## Departamento de Ciencias de la Computación.

## ACTIVIDADES POR DESARROLLAR:

## Actividad 1. Flujo de trabajo colaborativo en Git

Crea una rama de trabajo a partir de main para aislar el desarrollo del nuevo endpoint:

git checkout main

git pull origin main

git checkout -b feature/crear-pedido-tdd

## Actividad 2. TDD a nivel de servicio — crear un Pedido

RED: agrega este test a PedidoServiceTest y confirma que falla (el método crearPedido() todavía no existe):

```
@ExtendWith(MockitoExtension.class)
class PedidoServiceTest {
@Mock
private PedidoRepository pedidoRepository;
@InjectMocks
private PedidoService pedidoService;
@Test
void should_save_new_pedido_with_valid_data() {
// Arrange
Pedido nuevo = new Pedido("Luis", 40.0, "PENDIENTE");
given(pedidoRepository.save(any(Pedido.class))).willReturn(nuevo);
// Act
Pedido resultado = pedidoService.crearPedido(nuevo);
// Assert
assertThat(resultado.getCliente()).isEqualTo("Luis");
verify(pedidoRepository).save(nuevo);
}
}
```

GREEN: agrega el método mínimo necesario en PedidoService para que el test pase:

public Pedido crearPedido(Pedido pedido) {

return pedidoRepository.save(pedido);

}

REFACTOR: si el constructor de Pedido ya valida el estado (Actividad de práctica anterior), confirma que sigue funcionando igual. Haz commit de cada fase por separado.

Código de documento: VDC-GUI-2024-V2-015

Código de proceso: GDOC-ATAD-9-4-1


## GUIA PARA LAS PRÁCTICAS DE LABORATORIO, TALLER O CAMPO

## Departamento de Ciencias de la Computación.

## Actividad 3. TDD a nivel de integración — endpoint POST /api/pedidos

RED: agrega este test a PedidoRestServiceTest (@SpringBootTest, RANDOM_PORT) y confirma que falla (el endpoint todavía no existe):

```
@Test
void should_create_pedido_end_to_end() {
// Arrange
Pedido nuevo = new Pedido("Sofía", 60.0, "PENDIENTE");
// Act
ResponseEntity<Pedido> response = restTemplate.postForEntity(
"/api/pedidos", nuevo, Pedido.class);
// Assert
assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
assertThat(response.getBody().getCliente()).isEqualTo("Sofía");
}
```

GREEN: agrega el endpoint mínimo necesario en PedidoController:

## @PostMapping

```
public ResponseEntity<Pedido> crear(@RequestBody Pedido pedido) {
Pedido creado = pedidoService.crearPedido(pedido);
return ResponseEntity.status(HttpStatus.CREATED).body(creado);
}
```

REFACTOR: revisa si hace falta validar el cuerpo de la petición (@Valid) o manejar errores. Ejecuta ambos tests (servicio e integración) y confirma que siguen en verde antes de continuar.

## Actividad 4. Pipeline de integración continua (CI/CD)

Crea el archivo .github/workflows/ci.yml en la raíz del proyecto:

```
name: CI - Pruebas Unitarias y de Integracion
on:
push:
branches: [ main, 'feature/**' ]
pull_request:
branches: [ main ]
jobs:
test:
runs-on: ubuntu-latest
steps:
- uses: actions/checkout@v4
- name: Configurar JDK 17
uses: actions/setup-java@v4
with:
distribution: 'temurin'
java-version: '17'
- name: Ejecutar pruebas
run: mvn -B test
```


## GUIA PARA LAS PRÁCTICAS DE LABORATORIO, TALLER O CAMPO

Sube tus cambios a la rama remota y verifica en la pestaña Actions de GitHub que el pipeline se ejecute y termine en verde:

git add . git commit -m "ci: agrega pipeline de integracion continua"

git push origin feature/crear-pedido-tdd

## Departamento de Ciencias de la Computación.

## Actividad 5. Simular colaboración: Pull Request

- Abre un Pull Request de feature/crear-pedido-tdd hacia main en GitHub.

- En la descripción del PR, enumera los commits RED / GREEN / REFACTOR realizados y adjunta la captura del pipeline en verde.

- No fusiones (merge) el PR hasta confirmar que el checkpoint verbal fue realizado con el docente.

## RESULTADOS OBTENIDOS:

El estudiante adjunta aquí las capturas de pantalla de la ejecución exitosa (en verde) de PedidoRepositoryTest y PedidoControllerTest, junto con el enlace al repositorio Git de la práctica.

## CONCLUSIONES:

A completar por el estudiante: al menos una conclusión sobre cómo el orden RED, GREEN, REFACTOR cambió la forma de diseñar el endpoint, comparado con escribir primero el código.

## RECOMENDACIONES:

A completar por el estudiante

## FIRMAS

F:

F:

F:

Ing. John Javier Cruz, Mgtr.

Ing. Kevin Chuquitarco, Mgtr. COORD. DE ÁREA DE CONOCIMIENTO

Ing. Javier Cevallos,Mgtr.

DOCENTE

JEFE DE LABORATORIO

Código de documento: VDC-GUI-2024-V2-015

Código de proceso: GDOC-ATAD-9-4-1
