# Propuesta de arquitectura para VetSync

## Alcance y supuestos confirmados

- Monolito modular Spring Boot con Maven y Java 25; PostgreSQL en Supabase y H2 para pruebas.
- Tres módulos: `petowner`, `appointments` y `notifications`. Solo sus contratos públicos (`api`) cruzan límites de módulo.
- Una mascota tiene exactamente un dueño; un dueño puede tener varias mascotas.
- La anticipación del recordatorio tiene un valor inicial (por ejemplo, 24 horas) configurable en la aplicación, no por cita.
- El aviso se simula escribiendo en el log. El módulo de notificaciones puede guardar un registro de despacho para evitar duplicados.
- No crear ni modificar código todavía.

## Esquema relacional propuesto

Usar UUID como clave primaria, `timestamptz` para instantes y nombres de tablas en `snake_case`.

### Módulo `petowner`

- `owners`
  - `id UUID PRIMARY KEY`
  - `full_name VARCHAR NOT NULL`
  - `email VARCHAR NOT NULL UNIQUE`
  - `phone VARCHAR NULL`
  - `created_at TIMESTAMPTZ NOT NULL`
- `pets`
  - `id UUID PRIMARY KEY`
  - `owner_id UUID NOT NULL REFERENCES owners(id)`
  - `name VARCHAR NOT NULL`
  - `species VARCHAR NOT NULL`
  - `breed VARCHAR NULL`
  - `birth_date DATE NULL`
  - `active BOOLEAN NOT NULL`
  - `created_at TIMESTAMPTZ NOT NULL`
  - Índice por `owner_id`.
- `medical_records`
  - `id UUID PRIMARY KEY`
  - `pet_id UUID NOT NULL REFERENCES pets(id)`
  - `occurred_at TIMESTAMPTZ NOT NULL`
  - `record_type VARCHAR NOT NULL`
  - `summary TEXT NOT NULL`
  - `diagnosis TEXT NULL`
  - `treatment TEXT NULL`
  - `created_at TIMESTAMPTZ NOT NULL`
  - Índice por (`pet_id`, `occurred_at`).

### Módulo `appointments`

- `veterinarians`
  - `id UUID PRIMARY KEY`
  - `full_name VARCHAR NOT NULL`
  - `active BOOLEAN NOT NULL`
- `appointments`
  - `id UUID PRIMARY KEY`
  - `pet_id UUID NOT NULL` — identificador externo del módulo `petowner`; validado por su API pública, sin FK entre módulos.
  - `veterinarian_id UUID NOT NULL REFERENCES veterinarians(id)`
  - `starts_at TIMESTAMPTZ NOT NULL`
  - `ends_at TIMESTAMPTZ NOT NULL`
  - `status VARCHAR NOT NULL` — por ejemplo, `SCHEDULED`, `CONFIRMED`, `CANCELLED`, `COMPLETED`.
  - `reason TEXT NULL`
  - `created_at TIMESTAMPTZ NOT NULL`
  - `updated_at TIMESTAMPTZ NOT NULL`
  - `CHECK (ends_at > starts_at)` e índice por (`veterinarian_id`, `starts_at`); índice por (`pet_id`, `starts_at`).
  - En PostgreSQL, una restricción de exclusión GiST sobre veterinario y rango `[starts_at, ends_at)`, parcial para citas no canceladas, impide solapamientos incluso con solicitudes concurrentes. Requiere `btree_gist`. Los intervalos semiabiertos permiten citas consecutivas.

### Módulo `notifications`

- `notification_deliveries`
  - `id UUID PRIMARY KEY`
  - `appointment_id UUID NOT NULL` — referencia lógica externa, sin FK entre módulos.
  - `notification_type VARCHAR NOT NULL`
  - `status VARCHAR NOT NULL`
  - `delivered_at TIMESTAMPTZ NULL`
  - `created_at TIMESTAMPTZ NOT NULL`
  - `UNIQUE (appointment_id, notification_type)` para evitar registrar repetidamente el mismo recordatorio. Se registra el intento y se escribe el aviso simulado en el log.

