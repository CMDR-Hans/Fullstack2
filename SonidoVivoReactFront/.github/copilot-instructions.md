# Copilot instructions for Sonido Vivo React

## Project shape
- This is a Vite + React 19 storefront app for a music/equipment shop; it has a sibling Spring Boot backend in `../SonidoVivoReactBack/`.
- `src/main.jsx` is the app entry; it wraps `App` in `BrowserRouter` and imports Bootstrap CSS plus `src/App.css`.
- `src/App.jsx` owns the storefront, auth, account, and admin routes.
- Page composition is mostly view-first: `src/views/*.jsx` assemble shared layout blocks like `Header`, `Hero`, `Seccion`, and `Footer`.
- `src/hooks/useCatalogoProductos.js` loads available products through the shared Axios service for both Home and `/productos`.

## Data flow and architectural patterns
- `src/data/menu.js` exports `itemsMenu`, which is passed into `Header` from multiple views.
- `src/views/Productos.jsx` -> `GaleriaProductos` -> `TarjetaProducto` displays the full available catalog.
- `src/views/Home.jsx` shows up to six available products through `GaleriaPocha` / `TarjetaProductoPocha`.

## Code conventions specific to this repo
- Prefer small presentational React components; there is no Redux, Zustand, or app-wide state container.
- Reuse `Seccion` for page sections; pass the CSS class through the `clase` prop and `children` for content.
- Use `className`, not `class`, in JSX because React 19 is in use.
- Bootstrap is loaded globally, but most storefront styling lives in `src/App.css`.
- Asset imports are done from `src/assets/...` (images/video) and passed as module imports, not string URLs.

## UI and content patterns
- Navigation labels are in Spanish and live in `src/data/menu.js`; keep labels consistent with current storefront language.
- The app is mostly Spanish-language marketing content. Do not introduce English-only UI text unless explicitly requested.
- Use React Router `Link` for internal navigation.
- `Header` expects `itemsMenu` as a prop; if you add a new route, update both `App.jsx` and `src/data/menu.js`.

## Workflow
- Run the app: `npm run dev`
- Build for production: `npm run build`
- Lint: `npm run lint`
- Run tests: `npm test -- --run` (Vitest + Testing Library)

## Examples to follow
- `src/components/GaleriaProductos.jsx` maps product rows to cards.
- `src/components/TarjetaProducto.jsx` contains local UI state for product-card interactions.
- `src/views/Home.jsx` and `src/views/Productos.jsx` show the expected page composition pattern: shared layout + section + data-driven gallery + footer.

## Important caveat
- The cart is persisted in `localStorage`; checkout calls `/ventas`, and the backend determines the final price and stock.
- Product image values from the API are keys resolved to local assets by `useCatalogoProductos`.
