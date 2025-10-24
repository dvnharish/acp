# 🤖 ACP (Agentic Commerce Protocol) Guide

## 🎯 What is ACP?

**Agentic Commerce Protocol (ACP)** is a YAML-based protocol system that allows intelligent agents to orchestrate complex ecommerce workflows through configurable intents and actions. 

**Key Point**: This implementation does **NOT** use OpenAI or any LLM services. The "intelligence" comes from rule-based protocol execution and business logic.

## 🚀 Step-by-Step Running Instructions

### Option 1: Using Batch Scripts (Windows)

1. **Start Backend**:
   ```cmd
   double-click start-backend.bat
   ```
   - This will compile and run the Spring Boot application
   - Wait for "Started AcpEcommercePocApplication" message
   - Backend runs on `http://localhost:8080`

2. **Start Frontend** (in a new terminal):
   ```cmd
   double-click start-frontend.bat
   ```
   - This will install dependencies and start React
   - Frontend runs on `http://localhost:3000`
   - Browser should open automatically

### Option 2: Manual Commands

1. **Backend**:
   ```bash
   mvn clean compile
   mvn spring-boot:run
   ```

2. **Frontend**:
   ```bash
   cd frontend
   npm install
   npm start
   ```

## 🔍 Where ACP Gets Called - Detailed Flow

### 1. User Interaction Trigger
**Location**: `frontend/src/components/CartManager.js`
```javascript
const handleCheckout = () => {
  if (cart.length === 0) {
    alert('Your cart is empty');
    return;
  }
  onCheckout(); // This triggers the ACP flow
};
```

### 2. API Call to Backend
**Location**: `frontend/src/App.js`
```javascript
const handleCheckout = () => {
  console.log('Starting checkout process with cart:', cart);
  // In a complete implementation, this would call the checkout API
  // For now, it shows an alert, but the backend is ready
};
```

### 3. ACP Agent Activation
**Location**: `src/main/java/com/acp/ecommerce/controller/CheckoutController.java`
```java
@PostMapping
public ResponseEntity<CheckoutResponse> initiateCheckout(@Valid @RequestBody CheckoutRequest request) {
    logger.info("POST /checkout - Initiating checkout for customer: {}", request.getCustomerEmail());
    
    CheckoutResponse response = checkoutAgent.processCheckout(request); // ACP STARTS HERE
    
    return ResponseEntity.ok(response);
}
```

### 4. ACP Protocol Engine Execution
**Location**: `src/main/java/com/acp/ecommerce/service/ACPCheckoutAgent.java`
```java
public CheckoutResponse processCheckout(CheckoutRequest request) {
    logger.info("ACP Checkout Agent: Processing checkout for customer {}", request.getCustomerEmail());
    
    // Build execution context from the request
    Map<String, Object> context = buildCheckoutContext(request);
    
    // Execute the start_checkout intent using ACP protocol
    ProtocolExecutionResult result = protocolEngine.executeIntent("start_checkout", context); // PROTOCOL EXECUTION
    
    return buildSuccessResponse(result, context);
}
```

### 5. Protocol Definition Loading
**Location**: `src/main/resources/acp/acp_protocol.yaml`
```yaml
intents:
  - name: start_checkout
    description: "Initiates the checkout process for a customer cart"
    actions:
      - validate_cart          # Action 1
      - calculate_totals       # Action 2  
      - create_payment_session # Action 3
      - redirect_to_payment    # Action 4
```

### 6. Action Handler Execution
**Locations**: `src/main/java/com/acp/ecommerce/acp/handlers/`

Each action is executed sequentially:

1. **ValidateCartActionHandler**: Validates cart contents and pricing
2. **CalculateTotalsActionHandler**: Calculates shipping and final totals
3. **CreatePaymentSessionActionHandler**: Creates mock payment session
4. **RedirectToPaymentActionHandler**: Prepares payment redirect URLs

## 🔍 How to See ACP in Action

### 1. Enable Debug Logging
The application is already configured with debug logging. Watch the console output when running the backend.

### 2. Test the Complete Flow

1. **Start both backend and frontend**
2. **Open browser to** `http://localhost:3000`
3. **Add products to cart**
4. **Open browser developer tools** (F12) → Console tab
5. **Click the cart button** in the header
6. **Click "Validate Cart"** - This calls the backend validation
7. **Watch backend console** for ACP-related logs

