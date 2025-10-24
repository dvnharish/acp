import React, { useState } from 'react';
import ProductGrid from './components/ProductGrid';
import CartManager from './components/CartManager';
import './App.css';

function App() {
  const [cart, setCart] = useState([]);

  const handleAddToCart = (cartItem) => {
    setCart(prevCart => {
      const existingItem = prevCart.find(item => item.productId === cartItem.productId);
      
      if (existingItem) {
        return prevCart.map(item =>
          item.productId === cartItem.productId
            ? { ...item, quantity: item.quantity + 1 }
            : item
        );
      } else {
        return [...prevCart, cartItem];
      }
    });
    
    console.log('Added to cart:', cartItem);
  };

  const handleUpdateCart = (updatedCart) => {
    setCart(updatedCart);
  };

  const handleCheckout = () => {
    console.log('Starting checkout process with cart:', cart);
    alert('Checkout functionality will be implemented in the next tasks!');
  };

  return (
    <div className="App">
      <header className="App-header">
        <div className="header-content">
          <h1>ACP Ecommerce POC</h1>
          <CartManager 
            cart={cart}
            onUpdateCart={handleUpdateCart}
            onCheckout={handleCheckout}
          />
        </div>
      </header>
      
      <main className="App-main">
        <ProductGrid onAddToCart={handleAddToCart} />
      </main>
    </div>
  );
}

export default App;
