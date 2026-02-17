package csd230.lab1.controllers;

import csd230.lab1.entities.BookEntity;
import csd230.lab1.entities.CartEntity;
import csd230.lab1.entities.OrderEntity;
import csd230.lab1.entities.ProductEntity;
import csd230.lab1.entities.UserEntity;
import csd230.lab1.repositories.BookRepository;
import csd230.lab1.repositories.CartEntityRepository;
import csd230.lab1.repositories.OrderEntityRepository;
import csd230.lab1.repositories.UserEntityRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.time.LocalDateTime;
import java.util.List;

@Tag(name = "Cart REST API", description = "JSON API for managing the current user's cart")
@RestController
@RequestMapping("/api/rest/cart")
@CrossOrigin(origins = "*")
public class CartRestController {

    private final CartEntityRepository cartRepository;
    private final BookRepository bookRepository;
    private final OrderEntityRepository orderRepository;
    private final UserEntityRepository userRepository;

    public CartRestController(
            CartEntityRepository cartRepository,
            BookRepository bookRepository,
            OrderEntityRepository orderRepository,
            UserEntityRepository userRepository
    ) {
        this.cartRepository = cartRepository;
        this.bookRepository = bookRepository;
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
    }

    // Helper method: get the current user's cart (create one if missing)
    private CartEntity getCartForCurrentUser(Principal principal) {
        if (principal == null) {
            throw new UnauthorizedCartAccessException();
        }

        String username = principal.getName();
        UserEntity user = userRepository.findByUsername(username);

        if (user == null) {
            // If principal exists but user doesn't exist in DB
            throw new UnauthorizedCartAccessException();
        }

        CartEntity cart = cartRepository.findByUser(user);

        if (cart == null) {
            cart = new CartEntity();
            cart.setUser(user);
            cartRepository.save(cart);
        }

        return cart;
    }

    @Operation(summary = "Get the current user's cart as JSON")
    @GetMapping
    public CartEntity viewCart(Principal principal) {
        return getCartForCurrentUser(principal);
    }

    @Operation(summary = "Add a book to the current user's cart")
    @PostMapping("/add/{bookId}")
    public CartEntity addToCart(@PathVariable Long bookId, Principal principal) {
        CartEntity cart = getCartForCurrentUser(principal);

        BookEntity book = bookRepository.findById(bookId)
                .orElseThrow(() -> new BookNotFoundException(bookId));

        cart.addProduct(book);
        return cartRepository.save(cart);
    }

    @Operation(summary = "Remove a book from the current user's cart")
    @DeleteMapping("/remove/{bookId}")
    public CartEntity removeFromCart(@PathVariable Long bookId, Principal principal) {
        CartEntity cart = getCartForCurrentUser(principal);

        BookEntity book = bookRepository.findById(bookId)
                .orElseThrow(() -> new BookNotFoundException(bookId));

        cart.getProducts().remove(book);
        return cartRepository.save(cart);
    }

    @Operation(summary = "Checkout the current user's cart and create an order")
    @PostMapping("/checkout")
    public OrderEntity checkout(Principal principal) {
        CartEntity cart = getCartForCurrentUser(principal);

        // If empty cart, treat as 404 or just return empty?
        // Here: throw CartNotFoundException with a message (still handled by CartNotFoundAdvice)
        if (cart.getProducts() == null || cart.getProducts().isEmpty()) {
            throw new CartNotFoundException("Cart is empty. Nothing to checkout.");
        }

        OrderEntity order = new OrderEntity();
        order.setOrderDate(LocalDateTime.now());

        double totalAmount = 0.0;
        boolean addedAny = false;


        for (ProductEntity p : List.copyOf(cart.getProducts())) {
            if (p instanceof BookEntity b) {
                if (b.getCopies() > 0) {
                    b.setCopies(b.getCopies() - 1);
                    bookRepository.save(b); // persist inventory update

                    totalAmount += b.getPrice();
                    order.addProduct(b);
                    addedAny = true;
                }
            }
        }

        if (!addedAny) {
            throw new CartNotFoundException("No available items to checkout (out of stock).");
        }

        order.setTotalAmount(totalAmount);
        OrderEntity savedOrder = orderRepository.save(order);

        cart.getProducts().clear();
        cartRepository.save(cart);

        return savedOrder;
    }
}
