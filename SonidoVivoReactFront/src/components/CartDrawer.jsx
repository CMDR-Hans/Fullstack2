import { useState } from 'react';
import { Link } from 'react-router-dom';
import { useCart } from '../context/CartContext';
import { useAuth } from '../context/AuthContext';
import BookService from '../service/BookService';

function CartDrawer() {
  const { cart, total, isCartOpen, setIsCartOpen, updateQuantity, removeFromCart, clearCart } = useCart();
  const { user } = useAuth();
  const [isPurchasing, setIsPurchasing] = useState(false);
  const [purchaseMessage, setPurchaseMessage] = useState('');
  const [errorMessage, setErrorMessage] = useState('');

  if (!isCartOpen) return null;

  const handleUpdateQuantity = (productId, delta) => {
    setPurchaseMessage('');
    setErrorMessage('');
    updateQuantity(productId, delta);
  };

  const handleRemoveFromCart = (productId) => {
    setPurchaseMessage('');
    setErrorMessage('');
    removeFromCart(productId);
  };

  const handlePurchase = async () => {
    setPurchaseMessage('');
    setErrorMessage('');

    if (user?.role !== 'cliente' || !user.clienteId) {
      setErrorMessage('Inicia sesión con una cuenta de cliente para comprar.');
      return;
    }

    setIsPurchasing(true);
    try {
      await BookService.createVenta({
        items: cart.map((item) => ({
          productoId: item.id,
          cantidad: item.quantity,
        })),
      });
      clearCart();
      setPurchaseMessage('Compra lista');
    } catch (error) {
      setErrorMessage(error?.response?.data?.message || 'No se pudo completar la compra. Inténtalo nuevamente.');
    } finally {
      setIsPurchasing(false);
    }
  };

  return (
    <>
      <div className="cart-backdrop" onClick={() => setIsCartOpen(false)} />

      <aside className="cart-drawer" aria-label="Carrito de compras">
        <div className="cart-drawer-header">
          <h3>Tu carrito</h3>
          <button type="button" className="cart-close" onClick={() => setIsCartOpen(false)} aria-label="Cerrar carrito">
            ×
          </button>
        </div>

        {purchaseMessage && <div className="alert alert-success m-3" role="status">{purchaseMessage}</div>}
        {errorMessage && (
          <div className="alert alert-danger m-3" role="alert">
            {errorMessage}
            {!user?.accessToken && <> <Link to="/login">Iniciar sesión</Link></>}
          </div>
        )}

        {cart.length === 0 ? (
          <div className="cart-empty">
            <p>Tu carrito está vacío.</p>
            <span>Agrega productos para continuar.</span>
          </div>
        ) : (
          <>
            <div className="cart-items">
              {cart.map((item) => (
                <div key={item.id} className="cart-item">
                  <img src={item.imagen} alt={item.nombre} className="cart-item-image" />

                  <div className="cart-item-info">
                    <h4>{item.nombre}</h4>
                    <p>${Number(item.precio).toLocaleString('es-CL')} CLP</p>

                    <div className="cart-item-controls">
                      <button type="button" onClick={() => handleUpdateQuantity(item.id, -1)} aria-label={`Disminuir cantidad de ${item.nombre}`}>
                        −
                      </button>
                      <span>{item.quantity}</span>
                      <button type="button" onClick={() => handleUpdateQuantity(item.id, 1)} aria-label={`Aumentar cantidad de ${item.nombre}`}>
                        +
                      </button>
                    </div>
                  </div>

                  <button type="button" className="cart-remove" onClick={() => handleRemoveFromCart(item.id)} aria-label={`Eliminar ${item.nombre}`}>
                    Eliminar
                  </button>
                </div>
              ))}
            </div>

            <div className="cart-footer">
              <div className="cart-total-row">
                <span>Total</span>
                <strong>${total.toLocaleString('es-CL')} CLP</strong>
              </div>
              <button
                type="button"
                className="btn-primary cart-checkout"
                onClick={handlePurchase}
                disabled={isPurchasing}
              >
                {isPurchasing ? 'Procesando...' : 'Comprar'}
              </button>
            </div>
          </>
        )}
      </aside>
    </>
  );
}

export default CartDrawer;