### 3. Expected Log Output

When you validate the cart, you'll see logs like:
```
DEBUG - Executing validate_cart action
INFO  - Cart validation successful. Subtotal: $199.99, Items: 3
DEBUG - Action validate_cart completed in 15ms with success: true
```

### 4. To Test Full Checkout (requires API call)

You can test the full ACP checkout flow using curl or Postman:

```bash
curl -X POST http://localhost:8080/api/checkout \
  -H "Content-Type: application/json" \
  -d '{
    "cart": {
      "items": [
        {
          "productId": 1,
          "productName": "Wireless Bluetooth Headphones",
          "unitPrice": 199.99,
          "quantity": 1
        }
      ],
      "customerEmail": "test@example.com"
    },
    "shippingAddress": {
      "streetAddress": "123 Main St",
      "city": "Anytown",
      "stateProvince": "CA",
      "postalCode": "12345",
      "country": "US"
    },
    "customerEmail": "test@example.com"
  }'
```

This will trigger the full ACP protocol execution and you'll see:
```
INFO  - ACP Checkout Agent: Processing checkout for customer test@example.com
DEBUG - Built checkout context with keys: [cart, shipping_address, customer_email, session_id, order_id]
INFO  - Executing intent: start_checkout with context keys: [cart, shipping_address, customer_email, ...]
DEBUG - Executing action: validate_cart
DEBUG - Executing action: calculate_totals
DEBUG - Executing action: create_payment_session
DEBUG - Executing action: redirect_to_payment
INFO  - Intent start_checkout executed successfully with 4 actions in 45ms
```

## 🧠 ACP Intelligence - No AI Required

### How ACP Provides "Intelligence":

1. **Context-Aware Decisions**: 
   - Checks cart contents before proceeding
   - Validates shipping addresses
   - Calculates different shipping costs based on location

2. **Conditional Logic**:
   - Free shipping for orders over $100
   - Different shipping rates for international orders
   - Stock availability checks

3. **Error Handling & Recovery**:
   - Graceful failure handling
   - Detailed error messages
   - Context preservation for retry scenarios

4. **Extensible Workflows**:
   - Easy to add new actions
   - Configurable through YAML
   - Modular action handlers

### Example of "Smart" Behavior:

```java
// In CalculateTotalsActionHandler
private BigDecimal calculateShippingCost(BigDecimal subtotal, Address address) {
    // Free shipping for orders over $100
    if (subtotal.compareTo(new BigDecimal("100")) >= 0) {
        return BigDecimal.ZERO;
    }
    
    BigDecimal baseCost = new BigDecimal("9.99");
    
    // International shipping surcharge
    if (!"US".equalsIgnoreCase(address.getCountry())) {
        baseCost = baseCost.add(new BigDecimal("15.00"));
    }
    
    return baseCost;
}
```

## 🔧 Customizing ACP Protocols

### 1. Modify Protocol Definition
Edit `src/main/resources/acp/acp_protocol.yaml`:

```yaml
intents:
  - name: start_checkout
    actions:
      - validate_cart
      - apply_discounts        # NEW ACTION
      - calculate_totals
      - create_payment_session
      - redirect_to_payment
```

### 2. Create New Action Handler
Create `ApplyDiscountsActionHandler.java`:

```java
@Component
public class ApplyDiscountsActionHandler implements ActionHandler {
    @Override
    public ActionResult execute(Map<String, Object> context) {
        // Your discount logic here
        return ActionResult.success("Discounts applied");
    }
    
    @Override
    public String getActionName() {
        return "apply_discounts";
    }
}
```

### 3. Restart Application
The ACP engine will automatically discover and register the new handler.

## 🎯 Key Takeaways

1. **No OpenAI/LLM Required**: ACP demonstrates intelligent behavior through well-designed protocols and business logic
2. **YAML-Configurable**: Easy to modify workflows without code changes
3. **Modular Architecture**: Action handlers can be added/removed independently
4. **Context-Aware**: Each action receives and can modify the execution context
5. **Comprehensive Logging**: Full visibility into the decision-making process
6. **Production-Ready Pattern**: Scalable architecture suitable for real ecommerce systems

The ACP system shows how "agentic" behavior can be achieved through structured protocols, conditional logic, and modular design - no AI APIs required!