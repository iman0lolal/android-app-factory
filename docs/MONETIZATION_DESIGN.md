# Diseño de monetización — propuesta sin pagos

## Objetivo

Mantener las funciones de producto separadas de la tienda para poder probar acceso Premium en local y añadir una integración de tienda solo cuando haya una app piloto con valor Premium definido. Este documento no crea productos ni activa pagos.

## Contrato común propuesto

- `EntitlementState`: estado explícito (`unknown`, `free`, `premium`, `error`) y, si aplica, fecha de expiración.
- `EntitlementProvider`: consulta el estado y ofrece acciones de actualizar y restaurar compras. La interfaz de producto consulta el estado; no decide por sí misma quién es Premium.
- `PremiumFeature`: identificadores de capacidades del producto. Cada app define qué función corresponde a cada capacidad; el Factory no impone funciones repetidas a todas las apps.
- `FakeEntitlementProvider`: implementación exclusiva de pruebas, sin Play Billing, red ni transacciones.
- `StoreEntitlementProvider`: futuro adaptador de la tienda, solo cuando exista una app piloto. RevenueCat puede implementarlo detrás de la misma interfaz si se elige y se configura su sandbox.

El estado `unknown` no debe conceder acceso Premium. Los errores deben dejar claro si se conserva un estado local válido o se muestra el acceso gratuito; la política de caché se decidirá al implementar el producto.

## Paywall

El paywall será una pantalla de la app, independiente del SDK de suscripciones. Presentará el beneficio concreto, condiciones y precio que devuelva la tienda, duración, renovación, enlaces a privacidad y términos, acción de compra y restauración. No se mostrarán precios codificados como si fueran precios vigentes. No se bloqueará una compra tras una acción engañosa ni se ocultarán los términos.

## Productos y pruebas

Los identificadores mensuales/anuales, beneficios y precios siguen pendientes de validar el piloto y definir una propuesta Premium. No se crean ahora productos de Play ni de RevenueCat. Las primeras pruebas usan solo `FakeEntitlementProvider`; una futura prueba de tienda requiere configuración sandbox y cuentas de prueba, sin transacciones reales.

## Decisión pendiente para implementación

El piloto elegido es `apps/meal-planner`, basado en la idea de planificar comidas semanales para hogares pequeños. Antes de decidir monetización, hay que validar el prototipo y definir qué beneficio recurrente justificaría cobrar. No añadir SDK de facturación, claves, productos ni interfaz de paywall al código Android hasta entonces.
