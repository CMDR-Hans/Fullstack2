import Header from '../components/Header';
import Hero from '../components/Hero';
import Seccion from '../components/Seccion';
import GaleriaProductoPocha from '../components/GaleriaPocha'
import Footer from '../components/Footer';
import { itemsMenu } from '../data/menu';
import useCatalogoProductos from '../hooks/useCatalogoProductos';

function Home() {
    const { productos, loading, error } = useCatalogoProductos();

    return (
    <>
        <Header
            titulo="SonidoVivo.exe"
            subtitulo="Arte de la musica"
            itemsMenu={itemsMenu}
        />
        
            <Hero/>
            <Seccion clase="categories-section" titulo="Nuestros Productos">
                <p className="section-subtitle">Explora algunos de los instrumentos y equipos disponibles en Sonido Vivo.</p>
                {loading && <p className="text-center text-muted">Cargando productos...</p>}
                {error && <div className="alert alert-danger">{error}</div>}
                {!loading && !error && !productos.length && (
                    <div className="alert alert-secondary text-center">No hay productos disponibles.</div>
                )}
                {!loading && productos.length > 0 && (
                    <GaleriaProductoPocha productos={productos.slice(0, 6)} />
                )}
            </Seccion>

        <Footer/>

    </>
    )
}

export default Home