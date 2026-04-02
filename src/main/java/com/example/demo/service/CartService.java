package com.example.demo.service;

import com.example.demo.model.CartItem;
import com.example.demo.model.Product;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class CartService {
    private static final String CART_SESSION_KEY = "cart";

    @SuppressWarnings("unchecked")
    private Map<Long, CartItem> getCart(HttpSession session) {
        Object cartObject = session.getAttribute(CART_SESSION_KEY);
        if (cartObject instanceof Map<?, ?> cartMap) {
            return (Map<Long, CartItem>) cartMap;
        }

        Map<Long, CartItem> cart = new LinkedHashMap<>();
        session.setAttribute(CART_SESSION_KEY, cart);
        return cart;
    }

    public void addToCart(HttpSession session, Product product, int quantity) {
        int safeQuantity = Math.max(quantity, 1);
        Map<Long, CartItem> cart = getCart(session);

        CartItem item = cart.get(product.getId());
        if (item == null) {
            item = new CartItem(product.getId(), product.getName(), product.getImage(), product.getPrice(), safeQuantity);
            cart.put(product.getId(), item);
        } else {
            item.setQuantity(item.getQuantity() + safeQuantity);
        }

        session.setAttribute(CART_SESSION_KEY, cart);
    }

    public List<CartItem> getCartItems(HttpSession session) {
        return new ArrayList<>(getCart(session).values());
    }

    public void updateQuantity(HttpSession session, Long productId, int quantity) {
        Map<Long, CartItem> cart = getCart(session);
        if (!cart.containsKey(productId)) {
            return;
        }

        if (quantity <= 0) {
            cart.remove(productId);
        } else {
            cart.get(productId).setQuantity(quantity);
        }
        session.setAttribute(CART_SESSION_KEY, cart);
    }

    public void removeFromCart(HttpSession session, Long productId) {
        Map<Long, CartItem> cart = getCart(session);
        cart.remove(productId);
        session.setAttribute(CART_SESSION_KEY, cart);
    }

    public int getTotalQuantity(HttpSession session) {
        return getCart(session).values().stream()
                .mapToInt(CartItem::getQuantity)
                .sum();
    }

    public long getTotalAmount(HttpSession session) {
        return getCart(session).values().stream()
                .mapToLong(CartItem::getSubtotal)
                .sum();
    }
}
