import { useEffect, useState } from 'react';
import BookService from '../service/BookService';
import imgFender from '../assets/img/fenderStocoalgo.jpg';
import imgBajo from '../assets/img/bajo-ibanez.webp';
import imgBateria from '../assets/img/bateriaYamahua.webp';
import imgRoland from '../assets/img/ROLAND_XPS10_RD.jpg';
import imgMarshall from '../assets/img/amp_marshal.jpg';
import imgMicrofono from '../assets/img/mic_shure.webp';

const imagenes = {
  fender: imgFender,
  bajo: imgBajo,
  bateria: imgBateria,
  roland: imgRoland,
  marshall: imgMarshall,
  microfono: imgMicrofono,
};

function useCatalogoProductos() {
  const [productos, setProductos] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    let active = true;

    BookService.getAllProductos()
      .then(({ data }) => {
        if (!active) return;
        // Home y Productos comparten los articulos con stock y sus imagenes locales.
        const disponibles = (Array.isArray(data) ? data : []).filter((producto) => producto.stock > 0);
        setProductos(disponibles.map((producto) => ({
          ...producto,
          imagen: imagenes[producto.imagen] || imgMicrofono,
        })));
      })
      .catch((err) => {
        if (active) setError(err?.response?.data?.message || 'No se pudo cargar el catálogo desde el backend.');
      })
      .finally(() => {
        if (active) setLoading(false);
      });

    return () => {
      active = false;
    };
  }, []);

  return { productos, loading, error };
}

export default useCatalogoProductos;
