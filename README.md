# Sistema de Cajero Automático

Simulación de un cajero automático desarrollada en Java con JavaFX, arquitectura MVC y base de datos PostgreSQL.

---

## ¿Qué hace la aplicación?

Simula las operaciones de un cajero automático real:

- El cliente se autentica con su **número de cuenta** (7 dígitos) y **PIN** (cifrado con SHA-256)
- Puede consultar saldo, retirar, depositar y transferir dinero
- Tiene un historial de movimientos con resumen gráfico
- El administrador tiene un panel separado para gestionar clientes

---

## Tecnologías

- Java 21
- JavaFX 21.0.3
- PostgreSQL
- Maven
- JDBC

---

## Herramientas

- JDK 21
- Maven
- PostgreSQL
- IntelliJ IDEA

---

## Configuración de la base de datos

**1. Crear la base de datos:**
```sql
CREATE DATABASE cajero;
```

**2. Ejecutar el script SQL** ubicado en `src/main/resources/db/cajero.sql` desde pgAdmin o terminal:
```bash
psql -U postgres -d cajero -f src/main/resources/db/cajero.sql
```

**3. Verificar la conexión** en:
```
src/main/java/.../Model/DAO/Util/MySQL_Conexion.java
```
Cambiar si es necesario:
```java
private static final String URL = "jdbc:postgresql://localhost:5432/cajero";
private static final String USUARIO = "postgres";
private static final String PASSWORD = "tu_contraseña";
```

---

## Cómo ejecutar

Desde IntelliJ: abrir el proyecto y ejecutar `Launcher.java`

---

## Credenciales de prueba

| Tipo | Número de cuenta | PIN |
|---|---|---|
| Cliente | Ver consola al ejecutar SQL | 1234 |
| Cliente | Ver consola al ejecutar SQL | 5678 |
| Admin | usuario: `admin` | ADMIN_2025 |

> El número de cuenta se genera aleatoriamente al insertar. Ejecuta `SELECT id, numero_cuenta, nombre FROM clientes;` para verlo.

---

## Flujo de la aplicación

```
Login
 ├── Usuario normal: número de cuenta + PIN
 │    └── Menú principal
 │         ├── Consultar saldo
 │         ├── Retirar dinero
 │         ├── Depositar dinero
 │         ├── Transferir dinero
 │         ├── Mis movimientos
 │         └── Cerrar sesión
 │
 ├── Administrador: usuario + contraseña
 │    └── Panel admin
 │         ├── Ver todos los clientes
 │         ├── Crear cliente
 │         ├── Editar cliente
 │         ├── Modificar saldo
 │         └── Eliminar cliente
 │
 ├── Crear nueva cuenta
 └── Recuperar número de cuenta
```

---

## Patrones de diseño implementados

### 1. Singleton
**¿Qué es?** Garantiza que una clase tenga una sola instancia en toda la aplicación.

**¿Para qué sirve aquí?**
- Evita abrir múltiples conexiones a la base de datos
- Mantiene los datos del usuario activo disponibles en toda la sesión

**¿Dónde está?**
| Clase | Propósito |
|---|---|
| `Model/Singleton/SesionUsuario.java` | Sesión activa del cliente |
| `Model/Singleton/SesionAdmin.java` | Sesión activa del administrador |
| `Model/Singleton/SeguridadUtil.java` | Encriptación SHA-256 |
| `Model/DAO/Util/MySQL_Conexion.java` | Conexión única a PostgreSQL |

**Cómo se usa en código:**
```java
// En vez de new SesionUsuario(), siempre:
SesionUsuario.getInstancia().getClienteActual();
```

---

### 2. DAO (Data Access Object)
**¿Qué es?** Separa la lógica de acceso a datos del resto de la aplicación.

**¿Para qué sirve aquí?**
- Los controllers nunca escriben SQL directamente
- Si se cambia la base de datos, solo se modifica el DAO, no los controllers

**¿Dónde está?**
| Clase | Propósito |
|---|---|
| `Model/DAO/ClienteDAO.java` | Interfaz de operaciones de cliente |
| `Model/DAO/TransaccionDAO.java` | Interfaz del historial |
| `Model/DAO/SesionDAO.java` | Interfaz de sesiones |
| `Model/DAO/Implementacion/ClienteDAO_Impl.java` | SQL real de clientes |
| `Model/DAO/Implementacion/TransaccionDAO_Impl.java` | SQL real de transacciones |

**Cómo se usa en código:**
```java
// El controller pide datos sin saber cómo se obtienen
clienteDAO.buscarPorNumeroCuenta("2641300", pinCifrado);
clienteDAO.actualizarSaldo(pin, nuevoSaldo);
```

