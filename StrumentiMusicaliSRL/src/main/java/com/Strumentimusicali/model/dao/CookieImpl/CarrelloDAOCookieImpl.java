package com.Strumentimusicali.model.dao.CookieImpl;

import com.Strumentimusicali.model.dao.CarrelloDAO;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.util.HashMap;
import java.util.Map;

public class CarrelloDAOCookieImpl implements CarrelloDAO {
    private static final String CART_COOKIE_NAME = "carrello";
    private static final String COOKIE_DELIMITER = "#";
    private static final String ITEM_DELIMITER = ":";

    HttpServletRequest request;
    HttpServletResponse response;

    public CarrelloDAOCookieImpl(HttpServletRequest request, HttpServletResponse response) {
        this.request = request;
        this.response = response;
    }

    @Override
    public void aggiungiProdotto(int idProdotto, int quantita) {
        Map<Integer, Integer> cartItems = getProdottiCarrello();
        cartItems.put(idProdotto, cartItems.getOrDefault(idProdotto, 0) + quantita);
        salvaCarrello(cartItems);
    }

    @Override
    public Map<Integer, Integer> getProdottiCarrello() {
        Map<Integer, Integer> cartItems = new HashMap<>();
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if (CART_COOKIE_NAME.equals(cookie.getName())) {
                    String[] items = cookie.getValue().split(COOKIE_DELIMITER);
                    for (String item : items) {
                        if (item.isEmpty()) continue;
                        String[] parts = item.split(ITEM_DELIMITER);
                        try {
                            int productId = Integer.parseInt(parts[0]);
                            int quantity = Integer.parseInt(parts[1]);
                            cartItems.put(productId, quantity);
                        } catch (NumberFormatException e) {
                            // Ignora elementi malformati
                        }
                    }
                }
            }
        }
        return cartItems;
    }

    @Override
    public Map<Integer, Integer> diminuisciQuantitaProdotto(int idProdotto, HttpServletRequest request, HttpServletResponse response) {
        Map<Integer, Integer> carrello = getProdottiCarrello();
        if (carrello.containsKey(idProdotto)) {
            int quantitaAttuale = carrello.get(idProdotto);
            if (quantitaAttuale > 1) {
                carrello.put(idProdotto, quantitaAttuale - 1);
            } else {
                carrello.remove(idProdotto);
            }
            salvaCarrello(carrello);
        }
        return carrello;
    }

    @Override
    public Map<Integer, Integer> aumentaQuantitaProdotto(int idProdotto, HttpServletRequest request, HttpServletResponse response) {
        Map<Integer, Integer> carrello = getProdottiCarrello();
        if (carrello.containsKey(idProdotto)) {
            carrello.put(idProdotto, carrello.get(idProdotto) + 1);
            salvaCarrello(carrello);
        }
        return carrello;
    }

    private void salvaCarrello(Map<Integer, Integer> cart) {
        StringBuilder cartValue = new StringBuilder();
        for (Map.Entry<Integer, Integer> entry : cart.entrySet()) {
            if (cartValue.length() > 0) {
                cartValue.append(COOKIE_DELIMITER);
            }
            cartValue.append(entry.getKey()).append(ITEM_DELIMITER).append(entry.getValue());
        }

        Cookie cartCookie = new Cookie(CART_COOKIE_NAME, cartValue.toString());
        cartCookie.setMaxAge(60 * 60 * 24); // Scade in 24 ore
        cartCookie.setPath("/");
        response.addCookie(cartCookie);
    }
}