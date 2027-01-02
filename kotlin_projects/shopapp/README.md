# ShopApp

- **Estudiante:** Victor Joel Pinargote Alvarez
- **Asignatura:** Programación IV
- **Repositorio:** https://github.com/VictorPinargote/Programacion_IV_Pinargote (carpeta `kotlin_projects/shopapp`)

Aplicación móvil de tienda para Android que consume la API ShopAPI. Los clientes ven el catálogo, arman su carrito, confirman pedidos y consultan su historial. El personal (staff) administra categorías, productos, pedidos y usuarios desde un panel propio. Usa un tema claro en todas las pantallas.

Tutorial de referencia: https://francisco-higuera.site/tutorials/shop-app-kotlin

## Tecnologías

- Kotlin 2.0.21, Jetpack Compose y Material 3
- Hilt para inyección de dependencias
- Retrofit, OkHttp y Gson para la API, con tokens JWT y renovación automática
- DataStore para guardar la sesión
- Navigation Compose y Coil
- JUnit 4 y kotlinx-coroutines-test para las pruebas unitarias

## Cómo ejecutarlo

Requisitos: Android Studio, JDK 21 y un emulador o teléfono con Android 8.0 (API 26) o superior.

1. Clonar el repositorio y abrir la carpeta `kotlin_projects/shopapp` en Android Studio:

   ```bash
   git clone https://github.com/VictorPinargote/Programacion_IV_Pinargote.git
   ```

2. En Settings > Build Tools > Gradle, elegir JDK 21 como Gradle JDK.
3. En `local.properties` (no se sube a Git) indicar la dirección de la API, terminada en `/api/`:

   ```properties
   API_BASE_URL=https://direccion-del-backend/api/
   ```

   Si no se indica, se usa `http://10.0.2.2:8000/api/`, que desde el emulador apunta a un backend en la misma computadora.
4. Sincronizar Gradle y ejecutar la configuración `app`.

Desde la terminal, dentro de `kotlin_projects/shopapp`: `./gradlew assembleDebug`

## Pruebas unitarias

```bash
./gradlew testDebugUnitTest
```

Son 24 pruebas y no necesitan emulador ni backend:

| Clase | Qué comprueba |
|---|---|
| `CartViewModelTest` | Cantidades, totales, límite de stock y confirmación del pedido |
| `TaxTest` | Cálculo y redondeo del IVA |
| `OrderStatusTest` | Estados del pedido que envía el backend |
| `ApiErrorTest` | Mensajes de error de la API, generales y por campo |
| `MappersTest` | Conversión de productos, pedidos y rutas de imágenes |
| `FormattersTest` | Precios, fechas en hora local y slug de categorías |

## Tema claro e identificación

El tema oscuro del tutorial se cambió por uno claro; los colores están en `theme/Color.kt`. El nombre completo del estudiante aparece en las pantallas principales mediante `StudentBanner`.

## Checkpoints

Los 13 módulos del tutorial están completados. Cada uno tiene su propia rama.

| Módulo | Contenido | Rama |
|---|---|---|
| 1 | Configuración, modelos y sistema de diseño | `FEATURE-2026-12-31-KOTLIN-SHOPAPP-M01-SETUP` |
| 2 | Capa de datos, sesión e interceptores | `FEATURE-2026-12-31-KOTLIN-SHOPAPP-M02-AUTH-INTERCEPTORES` |
| 3 | Inicio de sesión y registro | `FEATURE-2026-12-31-KOTLIN-SHOPAPP-M03-LOGIN-REGISTRO` |
| 4 | Navegación, inicio y catálogo | `FEATURE-2026-12-31-KOTLIN-SHOPAPP-M04-NAVEGACION` |
| 5 | Detalle de producto y carrito | `FEATURE-2026-12-31-KOTLIN-SHOPAPP-M05-CARRITO` |
| 6 | Pedidos y perfil | `FEATURE-2026-12-31-KOTLIN-SHOPAPP-M06-ORDENES` |
| 7 | Panel de administración | `FEATURE-2026-12-31-KOTLIN-SHOPAPP-M07-ADMINISTRACION` |
| 8 | Gestión de categorías | `FEATURE-2026-12-31-KOTLIN-SHOPAPP-M08-CRUD-CATEGORIAS` |
| 9 | Gestión de productos | `FEATURE-2026-12-31-KOTLIN-SHOPAPP-M09-CRUD-PRODUCTOS` |
| 10 | Gestión de pedidos | `FEATURE-2026-12-31-KOTLIN-SHOPAPP-M10-CRUD-PEDIDOS` |
| 11 | Gestión de usuarios | `FEATURE-2026-12-31-KOTLIN-SHOPAPP-M11-CRUD-USUARIOS` |
| 12 | Foto de producto y avatar | `FEATURE-2026-12-31-KOTLIN-SHOPAPP-M12-IMAGENES` |
| 13 | Recuperar contraseña y notificaciones | `FEATURE-2026-12-31-KOTLIN-SHOPAPP-M13-EMAILS` |

Ramas adicionales:

| Contenido | Rama |
|---|---|
| Corrección del cierre de sesión | `FIX-2026-12-31-KOTLIN-SHOPAPP-CIERRE-SESION` |
| Pruebas unitarias, límite de stock en el carrito y README | `FEATURE-2027-01-02-KOTLIN-SHOPAPP-PRUEBAS-UNITARIAS` |
