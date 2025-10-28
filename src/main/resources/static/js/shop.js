class ShoppingCart {
    constructor() {
        this.items = JSON.parse(localStorage.getItem('kiwicash_cart')) || [];
        this.updateCartUI();
    }

    addItem(productId, productName, price, quantity = 1) {
        const existingItem = this.items.find(item => item.productId === productId);
        
        if (existingItem) {
            existingItem.quantity += quantity;
        } else {
            this.items.push({
                productId,
                productName,
                price,
                quantity
            });
        }
        
        this.saveCart();
        this.updateCartUI();
        this.showNotification('Producto agregado al carrito');
    }

    removeItem(productId) {
        this.items = this.items.filter(item => item.productId !== productId);
        this.saveCart();
        this.updateCartUI();
    }

    updateQuantity(productId, quantity) {
        const item = this.items.find(item => item.productId === productId);
        if (item) {
            item.quantity = quantity;
            if (item.quantity <= 0) {
                this.removeItem(productId);
            } else {
                this.saveCart();
                this.updateCartUI();
            }
        }
    }

    getTotal() {
        return this.items.reduce((total, item) => total + (item.price * item.quantity), 0);
    }

    saveCart() {
        localStorage.setItem('kiwicash_cart', JSON.stringify(this.items));
    }

    updateCartUI() {
        const cartCount = document.querySelector('.cart-count');
        const cartItems = document.getElementById('cartItems');
        const cartTotal = document.getElementById('cartTotal');
        
        if (cartCount) cartCount.textContent = this.items.length;
        
        if (cartItems) {
            cartItems.innerHTML = this.items.map(item => `
                <div class="cart-item">
                    <div class="item-info">
                        <h4>${item.productName}</h4>
                        <p>S/ ${item.price} x ${item.quantity}</p>
                    </div>
                    <div class="item-actions">
                        <button onclick="cart.updateQuantity('${item.productId}', ${item.quantity - 1})">-</button>
                        <span>${item.quantity}</span>
                        <button onclick="cart.updateQuantity('${item.productId}', ${item.quantity + 1})">+</button>
                        <button onclick="cart.removeItem('${item.productId}')">🗑️</button>
                    </div>
                </div>
            `).join('');
        }
        
        if (cartTotal) cartTotal.textContent = this.getTotal().toFixed(2);
    }

    showNotification(message) {
        const notification = document.createElement('div');
        notification.className = 'notification';
        notification.textContent = message;
        notification.style.cssText = `
            position: fixed;
            top: 20px;
            right: 20px;
            background: var(--success);
            color: white;
            padding: 1rem;
            border-radius: 8px;
            z-index: 1001;
        `;
        
        document.body.appendChild(notification);
        
        setTimeout(() => {
            notification.remove();
        }, 3000);
    }
}

// Global cart instance
const cart = new ShoppingCart();

function toggleCart() {
    const sidebar = document.getElementById('cartSidebar');
    sidebar.classList.toggle('open');
}

function addToCart(productId) {
    // En una implementación real, obtendrías los datos del producto desde el servidor
    const productElement = event.target.closest('.product-card');
    const productName = productElement.querySelector('h3').textContent;
    const price = parseFloat(productElement.querySelector('.product-price').textContent.replace('S/ ', ''));
    
    cart.addItem(productId, productName, price, 1);
}

function proceedToCheckout() {
    if (cart.items.length === 0) {
        alert('Tu carrito está vacío');
        return;
    }
    window.location.href = '/shop/checkout';
}