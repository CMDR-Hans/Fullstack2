import { render, screen } from '@testing-library/react';
import { MemoryRouter } from 'react-router-dom';
import { beforeEach, describe, expect, it, vi } from 'vitest';
import { AuthProvider } from '../context/AuthContext';
import { CartProvider } from '../context/CartContext';
import BookService from '../service/BookService';
import Home from './Home';

vi.mock('../service/BookService', () => ({
  default: {
    getAllProductos: vi.fn(),
  },
}));

describe('Home', () => {
  beforeEach(() => {
    localStorage.clear();
    BookService.getAllProductos.mockReset();
  });

  it('muestra en la portada los productos disponibles del backend', async () => {
    BookService.getAllProductos.mockResolvedValue({
      data: [
        {
          id: 21,
          nombre: 'Guitarra consultada en API',
          descripcion: 'Descripción desde MySQL',
          precio: 100000,
          stock: 3,
          imagen: 'fender',
        },
        {
          id: 22,
          nombre: 'Producto sin stock',
          descripcion: 'No debe mostrarse',
          precio: 200000,
          stock: 0,
          imagen: 'bajo',
        },
      ],
    });

    render(
      <MemoryRouter>
        <AuthProvider>
          <CartProvider>
            <Home />
          </CartProvider>
        </AuthProvider>
      </MemoryRouter>
    );

    expect(await screen.findByRole('heading', { name: 'Guitarra consultada en API' })).toBeInTheDocument();
    expect(screen.getByText('Descripción desde MySQL')).toBeInTheDocument();
    expect(screen.queryByText('Producto sin stock')).not.toBeInTheDocument();
    expect(BookService.getAllProductos).toHaveBeenCalledOnce();
  });
});