---

### 3. Factory Method
**¿Qué es?** Centraliza la creación de objetos en un solo lugar.

**¿Para qué sirve aquí?**
- El controller no sabe qué estrategia crear — solo le dice el tipo
- Agregar una nueva operación solo requiere agregar un caso en el Factory

**¿Dónde está?**
```
Model/Factory/TransaccionFactory.java
```

**Cómo se usa en código:**
```java
// El controller solo dice qué tipo de operación quiere
StrategyTransaccion estrategia = TransaccionFactory.crearEstrategia(
    "RETIRO", 500.0, null, clienteDAO, transaccionDAO
);
estrategia.ejecutar(cliente);
```

---

### 4. Strategy
**¿Qué es?** Encapsula comportamientos intercambiables en clases separadas.

**¿Para qué sirve aquí?**
- Cada operación bancaria tiene su propia lógica y validaciones
- El controller ejecuta `estrategia.ejecutar()` sin importar cuál es

**¿Dónde está?**
| Clase | Operación |
|---|---|
| `Model/Strategy/StrategyConsultarSaldo.java` | Consulta de saldo |
| `Model/Strategy/StrategyRetiro.java` | Retiro con límite diario |
| `Model/Strategy/StrategyDepositar.java` | Depósito |
| `Model/Strategy/StrategyTransferencia.java` | Transferencia atómica |

**Cómo se usa en código:**
```java
// Misma llamada para cualquier operación
estrategia.ejecutar(cliente);
resultadoLabel.setText(estrategia.getResultado());
```

---

## Programación genérica

**¿Qué es?** Permite escribir código que funciona con cualquier tipo de dato sin repetirlo.

**¿Dónde está?**
```
Model/DAO/GenericDAO.java
```

**¿Para qué sirve aquí?**

Sin genéricos, cada DAO tendría que repetir los mismos métodos:
```java
ClienteDAO    → ModeloCliente  buscarPorId(String id)
TransaccionDAO → ModeloTransaccion buscarPorId(Integer id)
```

Con genéricos, un solo contrato para todos:
```java
public interface GenericDAO<T, ID> {
    T buscarPorId(ID id);
    List<T> obtenerTodos();
}

// Cada DAO especifica sus tipos:
ClienteDAO     extends GenericDAO<ModeloCliente,     String>
TransaccionDAO extends GenericDAO<ModeloTransaccion, Integer>
```

---

## Excepciones personalizadas

Cada error de transacción tiene su propia excepción en `Model/Exception/`:

| Excepción | Cuándo se lanza |
|---|---|
| `MontoInvalidoException` | Monto cero o negativo |
| `FondosInsuficientesException` | Saldo menor al monto solicitado |
| `LimiteDiarioExcedidoException` | Retiros del día superan $5,000 |
| `CuentaNoEncontradaException` | Cuenta destino no existe o transferencia a sí mismo |

---

## Arquitectura MVC

```
Model/          → Datos, lógica de negocio, acceso a BD
  DAO/          → Interfaces e implementaciones de base de datos
  Exception/    → Excepciones personalizadas
  Factory/      → Creación de estrategias
  Singleton/    → Instancias únicas de sesión y utilidades
  Strategy/     → Lógica de cada operación bancaria

Controller/     → Manejo de eventos, validaciones, navegación
  Util/         → SceneManager (navegación con CSS persistente)

resources/      → Vistas FXML, estilos CSS, SQL
  *.fxml        → Una vista por pantalla
  styles.css    → Estilos globales
  db/cajero.sql → Esquema e inserciones iniciales
```

---

## Estructura de archivos

```
src/
├── main/
│   ├── java/.../
│   │   ├── Controller/
│   │   │   ├── AdminClienteController.java
│   │   │   ├── AdminController.java
│   │   │   ├── HistorialController.java
│   │   │   ├── LoginController.java
│   │   │   ├── MenuController.java
│   │   │   ├── RecuperarController.java
│   │   │   ├── RegistroController.java
│   │   │   ├── TransaccionController.java
│   │   │   └── Util/SceneManager.java
│   │   ├── Model/
│   │   │   ├── DAO/
│   │   │   │   ├── Implementacion/
│   │   │   │   └── Util/MySQL_Conexion.java
│   │   │   ├── Exception/
│   │   │   ├── Factory/
│   │   │   ├── Singleton/
│   │   │   └── Strategy/
│   │   ├── Launcher.java
│   │   └── MainApp.java
│   └── resources/.../
│       ├── *.fxml
│       ├── styles.css
│       └── db/cajero.sql
└── test/
```
