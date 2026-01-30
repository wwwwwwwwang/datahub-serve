---
name: architecture-patterns
description: Master proven backend architecture patterns including Clean Architecture, Hexagonal Architecture, and Domain-Driven Design to build maintainable, testable, and scalable systems.
source: wshobson/agents
---

# Architecture Patterns

Master proven backend architecture patterns including Clean Architecture, Hexagonal Architecture, and Domain-Driven Design to build maintainable, testable, and scalable systems.

## When to Use This Skill

- Designing new backend systems from scratch
- Refactoring monolithic applications for better maintainability
- Establishing architecture standards for your team
- Migrating from tightly coupled to loosely coupled architectures
- Implementing domain-driven design principles
- Creating testable and mockable codebases
- Planning microservices decomposition

## Core Concepts

### 1. Clean Architecture (Uncle Bob)

**Layers (dependency flows inward):**
- **Entities**: Core business models
- **Use Cases**: Application business rules
- **Interface Adapters**: Controllers, presenters, gateways
- **Frameworks & Drivers**: UI, database, external services

**Key Principles:**
- Dependencies point inward
- Inner layers know nothing about outer layers
- Business logic independent of frameworks
- Testable without UI, database, or external services

### 2. Hexagonal Architecture (Ports and Adapters)

**Components:**
- **Domain Core**: Business logic
- **Ports**: Interfaces defining interactions
- **Adapters**: Implementations of ports (database, REST, message queue)

**Benefits:**
- Swap implementations easily (mock for testing)
- Technology-agnostic core
- Clear separation of concerns

### 3. Domain-Driven Design (DDD)

**Strategic Patterns:**
- **Bounded Contexts**: Separate models for different domains
- **Context Mapping**: How contexts relate
- **Ubiquitous Language**: Shared terminology

**Tactical Patterns:**
- **Entities**: Objects with identity
- **Value Objects**: Immutable objects defined by attributes
- **Aggregates**: Consistency boundaries
- **Repositories**: Data access abstraction
- **Domain Events**: Things that happened

## Clean Architecture Pattern (Spring Boot)

### Directory Structure

```
src/main/java/net/qrxa/
├── domain/                    # Entities & business rules
│   ├── entity/                # 核心实体
│   │   ├── User.java
│   │   └── Order.java
│   ├── valueobject/           # 值对象
│   │   ├── Email.java
│   │   └── Money.java
│   └── repository/            # Repository 接口 (Ports)
│       ├── UserRepository.java
│       └── OrderRepository.java
├── application/               # Use Cases / Application Services
│   ├── service/
│   │   ├── UserService.java
│   │   └── OrderService.java
│   └── dto/                   # Data Transfer Objects
│       ├── CreateUserRequest.java
│       └── UserResponse.java
├── infrastructure/            # Adapters
│   ├── persistence/           # Database implementations
│   │   ├── mapper/            # MyBatis Mappers
│   │   └── repository/        # Repository implementations
│   ├── web/                   # Controllers
│   │   └── controller/
│   └── external/              # External service adapters
│       ├── payment/
│       └── notification/
└── framework/                 # Framework configurations
    ├── config/
    ├── security/
    └── common/
```

### Implementation Example

```java
// domain/entity/User.java - Core entity (no framework dependencies)
@Data
@NoArgsConstructor
public class User {
    private Long id;
    private String email;
    private String name;
    private LocalDateTime createdAt;
    private boolean isActive = true;

    /**
     * 业务规则：用户停用
     */
    public void deactivate() {
        this.isActive = false;
    }

    /**
     * 业务规则：活跃用户可以下单
     */
    public boolean canPlaceOrder() {
        return this.isActive;
    }
}

// domain/repository/UserRepository.java - Port (interface)
public interface UserRepository {
    Optional<User> findById(Long id);
    Optional<User> findByEmail(String email);
    User save(User user);
    void delete(Long id);
}

// application/service/UserService.java - Use Case
@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;

    public UserResponse createUser(CreateUserRequest request) {
        // 业务验证
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new BusinessException("邮箱已存在");
        }

        // 创建实体
        User user = new User();
        user.setEmail(request.getEmail());
        user.setName(request.getName());
        user.setCreatedAt(LocalDateTime.now());
        user.setActive(true);

        // 持久化
        User savedUser = userRepository.save(user);
        return UserResponse.from(savedUser);
    }
}

// infrastructure/persistence/repository/UserRepositoryImpl.java - Adapter
@Repository
@RequiredArgsConstructor
public class UserRepositoryImpl implements UserRepository {
    private final UserMapper userMapper;

    @Override
    public Optional<User> findById(Long id) {
        return Optional.ofNullable(userMapper.selectById(id));
    }

    @Override
    public Optional<User> findByEmail(String email) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getEmail, email);
        return Optional.ofNullable(userMapper.selectOne(wrapper));
    }

    @Override
    public User save(User user) {
        if (user.getId() == null) {
            userMapper.insert(user);
        } else {
            userMapper.updateById(user);
        }
        return user;
    }

    @Override
    public void delete(Long id) {
        userMapper.deleteById(id);
    }
}

// infrastructure/web/controller/UserController.java - Controller
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;

    @PostMapping
    public R<UserResponse> createUser(@RequestBody @Valid CreateUserRequest request) {
        // Controller 只处理 HTTP 关注点
        return R.ok(userService.createUser(request));
    }
}
```

