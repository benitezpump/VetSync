---
name: nuevo-modulo
description: Se usa para crear un modulo nuevo de VetSync.
---

# Nuevo modulo

1. Crea el paquete `com.vetsync.<modulo>` con su `package-info.java`.
2. Define una interfaz publica documentada con Javadoc; los otros modulos solo usaran esa interfaz.
3. Escribe una primera prueba que falle antes de implementar el comportamiento.
4. Implementa el comportamiento necesario para que la prueba pase.
5. Ejecuta `.\mvnw.cmd verify`.
