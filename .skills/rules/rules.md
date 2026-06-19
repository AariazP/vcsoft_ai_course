# Rules.md — Order Management System

## 1. Propósito del sistema
Este sistema gestiona el ciclo de vida completo de órdenes:
- Creación de órdenes
- Validación
- Procesamiento
- Seguimiento de estado
- Cancelación
- Auditoría

El sistema debe ser **consistente, trazable y resiliente a fallos distribuidos**.

---

## 2. Principios de arquitectura

### 2.1 Consistencia
- Las órdenes deben ser **consistentemente rastreables** en todos los servicios.
- El estado de una orden es la **fuente de verdad única (Single Source of Truth)**.

### 2.2 Event-driven first
- Cambios de estado deben emitirse como eventos.
- No acoplar servicios mediante llamadas síncronas innecesarias.

Ejemplo de eventos:
- `OrderCreated`
- `OrderValidated`
- `OrderProcessed`
- `OrderShipped`
- `OrderCancelled`

---

### 2.3 Idempotencia obligatoria
- Todas las operaciones de escritura deben ser idempotentes.
- Cada request debe incluir un `idempotency_key`.

Regla:
> Si se repite una solicitud con el mismo `idempotency_key`, no debe duplicar efectos.

---

### 2.4 Estados válidos de una orden

```text
CREATED → VALIDATED → PROCESSING → COMPLETED
                     ↘ CANCELLED
