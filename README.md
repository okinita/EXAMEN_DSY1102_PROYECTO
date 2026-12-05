# ✦ Gestor de Comisiones

Aplicación de escritorio desarrollada en **JavaFX** y conectada a **PostgreSQL (Supabase)** para la gestión integral de comisiones de ilustración y animación, cartera de clientes, control financiero de abonos, versiones alternativas (*Alts*) y motor de tarifas configurables por artista.

---

##  Características Principales

###  Autenticación y Entorno Multiusuario
* **Registro e Inicio de Sesión Seguro:** Contraseñas encriptadas con **BCrypt**.
* **Aislamiento Total de Datos:** Cada usuario administra exclusivamente sus propios clientes, comisiones, tarifas y catálogos (`id_usuario`).
* **Inicialización Automática:** Al registrar una cuenta nueva, el sistema genera por defecto las reglas base de cálculo, categorías, formatos de archivo, tamaños de lienzo, métodos de pago y redes sociales.

###  Dashboard Analítico en Tiempo Real
* **Indicadores Clave (KPIs):** Visualización instantánea de comisiones activas, total recaudado (incluyendo propinas), saldo pendiente por cobrar y relación de clientes totales vs. VIP (`★`).
* **Agenda de Entregas Priorizadas:** Tabla ordenada automáticamente por fecha límite estimada más próxima (excluyendo pedidos terminados o anulados).
* **Distribución Visual:** Gráfico circular (`PieChart`) con leyenda personalizada que muestra el desglose de pedidos por estado.

###  Gestión Polimórfica de Comisiones
* **Soporte Especializado:** Diferenciación entre **Ilustraciones** (resolución en DPI) y **Animaciones** (duración en segundos, FPS, *Loop* y *Clean-Up*).
* **Motor de Cálculo Dinámico:** Cálculo automático de cotizaciones combinando tarifa base por tipo, recargo por personajes extra, multiplicadores y cargos fijos por acabado/clasificación, versiones *Alt* y descuento automático para clientes VIP.
* **Control de Flujo:** Cambio de estado directo desde la tabla principal con alerta de confirmación si se intenta marcar como *Terminado* un pedido con saldo pendiente.
* **Filtros Combinados:** Búsqueda en tiempo real por título/ID y filtrado simultáneo por cliente, estado y tipo de pedido.

###  Abonos, Versiones Alt y Referencias
* **Control de Pagos:** Registro de abonos parciales por método de pago, cálculo automático de saldo pendiente y soporte con confirmación para propinas o pagos superiores al total.
* **Seguimiento de Alts:** Lista interactiva de versiones alternativas con cambio rápido de estado (*Pendiente* / *✔ Terminado*) mediante doble clic.
* **Gestor de Referencias:** Almacenamiento de enlaces e ideas visuales con copia directa al portapapeles.

###  Cartera de Clientes y Redes Sociales
* Administración de clientes con soporte para múltiples cuentas de contacto (Twitter/X, Instagram, Discord, TikTok, Facebook), menú desplegable por fila para copiar usuarios al portapapeles, filtro VIP y conteo de comisiones históricas.

###  Arquitectura y Rendimiento
* **Connection Pooling:** Gestión eficiente de conexiones hacia Supabase mediante **HikariCP**.
* **Consultas Optimizadas:** Eliminación de consultas N+1 mediante agrupación en memoria e índices en llaves foráneas.
* **Interfaz Asíncrona (No Bloqueante):** Carga de datos en hilos secundarios (`JavaFX Task`) para garantizar transiciones instantáneas sin congelar la UI.

---

##  Stack Tecnológico

* **Lenguaje:** Java 17+
* **Interfaz Gráfica:** JavaFX (FXML + Scene Builder + CSS personalizado + BootstrapFX + tipografía incrustada)
* **Base de Datos:** PostgreSQL alojado en **Supabase**
* **Persistencia y Pool:** JDBC + **HikariCP**
* **Seguridad:** **jBCrypt**
* **Build Tool:** Maven

---

##  Estructura del Proyecto

```text
src/main/
├── java/com/commission/cl/commission/
│   ├── connection/             # Pool de conexiones HikariCP hacia PostgreSQL (Supabase)
│   ├── controller/             # Controladores JavaFX de vistas principales y modales
│   ├── dao/                    # Capa de acceso a datos (Consultas SQL y mapeo JDBC)
│   ├── login/                  # Autenticación (BCrypt), gestión de sesión y configuración inicial
│   ├── model/
│   │   ├── cliente/            # Entidades Cliente y ClienteRedSocial
│   │   ├── comision/           # Jerarquía polimórfica (Comision, Ilustracion, Animacion)
│   │   ├── detalle/            # Catálogos, opciones de tarifa, alts, referencias y reglas de precio
│   │   ├── enums/              # Estados del ciclo de vida de una comisión (EstadoComision)
│   │   ├── interfaces/         # Contratos de comportamiento (InterfaceAnimacion)
│   │   ├── pago/               # Gestión financiera (AbonoComm, MetodoPago)
│   │   └── record/             # Records auxiliares para transferencia de datos en hilos asíncronos
│   ├── Launcher.java           # Punto de entrada compatible con empaquetado JavaFX
│   ├── MainApp.java            # Inicialización de la aplicación JavaFX
│   └── SceneManager.java       # Gestor centralizado de escenas, subvistas, fuentes y estilos CSS
└── resources/com/commission/cl/commission/
    ├── fonts/                  # Tipografías personalizadas (.ttf)
    ├── *.fxml                  # Interfaces gráficas diseñadas en Scene Builder
    └── estilos.css             # Hoja de estilos global
```

---


## Capturas de Pantalla


```markdown
```
| Login | Dashboard |
| :---: | :---: |
| ![Login](docs/login.png) | ![Dashboard](docs/dashboard.png) |

| Gestión de Comisiones | Abonos |
| :---: | :---: |
| ![Comisiones](docs/comision1.png) | ![Abonos](docs/abonos.png) |

| Sección de Clientes | Añadir Cliente |
| :---: | :---: |
| ![Clientes](docs/cliente.png) |


| Sección de Configuración Categorias | Formatos y pagos  |
| :---: | :---: |
| ![Configuracion_1](docs/config1.png) | ![Configuracion_2](docs/config2.png) | 
```

