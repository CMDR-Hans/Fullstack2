import TarjetaProductoPocha from './TarjetaProductoPocha';

function GaleriaPocha({ productos }) {
  return (
    <div className="categories-grid">
      {productos.map((producto) => (
        <TarjetaProductoPocha
          key={producto.id}
          imagen={producto.imagen}
          nombre={producto.nombre}
          descripcion={producto.descripcion}
        />
      ))}
    </div>
  );
}

export default GaleriaPocha;