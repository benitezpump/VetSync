# Comandos
- Probar y verificar: `.\mvnw.cmd verify`
- Arrancar: `.\mvnw.cmd spring-boot:run`

# Arquitectura
- `com.vetsync.citas`: `CitaController` delega agenda y consultas; los servicios usan `AppointmentRepository` para persistir y consultar citas.
- `AgendaService` valida traslapes, guarda la cita y avisa mediante `Notificador`.
- `com.vetsync.mascotas`: `MascotaController` delega registro y búsqueda a `MascotaService`, que usa `PetRepository`.
- `com.vetsync.notificaciones`: `NotificadorLog` implementa `Notificador` y registra los avisos enviados por citas.
- Los repositorios JPA acceden a las entidades persistidas.

# Reglas
- Aplicar TDD: escribir una prueba que falle antes de implementar el cambio.
- No modificar pruebas para hacer que pasen.
- Ejecutar `.\mvnw.cmd verify` antes de terminar.
- No agregar dependencias sin preguntar.
- Agregar Javadoc a los elementos públicos.
