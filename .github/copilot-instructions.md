# Copilot instructions — Sonido Vivo

## Repository shape
- The workspace contains two independently run projects: `SonidoVivoReactFront/` (Vite/React) and `SonidoVivoReactBack/` (Spring Boot/Maven).
- The product catalog comes from the backend API; do not use static catalog data as the source of persisted product fields.
- Backend package root: `cl.duoc.SonidoVivoReact`; API context is `/api/v1` on port `8080`.

## Frontend architecture
- `src/main.jsx` installs `BrowserRouter`, `AuthProvider`, and `CartProvider`; `src/App.jsx` declares storefront, auth, account, and admin routes.
- Compose pages in `src/views/*.jsx` with shared `Header`, `Seccion`, `Footer`, and route-specific galleries.
- `Home.jsx` and `Productos.jsx` share `useCatalogoProductos`; Home displays up to six available products and `/productos` displays the full available catalog.
- Cart state is centralized in `src/context/CartContext.jsx` and persisted in `localStorage` under `sonido-vivo-cart`. Use `useCart()` for add/remove/quantity/total behavior; `CartDrawer.jsx` renders the current drawer.
- `CartDrawer.jsx` submits purchases to `POST /ventas`; stock is deducted transactionally by the backend.
- `src/service/BookService.js` is the sole Axios client (base `/api/v1`, proxied to the local backend by Vite) and attaches the current JWT.
- Preserve Spanish UI text and Bootstrap/component conventions. Use `className`, `Header itemsMenu={itemsMenu}`, and `Seccion` `clase`/`children` patterns.

## Backend architecture
- Follow controller → service → repository/JPA layering; controllers return `ResponseEntity`, services own validation/normalization/business rules, and repositories expose Spring Data operations.
- CRUD examples: `ClienteController`/`ClienteService`/`ClienteRepository`, with request/response DTO separation. Prefer the same pattern for new API features.
- `VentaService` deducts stock transactionally, stores each detail's current unit price, and restoring stock is implemented in cancellation; inspect `Venta`/`DetalleVenta` cascade mappings before changing sale deletion or totals.
- Cliente normalization is domain-specific: trim names, lowercase emails, reject duplicate emails, parse Chilean phones with libphonenumber and return E.164 (`+569...`). Keep these rules in `ClienteService`, not controllers.
- Validation errors are centralized in `exception/GlobalExceptionHandler.java`. DTO constraints live in `dto/*` and path IDs require `@Positive`.
- Flyway owns schema evolution: edit/add migrations under `src/main/resources/db/migration/`; JPA is configured with `ddl-auto=validate` against MySQL `sonidoVivo`.

## Database and integration setup
- Backend config is local-only in `application.properties`: MySQL `localhost:3306/sonidoVivo`, username `root`, empty password. Run with MySQL available before service/controller tests that load JPA context.
- CORS allows `localhost:5173` and `localhost:3000`; Swagger is at `http://localhost:8080/api/v1/swagger-ui.html` and the OpenAPI JSON at `/api/v1/api-docs`.
- Product fields persisted by the backend are `id`, `nombre`, `precio`, `stock`, `descripcion`, and `imagen`.

## Developer workflows
- Frontend: `cd SonidoVivoReactFront; npm install; npm run dev` (5173), `npm run build`, `npm run lint`, `npm test -- --run`.
- Backend: `cd SonidoVivoReactBack; .\mvnw.cmd test` or `.\mvnw.cmd spring-boot:run`; Java 21 is required.
- Frontend tests use Vitest, jsdom, Testing Library, and `src/setupTests.js` via `vite.config.js`; mirror tests beside components (`*.test.jsx`).
- Backend tests use JUnit 5/Mockito. Controller validation tests use `@WebMvcTest` + `MockMvc` and `@Import(GlobalExceptionHandler.class)`; service tests verify normalization and no repository interaction on domain errors.

## Change cautions
- Do not replace Lombok/JPA entity conventions with hand-written DTO/entity mappings unless a serialization need is demonstrated (especially `Venta` and `Cliente`).
- Updating names, routes, or menu entries also requires coordinated changes across `App.jsx`, `src/data/menu.js`, and views.
- Keep API payloads aligned with `ClienteRequestDTO`/`VentaRequestDTO`; JSON fields use camelCase (for example `primerNombre`, `clienteId`, `productoId`).
