# ACP Ecommerce POC

An **Agentic Commerce Protocol (ACP)** powered ecommerce proof-of-concept that demonstrates how intelligent agents can orchestrate complex checkout processes using YAML-defined protocols.

## 🚀 Key Features

- **Intelligent Checkout Agent**: Uses ACP protocol to orchestrate checkout workflows
- **YAML-Defined Protocols**: Configure agent behavior through simple YAML files
- **Product Catalog**: Browse and search products with filtering
- **Smart Cart Management**: Real-time validation and persistence
- **Extensible Architecture**: Easy to add new payment gateways and actions

## 🏗️ Architecture

The system demonstrates **Agentic Commerce Protocol (ACP)** - where an intelligent agent reads protocol definitions and orchestrates complex ecommerce workflows through configurable intents and actions.

### Core Components:
- **ACP Protocol Engine**: Interprets YAML protocols and executes actions
- **Action Handlers**: Modular components that handle specific tasks
- **Checkout Agent**: Orchestrates the entire checkout process
- **React Frontend**: Modern UI for product browsing and cart management
- **Spring Boot Backend**: RESTful APIs and business logic

## 📋 Prerequisites

- **Java 17** or higher
- **Node.js 16** or higher
- **Maven 3.6** or higher
- **npm** or **yarn**

## 🚀 Quick Start

### 1. Clone and Setup Backend

```bash
# Navigate to project root
cd acp-ecommerce-poc

# Install backend dependencies and compile
mvn clean compile

# Run the Spring Boot application
mvn spring-boot:run
```

The backend will start on `http://localhost:8080`

### 2. Setup and Run Frontend

```bash
# Navigate to frontend directory
cd frontend

# Install dependencies
npm install

# Start the React development server
npm start
```

The frontend will start on `http://localhost:3000`

## 🎯 How to Use

### 1. Browse Products
- Open `http://localhost:3000` in your browser
- Browse the product catalog with 10 sample products
- Use search and category filters
- Add products to your cart

### 2. Manage Cart
- Click the cart button in the header to view cart contents
- Modify quantities or remove items
- Click "Validate Cart" to check product availability and pricing
- Cart data is persisted in localStorage

### 3. Experience ACP-Powered Checkout
- Click "Checkout" in the cart dropdown
- The **ACP Checkout Agent** will be triggered
- Watch the console logs to see the ACP protocol in action

## 🤖 Where ACP Gets Called

### ACP Protocol Execution Flow:

1. **Trigger Point**: When user clicks "Checkout" button
   - Location: `frontend/src/components/CartManager.js` → `handleCheckout()`
   - API Call: `POST /api/checkout`

2. **ACP Agent Activation**: 
   - Location: `src/main/java/com/acp/ecommerce/controller/CheckoutController.java`
   - Calls: `ACPCheckoutAgent.processCheckout()`

3. **Protocol Engine Execution**:
   - Location: `src/main/java/com/acp/ecommerce/service/ACPCheckoutAgent.java`
   - Executes: `protocolEngine.executeIntent("start_checkout", context)`

4. **Protocol Definition**:
   - File: `src/main/resources/acp/acp_protocol.yaml`
   - Intent: `start_checkout` with actions: `validate_cart`, `calculate_totals`, `create_payment_session`, `redirect_to_payment`

5. **Action Handlers Execution**:
   - `ValidateCartActionHandler` - Validates cart contents
   - `CalculateTotalsActionHandler` - Calculates shipping and totals
   - `CreatePaymentSessionActionHandler` - Creates payment session
   - `RedirectToPaymentActionHandler` - Prepares payment redirect

### Console Logs to Watch:

```bash
# Backend logs show ACP execution:
INFO  - ACP Checkout Agent: Processing checkout for customer user@example.com
DEBUG - Executing intent: start_checkout with context keys: [cart, shipping_address, customer_email, ...]
DEBUG - Executing action: validate_cart
DEBUG - Executing action: calculate_totals
DEBUG - Executing action: create_payment_session
INFO  - Intent start_checkout executed successfully with 4 actions in 45ms
```

## 🔍 ACP Protocol Configuration

The ACP protocol is defined in `src/main/resources/acp/acp_protocol.yaml`:

```yaml
intents:
  - name: start_checkout
    description: "Initiates the checkout process for a customer cart"
    triggers:
      - user_clicks_checkout
      - api_checkout_request
    conditions:
      - cart_not_empty
      - valid_shipping_address
    actions:
      - validate_cart
      - calculate_totals
      - create_payment_session
      - redirect_to_payment
```

## ❌ No OpenAI Integration

**Important**: This ACP implementation does **NOT** use OpenAI or any external AI services. 

The "intelligence" comes from:
- **Rule-based protocol execution** defined in YAML
- **Conditional logic** in action handlers
- **Context-aware decision making** based on cart contents, shipping info, etc.
- **Structured workflow orchestration** through the protocol engine

This demonstrates that "agentic" behavior can be achieved through well-designed protocols and business logic without requiring LLMs.

## 🧪 Testing the ACP System

### 1. Test Product Browsing
- Products load from `src/main/resources/data/products.json`
- Search and filtering work through the ProductService

### 2. Test Cart Validation
- Add products to cart
- Click "Validate Cart" to see server-side validation
- Try adding more items than available stock

### 3. Test ACP Checkout Flow
- Fill cart with items
- Click "Checkout" 
- Check browser console and backend logs for ACP execution
- Currently returns mock payment URLs (Stripe integration in later tasks)

## 📁 Key Files to Explore

### ACP Core:
- `src/main/resources/acp/acp_protocol.yaml` - Protocol definition
- `src/main/java/com/acp/ecommerce/acp/ACPProtocolEngine.java` - Protocol engine
- `src/main/java/com/acp/ecommerce/service/ACPCheckoutAgent.java` - Checkout agent

### Action Handlers:
- `src/main/java/com/acp/ecommerce/acp/handlers/ValidateCartActionHandler.java`
- `src/main/java/com/acp/ecommerce/acp/handlers/CalculateTotalsActionHandler.java`
- `src/main/java/com/acp/ecommerce/acp/handlers/CreatePaymentSessionActionHandler.java`

### Frontend:
- `frontend/src/components/ProductGrid.js` - Product catalog
- `frontend/src/components/CartManager.js` - Cart management
- `frontend/src/services/api.js` - API integration

## 🔧 Troubleshooting

### Backend Issues:
```bash
# Check if Java 17 is installed
java -version

# Clean and rebuild
mvn clean compile

# Check logs for errors
mvn spring-boot:run
```

### Frontend Issues:
```bash
# Clear node modules and reinstall
rm -rf node_modules package-lock.json
npm install

# Start with verbose logging
npm start --verbose
```

### Database Issues:
- Uses H2 in-memory database (no setup required)
- Access H2 console: `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:mem:testdb`
- Username: `sa`, Password: `password`

## 🎯 Next Steps

The current implementation provides the core ACP functionality. Remaining tasks include:
- Real payment gateway integration (Stripe)
- Webhook handling for payment events
- Order management and tracking
- Comprehensive error handling
- Testing suite
- Production deployment guides

## 🤝 Contributing

This is a proof-of-concept demonstrating Agentic Commerce Protocol. Feel free to extend the protocol definitions, add new action handlers, or integrate additional payment gateways.