import { beforeEach, describe, expect, it, vi } from 'vitest';
import { fireEvent, render, screen } from '@testing-library/react';
import { MemoryRouter } from 'react-router-dom';
import CartDrawer from './CartDrawer';

const mocks = vi.hoisted(() => ({
  useCart: vi.fn(),
  useAuth: vi.fn(),
  createVenta: vi.fn(),
  clearCart: vi.fn(),
}));

vi.mock('../context/CartContext', () => ({ useCart: mocks.useCart }));
vi.mock('../context/AuthContext', () => ({ useAuth: mocks.useAuth }));
vi.mock('../service/BookService', () => ({
  default: { createVenta: mocks.createVenta },
}));

describe('CartDrawer checkout', () => {
  beforeEach(() => {
    vi.clearAllMocks();
    mocks.useCart.mockReturnValue({
      cart: [{ id: 12, nombre: 'Guitarra', precio: 20000, quantity: 2 }],
      total: 40000,
      isCartOpen: true,
      setIsCartOpen: vi.fn(),
      updateQuantity: vi.fn(),
      removeFromCart: vi.fn(),
      clearCart: mocks.clearCart,
    });
    mocks.useAuth.mockReturnValue({
      user: { role: 'cliente', clienteId: 5, accessToken: 'jwt' },
    });
  });

  it('creates a backend sale, clears the cart and confirms success', async () => {
    mocks.createVenta.mockResolvedValue({ status: 201 });

    render(<CartDrawer />);
    fireEvent.click(screen.getByRole('button', { name: 'Comprar' }));

    expect(await screen.findByRole('status')).toHaveTextContent('Compra lista');
    expect(mocks.createVenta).toHaveBeenCalledWith({
      items: [{ productoId: 12, cantidad: 2 }],
    });
    expect(mocks.clearCart).toHaveBeenCalledOnce();
  });

  it('keeps the cart and shows the backend error when checkout fails', async () => {
    mocks.createVenta.mockRejectedValue({
      response: { data: { message: 'Stock insuficiente' } },
    });

    render(<CartDrawer />);
    fireEvent.click(screen.getByRole('button', { name: 'Comprar' }));

    expect(await screen.findByRole('alert')).toHaveTextContent('Stock insuficiente');
    expect(mocks.clearCart).not.toHaveBeenCalled();
  });

  it('requires a customer account before purchasing', () => {
    mocks.useAuth.mockReturnValue({ user: null });

    render(
      <MemoryRouter>
        <CartDrawer />
      </MemoryRouter>
    );
    fireEvent.click(screen.getByRole('button', { name: 'Comprar' }));

    expect(screen.getByRole('alert')).toHaveTextContent('Inicia sesión con una cuenta de cliente');
    expect(screen.getByRole('link', { name: 'Iniciar sesión' })).toHaveAttribute('href', '/login');
    expect(mocks.createVenta).not.toHaveBeenCalled();
  });
});
