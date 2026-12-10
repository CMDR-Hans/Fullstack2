import axios from 'axios';

const API_URL = import.meta.env.VITE_API_URL || '/api/v1';

const apiClient = axios.create({
  baseURL: API_URL,
  headers: {
    'Content-Type': 'application/json',
  },
  withCredentials: true,
});

apiClient.interceptors.request.use((config) => {
  try {
    const session = JSON.parse(localStorage.getItem('sonido-vivo-session') || 'null');
    if (session?.accessToken) {
      // Las rutas protegidas reciben el JWT de la sesion actual.
      config.headers.Authorization = `Bearer ${session.accessToken}`;
    }
  } catch {
    localStorage.removeItem('sonido-vivo-session');
  }
  return config;
});

class BookService {
  login(credentials) {
    return apiClient.post('/auth/login', credentials);
  }

  register(account) {
    return apiClient.post('/auth/register', account);
  }

  createVenta(venta) {
    return apiClient.post('/ventas', venta);
  }

  // Clientes
  getAllClientes() {
    return apiClient.get('/clientes');
  }

  getClienteById(id) {
    return apiClient.get(`/clientes/${id}`);
  }

  createCliente(cliente) {
    return apiClient.post('/clientes', cliente);
  }

  updateCliente(id, cliente) {
    return apiClient.put(`/clientes/${id}`, cliente);
  }

  deleteCliente(id) {
    return apiClient.delete(`/clientes/${id}`);
  }

  // Compatibilidad con el proyecto anterior de libros
  getAllBooks() {
    return this.getAllClientes();
  }

  getBookById(id) {
    return this.getClienteById(id);
  }

  createBook(book) {
    return this.createCliente(book);
  }

  updateBook(id, book) {
    return this.updateCliente(id, book);
  }

  deleteBook(id) {
    return this.deleteCliente(id);
  }

  // Productos
  getAllProductos() {
    return apiClient.get('/productos');
  }

  getProductoById(id) {
    return apiClient.get(`/productos/${id}`);
  }

  createProducto(producto) {
    return apiClient.post('/productos', producto);
  }

  updateProducto(id, producto) {
    return apiClient.put(`/productos/${id}`, producto);
  }

  deleteProducto(id) {
    return apiClient.delete(`/productos/${id}`);
  }
}

export default new BookService();
