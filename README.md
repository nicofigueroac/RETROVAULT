# RetroVault

Sistema de gestión de inventario y ventas de videojuegos retro desarrollado en **Java (Maven)** y **JavaFX**, con persistencia en **Oracle Database** mediante arquitectura **DAO**.

## Características principales
- **Gestión de inventario retro:** Registro, edición, eliminación y control de ventas para formatos físicos (`JuegoCaset` y `JuegoCD`), con validación de copias disponibles, estado de venta y valores mínimos.
- **Interfaz personalizada:** Ventana `UNDECORATED` con barra superior propia, identidad visual de marca, logotipo y desplazamiento fluido.
- **Persistencia en Oracle:** Capa de acceso a datos (`MaterialDAO` / `MaterialDAOImpl`) con manejo de excepciones (`PersistenciaException`) y mapeo directo de columnas de la tabla `MATERIAL`.

## Stack tecnológico
- **Lenguaje y UI:** Java, JavaFX, FXML
- **Gestión de dependencias:** Apache Maven
- **Base de datos:** Oracle Database (`JDBC`)
- **Control de versiones:** Git / GitHub
<img width="307" height="185" alt="logo" src="https://github.com/user-attachments/assets/a089981c-0e4d-43e8-84e2-3ab206c93300" />
