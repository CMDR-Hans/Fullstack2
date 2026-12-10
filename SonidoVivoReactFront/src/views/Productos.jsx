import Header from '../components/Header';
import Footer from '../components/Footer';
import Seccion from '../components/Seccion';
import GaleriaProductos from '../components/GaleriaProductos';
import { itemsMenu } from '../data/menu';
import useCatalogoProductos from '../hooks/useCatalogoProductos';

function Productos() {
    const { productos, loading, error } = useCatalogoProductos();

    return (
    <>
        <Header itemsMenu={itemsMenu} />
        <main>
            <Seccion clase="catalog-header">
                <h1>Catálogo de Productos</h1>
                <p>Selecciona la cantidad que necesitas y agrégala directamente a tu carrito de compras.</p>
            </Seccion>
            <Seccion clase="catalog-container">
                {loading && <p className="text-center text-muted">Cargando productos...</p>}
                {error && <div className="alert alert-danger">{error}</div>}
                {!loading && !error && !productos.length && <div className="alert alert-secondary text-center">No hay productos disponibles.</div>}
                {!loading && productos.length > 0 && <GaleriaProductos productos={productos}/>}
            </Seccion>
        </main>
        <Footer/>
    </>
    );
}

export default Productos;