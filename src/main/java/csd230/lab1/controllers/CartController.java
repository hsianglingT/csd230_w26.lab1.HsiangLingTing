package csd230.lab1.controllers;

import csd230.lab1.entities.*;
import csd230.lab1.repositories.BookRepository;
import csd230.lab1.repositories.CartEntityRepository;
import csd230.lab1.repositories.OrderEntityRepository;
import csd230.lab1.repositories.UserEntityRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.security.Principal;
import java.time.LocalDateTime;
import java.util.List;

@Controller
@RequestMapping("/cart")
public class CartController {
    @Autowired
    private CartEntityRepository cartRepository;
    @Autowired
    private BookRepository bookRepository;
    @Autowired
    private OrderEntityRepository orderRepository;

    @Autowired
    private UserEntityRepository userRepository; // Inject this!
    // Helper method to get the current user's cart
    private CartEntity getCartForCurrentUser(Principal principal) {
        // 1. Get username from security context
        String username = principal.getName();
        // 2. Find User in DB
        UserEntity user = userRepository.findByUsername(username);

        // 3. Find Cart for this User
        CartEntity cart = cartRepository.findByUser(user);

        // 4. If no cart exists, create one and link it to the user
        if (cart == null) {
            cart = new CartEntity();
            cart.setUser(user);
            cartRepository.save(cart);
        }
        return cart;
    }


    // 1. View the contents of the cart
    @GetMapping
    public String viewCart(Model model, Principal principal) {
        CartEntity cart = getCartForCurrentUser(principal);
        model.addAttribute("cart", cart);
        return "cartDetails";
    }

    // 2. Add a specific book to the cart
//    @GetMapping("/add/{bookId}")
//    public String addToCart(@PathVariable Long bookId, Principal principal) {
//        CartEntity cart = getCartForCurrentUser(principal);
//        BookEntity book = bookRepository.findById(bookId).orElse(null);
//        if (book != null) {
//            cart.addProduct(book);
//            cartRepository.save(cart);
//        }
//        return "redirect:/books";
//    }
    @GetMapping("/add/{bookId}")
    public String addToCart(@PathVariable Long bookId) {
        // Find the first available cart
        CartEntity cart = cartRepository.findAll().stream().findFirst().orElse(null);
        BookEntity book = bookRepository.findById(bookId).orElse(null);

        if (cart != null && book != null) {
            cart.addProduct(book);
            cartRepository.save(cart);
        }
        return "redirect:/books";
    }

    // 3. Remove item from cart
    @GetMapping("/remove/{bookId}")
    public String removeFromCart(@PathVariable Long bookId, Principal principal) {
        CartEntity cart = getCartForCurrentUser(principal);
        BookEntity book = bookRepository.findById(bookId).orElse(null);

        if (book != null) {
            cart.getProducts().remove(book);
            cartRepository.save(cart);
        }
        return "redirect:/cart";
    }


    // 4. Checkout the cart and create an order NOTE. In template, form method="post"
    @PostMapping("/checkout")
    public String checkout(Principal principal) {
        CartEntity cart = getCartForCurrentUser(principal);

        OrderEntity order = new OrderEntity();
        order.setOrderDate(LocalDateTime.now());

        double totalAmount = 0.0;
        boolean addedAny = false;

        for (ProductEntity p : List.copyOf(cart.getProducts())) {
            if (p instanceof BookEntity b && b.getCopies() > 0) {
                b.setCopies(b.getCopies() - 1);
                totalAmount += b.getPrice();
                order.addProduct(b);
                addedAny = true;
            }
        }

        if (!addedAny) {
            return "redirect:/cart";
        }

        order.setTotalAmount(totalAmount);
        orderRepository.save(order);

        cart.getProducts().clear();
        cartRepository.save(cart);

        return "redirect:/order";
    }

}

