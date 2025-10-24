import React, { useState, useEffect } from 'react';
import { cartApi } from '../services/api';
import './CartManager.css';

const CartManager = ({ cart, onUpdateCart, onCheckout }) => {
  const [isOpen, setIsOpen] = useState(false);
  const [validationResult, setValidationResult] = useState(null);
  const [isValidating, setIsValidating] = useState(false);

  useEffect(() => {
    // Save cart to localStorage whenever it changes
    localStorage.setItem('cart', JSON.stringify(cart));
  }, [cart]);

  useEffect(() => {
    // Load cart from localStorage on component mount
    const savedCart = localStorage.getItem('cart');
    if (savedCart) {
      try {
        const parsedCart = JSON.parse(savedCart);
        if (parsedCart.length > 0) {
          onUpdateCart(parsedCart);
        }
      } catch (error) {
        console.error('Error loading cart from localStorage:', error);
      }
    }
  }, [onUpdateCart]);

  const getTotalItems = () => {
    return cart.reduce((total, item) => total + item.quantity, 0);
  };

  const getTotalPrice = () => {
    return cart.reduce((total, item) => {
      const itemTotal = item.unitPrice * item.quantity;
      return total + itemTotal;
    }, 0);
  };

  const updateQuantity = (productId, newQuantity) => {
    if (newQuantity <= 0) {
      removeItem(productId);
      return;
    }

    const updatedCart = cart.map(item =>
      item.productId === productId
        ? { ...item, quantity: newQuantity }
        : item
    );
    onUpdateCart(updatedCart);
  };

  const removeItem = (productId) => {
    const updatedCart = cart.filter(item => item.productId !== productId);
    onUpdateCart(updatedCart);
  };

  const clearCart = () => {
    onUpdateCart([]);
    localStorage.removeItem('cart');
  };

  const validateCart = async () => {
    if (cart.length === 0) {
      setValidationResult({
        valid: false,
        errors: ['Cart is empty'],
        warnings: []
      });
      return;
    }

    setIsValidating(true);
    try {
      const cartData = {
        items: cart,
        customerEmail: 'customer@example.com' // This would come from user input
      };

      const response = await cartApi.validateCart(cartData);
      setValidationResult(response.data);
    } catch (error) {
      console.error('Cart validation failed:', error);
      setValidationResult({
        valid: false,
        errors: ['Failed to validate cart. Please try again.'],
        warnings: []
      });
    } finally {
      setIsValidating(false);
    }
  };

  const handleCheckout = () => {
    if (cart.length === 0) {
      alert('Your cart is empty');
      return;
    }
    onCheckout();
  };

  const formatPrice = (price) => {
    return new Intl.NumberFormat('en-US', {
      style: 'currency',
      currency: 'USD'
    }).format(price);
  };

  return (
    <div className="cart-manager">
      <button 
        className="cart-toggle"
        onClick={() => setIsOpen(!isOpen)}
      >
        🛒 Cart ({getTotalItems()})
      </button>

      {isOpen && (
        <div className="cart-dropdown">
          <div className="cart-header">
            <h3>Shopping Cart</h3>
            <button 
              className="close-cart"
              onClick={() => setIsOpen(false)}
            >
              ×
            </button>
          </div>

          <div className="cart-content">
            {cart.length === 0 ? (
              <div className="empty-cart">
                <p>Your cart is empty</p>
              </div>
            ) : (
              <>
                <div className="cart-items">
                  {cart.map(item => (
                    <div key={item.productId} className="cart-item">
                      <div className="item-image">
                        <img 
                          src={item.productImageUrl} 
                          alt={item.productName}
                          onError={(e) => {
                            e.target.src = 'https://via.placeholder.com/60x60?text=No+Image';
                          }}
                        />
                      </div>
                      
                      <div className="item-details">
                        <h4>{item.productName}</h4>
                        <div className="item-price">
                          {formatPrice(item.unitPrice)}
                        </div>
                      </div>
                      
                      <div className="item-controls">
                        <div className="quantity-controls">
                          <button 
                            onClick={() => updateQuantity(item.productId, item.quantity - 1)}
                            className="quantity-btn"
                          >
                            -
                          </button>
                          <span className="quantity">{item.quantity}</span>
                          <button 
                            onClick={() => updateQuantity(item.productId, item.quantity + 1)}
                            className="quantity-btn"
                          >
                            +
                          </button>
                        </div>
                        
                        <button 
                          onClick={() => removeItem(item.productId)}
                          className="remove-btn"
                          title="Remove item"
                        >
                          🗑️
                        </button>
                      </div>
                      
                      <div className="item-total">
                        {formatPrice(item.unitPrice * item.quantity)}
                      </div>
                    </div>
                  ))}
                </div>

                <div className="cart-summary">
                  <div className="total-row">
                    <strong>Total: {formatPrice(getTotalPrice())}</strong>
                  </div>
                </div>

                <div className="cart-actions">
                  <button 
                    onClick={validateCart}
                    className="validate-btn"
                    disabled={isValidating}
                  >
                    {isValidating ? 'Validating...' : 'Validate Cart'}
                  </button>
                  
                  <button 
                    onClick={clearCart}
                    className="clear-btn"
                  >
                    Clear Cart
                  </button>
                  
                  <button 
                    onClick={handleCheckout}
                    className="checkout-btn"
                  >
                    Checkout
                  </button>
                </div>

                {validationResult && (
                  <div className="validation-result">
                    {validationResult.errors && validationResult.errors.length > 0 && (
                      <div className="validation-errors">
                        <h4>Errors:</h4>
                        <ul>
                          {validationResult.errors.map((error, index) => (
                            <li key={index}>{error}</li>
                          ))}
                        </ul>
                      </div>
                    )}
                    
                    {validationResult.warnings && validationResult.warnings.length > 0 && (
                      <div className="validation-warnings">
                        <h4>Warnings:</h4>
                        <ul>
                          {validationResult.warnings.map((warning, index) => (
                            <li key={index}>{warning}</li>
                          ))}
                        </ul>
                      </div>
                    )}
                    
                    {validationResult.valid && (
                      <div className="validation-success">
                        ✅ Cart is valid! 
                        {validationResult.subtotal && (
                          <span> Subtotal: {formatPrice(validationResult.subtotal)}</span>
                        )}
                      </div>
                    )}
                  </div>
                )}
              </>
            )}
          </div>
        </div>
      )}
    </div>
  );
};

export default CartManager;