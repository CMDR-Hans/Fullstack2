# Plan de pruebas del frontend

| Componente | Comportamiento verificado |
|---|---|
| `Home` | Carga productos del backend y no muestra los que no tienen stock. |
| `CartDrawer` | Crea una venta para un cliente y limpia el carrito solo si la compra resulta exitosa. |
| `CartDrawer` | Conserva el carrito y muestra el error cuando el backend rechaza la compra. |
| `CartDrawer` | Impide comprar sin iniciar sesion como cliente. |