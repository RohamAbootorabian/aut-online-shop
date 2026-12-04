package ir.aut.shop.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ir.aut.shop.model.Address;
import ir.aut.shop.model.Category;
import ir.aut.shop.model.Email;
import ir.aut.shop.model.Money;
import ir.aut.shop.model.Order;
import ir.aut.shop.model.OrderStatus;
import ir.aut.shop.model.Payment;
import ir.aut.shop.model.PaymentStatus;
import ir.aut.shop.model.PhoneNumber;
import ir.aut.shop.model.PostalCode;
import ir.aut.shop.model.Product;
import ir.aut.shop.model.Quantity;
import ir.aut.shop.model.StockCount;
import ir.aut.shop.model.User;
import ir.aut.shop.repository.memory.InMemoryCartRepository;
import ir.aut.shop.repository.memory.InMemoryCategoryRepository;
import ir.aut.shop.repository.memory.InMemoryOrderRepository;
import ir.aut.shop.repository.memory.InMemoryPaymentRepository;
import ir.aut.shop.repository.memory.InMemoryProductRepository;
import ir.aut.shop.repository.memory.InMemoryReviewRepository;
import ir.aut.shop.repository.memory.InMemoryUserRepository;
import ir.aut.shop.service.sorting.SortStrategies;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

/**
 * Builds the exact moment drawn in docs/diagrams/02-object-diagram.puml and checks every
 * value the diagram shows.
 *
 * <p>An object diagram is a claim about what the running program holds. Writing it as a
 * test is what keeps that claim true: if the shipping fee, the checkout steps or the
 * stock rules change, this fails, and the diagram has to be redrawn to match.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@DisplayName("The object diagram shows a state the code really produces")
class ObjectDiagramSnapshotTest {

    private User sara;
    private Address home;
    private Product cleanCode;
    private Product ddd;
    private CartService carts;
    private Order order;
    private Payment firstAttempt;

    @BeforeAll
    void reproduceTheDiagram() {
        var products = new InMemoryProductRepository();
        var categories = new InMemoryCategoryRepository();
        var users = new InMemoryUserRepository();
        var access = new AccessPolicy();

        UserService userService = new UserService(users);
        AddressService addresses = new AddressService(users);
        carts = new CartService(new InMemoryCartRepository(), products);
        OrderService orders = new OrderService(new InMemoryOrderRepository(), users, products,
                carts, access);
        ReviewService reviews = new ReviewService(new InMemoryReviewRepository(), orders);
        new CatalogService(products, categories, reviews, SortStrategies.standard());
        SimulatedPaymentGateway gateway = new SimulatedPaymentGateway();
        PaymentService payments = new PaymentService(new InMemoryPaymentRepository(), orders,
                gateway);
        ProductAdminService admin = new ProductAdminService(products, categories, access);

        // The two books Main.seedShop puts on the shelf.
        User manager = userService.registerAdmin(new Email("admin@shop.ir"),
                new PhoneNumber("09120000000"), "Shop Manager", "admin123");
        Category books = admin.createCategory(manager, "Books");
        cleanCode = admin.createProduct(manager, "Clean Code", "a book", Money.of("950000"),
                new StockCount(12), books.id(), "Prentice Hall");
        ddd = admin.createProduct(manager, "Domain-Driven Design", "a book",
                Money.of("1250000"), new StockCount(7), books.id(), "Addison-Wesley");

        // 1. Sara signs up and adds a home address.
        sara = userService.signUp(new Email("sara@shop.ir"), new PhoneNumber("09121112233"),
                "Sara Ahmadi", "secret123");
        home = addresses.addAddress(sara.id(), "Sara Ahmadi", new PhoneNumber("09121112233"),
                "Iran", "Tehran", "Valiasr St, No. 1", new PostalCode("1234567890"), "home");

        // 2. Two of one book, one of the other.
        carts.addToCart(sara.id(), cleanCode.id(), new Quantity(2));
        carts.addToCart(sara.id(), ddd.id(), new Quantity(1));

        // 3. Checkout.  4. The gateway refuses.
        order = orders.startCheckout(sara.id(), home.id());
        gateway.refuseEverything("Insufficient funds");
        firstAttempt = payments.pay(order.id(), sara.id());
    }

    @Test
    @DisplayName("saraCart is empty, because checkout clears it")
    void cartIsEmpty() {
        assertTrue(carts.cartOf(sara.id()).isEmpty());
        assertEquals(Money.of("0"), carts.cartOf(sara.id()).itemsSubtotal());
    }

    @Test
    @DisplayName("The stock went 12 → 10 and 7 → 6, and the sales were recorded")
    void stockAndSales() {
        assertEquals(new StockCount(10), cleanCode.stock());
        assertEquals(2, cleanCode.timesSold());
        assertEquals(new StockCount(6), ddd.stock());
        assertEquals(1, ddd.timesSold());
    }

    @Test
    @DisplayName("order77 holds 3,150,000 of items, 50,000 of shipping, 3,200,000 in all")
    void orderAmounts() {
        assertEquals(Money.of("3150000"), order.itemsSubtotal());
        assertEquals(Money.of("50000"), order.shippingFee());
        assertEquals(Money.of("3200000"), order.totalAmount());
        assertEquals(2, order.lines().size());
    }

    @Test
    @DisplayName("The order is still AWAITING_PAYMENT after the refusal")
    void orderStillPayable() {
        assertEquals(OrderStatus.AWAITING_PAYMENT, order.status());
        assertTrue(order.isPayable());
    }

    @Test
    @DisplayName("firstAttempt is FAILED, for the full total, with no reference")
    void failedAttempt() {
        assertEquals(PaymentStatus.FAILED, firstAttempt.status());
        assertEquals(Money.of("3200000"), firstAttempt.amount());
        assertNull(firstAttempt.gatewayReference());
        assertFalse(firstAttempt.isSuccessful());
    }

    @Test
    @DisplayName("shipTo is a separate copy of home, not the same object")
    void shippingAddressIsACopy() {
        assertNotSame(home, order.shippingAddress());
        assertEquals(home.city(), order.shippingAddress().city());
        assertEquals(home.postalCode(), order.shippingAddress().postalCode());
    }
}