El umbral de anticipación vive en configuración de la aplicación. No se necesita una tabla de configuración ni almacenar entidades de otro módulo. El contrato de consulta de citas expone candidatos próximos y DTOs, nunca entidades JPA.

## Estructura de paquetes

```text
com.vetsync
├── VetSyncApplication.java
├── petowner
│   ├── api                 # contratos públicos, DTOs y consultas expuestas
│   ├── application        # casos de uso: registrar dueño/mascota, historial
│   ├── domain             # Owner, Pet, MedicalRecord y reglas
│   ├── infrastructure
│   │   └── persistence    # entidades/repositorios/adaptadores propios
│   └── web                # controladores y DTOs HTTP
├── appointments
│   ├── api                 # contratos públicos; validación y consulta de próximos
│   ├── application        # agendar, cancelar y buscar citas próximas
│   ├── domain             # Appointment, intervalo y política de agenda
│   ├── infrastructure
│   │   └── persistence    # persistencia y migración de restricción PostgreSQL
│   └── web
├── notifications
│   ├── api                 # solo si otros módulos necesitan invocarlo
│   ├── application        # proceso de recordatorios y coordinación
│   ├── domain             # Reminder y reglas de despacho
│   └── infrastructure
│       ├── logging        # adaptador que simula el correo mediante log
│       └── persistence    # registro/idempotencia de despachos
└── shared                 # solo primitivas realmente transversales; sin entidades de dominio
```

Los paquetes `api` son la única superficie importable entre módulos. `appointments` depende de `petowner.api` para validar la mascota; `notifications` depende de `appointments.api` para consultar los candidatos al recordatorio. El programador periódico pertenece a `notifications`, y cada módulo posee sus tablas, migraciones y adaptadores.

## Justificación y decisiones

- **SRP:** casos de uso, reglas de dominio, transporte HTTP y persistencia están separados; cada módulo tiene una responsabilidad de negocio.
- **OCP:** se pueden añadir canales de aviso sustituyendo/adicionando adaptadores sin alterar el caso de uso de recordatorios.
- **LSP/ISP:** contratos públicos pequeños y específicos (validar mascota o consultar citas próximas), sin exponer repositorios ni modelos internos.
- **DIP:** aplicaciones dependen de interfaces; adaptadores Spring/JPA, HTTP y logging las implementan.
- Los IDs entre módulos son referencias lógicas y se validan por API pública. Evitar FK y navegación ORM entre módulos protege la propiedad de datos y reduce acoplamiento; las FKs dentro de cada módulo conservan integridad local.
- La exclusión de intervalos de PostgreSQL es necesaria para garantizar ausencia de choques bajo concurrencia. H2 sirve para pruebas unitarias/de aplicación y de persistencia portable, pero no demuestra esa restricción específica; validar el DDL y concurrencia con una prueba de integración PostgreSQL cuando sea posible.
- TDD: comenzar con pruebas de reglas de dominio y casos de uso, luego adaptadores con H2; añadir prueba específica PostgreSQL para la exclusión de rangos.

## Escalado

Separaría primero `notifications`: es un consumidor de lecturas con efectos laterales y ejecución periódica, por lo que puede convertirse en worker independiente y escalar sin extraer el flujo transaccional de agenda. Mantendría su comunicación mediante contrato público/eventos y sin acceso directo a la base de citas. Si el cuello de botella fuera la contención al reservar, entonces evaluaría extraer `appointments`.

## Secuencia de trabajo

1. Cerrar el modelo relacional y las reglas de integridad, incluidas las fronteras de datos.
2. Definir los contratos públicos y el árbol de paquetes de los tres módulos.
3. Documentar la estrategia TDD, las responsabilidades SOLID y el candidato de extracción.