## Hexagonal Architecture Pattern

```java
// Ports (interfaces)
public interface PaymentGatewayPort {
    PaymentResult charge(Money amount, String customerId);
}

public interface NotificationPort {
    void send(String to, String subject, String body);
}

// Domain Service (uses ports)
@Service
@RequiredArgsConstructor
public class OrderDomainService {
    private final OrderRepository orderRepository;
    private final PaymentGatewayPort paymentGateway;
    private final NotificationPort notificationService;

    public OrderResult placeOrder(Order order) {
        // 业务逻辑
        if (!order.isValid()) {
            return OrderResult.failure("订单无效");
        }

        // 使用 ports (接口)
        PaymentResult payment = paymentGateway.charge(
            order.getTotal(),
            order.getCustomerId()
        );

        if (!payment.isSuccess()) {
            return OrderResult.failure("支付失败");
        }

        order.markAsPaid();
        Order savedOrder = orderRepository.save(order);

        notificationService.send(
            order.getCustomerEmail(),
            "订单确认",
            "您的订单 " + order.getId() + " 已确认"
        );

        return OrderResult.success(savedOrder);
    }
}

// Adapters (implementations)
@Component
public class StripePaymentAdapter implements PaymentGatewayPort {
    private final StripeClient stripeClient;

    @Override
    public PaymentResult charge(Money amount, String customerId) {
        try {
            // 调用 Stripe API
            return PaymentResult.success(transactionId);
        } catch (StripeException e) {
            return PaymentResult.failure(e.getMessage());
        }
    }
}

// Test adapter (for unit testing)
public class MockPaymentAdapter implements PaymentGatewayPort {
    @Override
    public PaymentResult charge(Money amount, String customerId) {
        return PaymentResult.success("mock-123");
    }
}
```

## Domain-Driven Design Pattern

```java
// Value Object (immutable)
@Value
public class Email {
    String value;

    public Email(String value) {
        if (!value.contains("@")) {
            throw new IllegalArgumentException("无效的邮箱格式");
        }
        this.value = value.toLowerCase();
    }
}

@Value
public class Money {
    BigDecimal amount;
    String currency;

    public Money add(Money other) {
        if (!this.currency.equals(other.currency)) {
            throw new IllegalArgumentException("货币类型不匹配");
        }
        return new Money(this.amount.add(other.amount), this.currency);
    }
}

// Entity (with identity)
public class Order {
    private Long id;
    private Customer customer;
    private List<OrderItem> items = new ArrayList<>();
    private OrderStatus status = OrderStatus.PENDING;
    private List<DomainEvent> events = new ArrayList<>();

    public void addItem(Product product, int quantity) {
        OrderItem item = new OrderItem(product, quantity);
        this.items.add(item);
        this.events.add(new ItemAddedEvent(this.id, item));
    }

    public Money getTotal() {
        return items.stream()
            .map(OrderItem::getSubtotal)
            .reduce(Money.ZERO, Money::add);
    }

    public void submit() {
        if (items.isEmpty()) {
            throw new BusinessException("无法提交空订单");
        }
        if (status != OrderStatus.PENDING) {
            throw new BusinessException("订单已提交");
        }
        this.status = OrderStatus.SUBMITTED;
        this.events.add(new OrderSubmittedEvent(this.id));
    }
}

// Aggregate (consistency boundary)
public class Customer {
    private Long id;
    private Email email;
    private List<Address> addresses = new ArrayList<>();

    public void addAddress(Address address) {
        if (addresses.size() >= 5) {
            throw new BusinessException("最多允许5个地址");
        }
        addresses.add(address);
    }

    public Optional<Address> getPrimaryAddress() {
        return addresses.stream()
            .filter(Address::isPrimary)
            .findFirst();
    }
}

// Domain Event
@Value
public class OrderSubmittedEvent implements DomainEvent {
    Long orderId;
    LocalDateTime occurredAt = LocalDateTime.now();
}
```

## Best Practices

1. **Dependency Rule**: Dependencies always point inward
2. **Interface Segregation**: Small, focused interfaces
3. **Business Logic in Domain**: Keep frameworks out of core
4. **Test Independence**: Core testable without infrastructure
5. **Bounded Contexts**: Clear domain boundaries
6. **Ubiquitous Language**: Consistent terminology
7. **Thin Controllers**: Delegate to use cases
8. **Rich Domain Models**: Behavior with data

## Common Pitfalls

- **Anemic Domain**: Entities with only data, no behavior
- **Framework Coupling**: Business logic depends on frameworks
- **Fat Controllers**: Business logic in controllers
- **Repository Leakage**: Exposing ORM objects
- **Missing Abstractions**: Concrete dependencies in core
- **Over-Engineering**: Clean architecture for simple CRUD

## Resources

- [Clean Architecture (Uncle Bob)](https://blog.cleancoder.com/uncle-bob/2012/08/13/the-clean-architecture.html)
- [Hexagonal Architecture](https://alistair.cockburn.us/hexagonal-architecture/)
- [Domain-Driven Design (Eric Evans)](https://domainlanguage.com/ddd/)
