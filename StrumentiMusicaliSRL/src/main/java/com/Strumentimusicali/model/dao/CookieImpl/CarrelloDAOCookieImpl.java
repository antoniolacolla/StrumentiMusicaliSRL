// Definizione del package: implementazioni concrete del Livello DAO
package com.Strumentimusicali.model.dao.CookieImpl;

// Importazione dell'interfaccia contrattuale
import com.Strumentimusicali.model.dao.CarrelloDAO;

// Importazioni delle API Jakarta per la manipolazione degli header HTTP
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

// Strutture dati Java nativi
import java.util.HashMap;
import java.util.Map;

/**
 * Implementazione concreta dell'interfaccia CarrelloDAO basata su Cookie HTTP.
 * Garantisce la persistenza del carrello lato Client (Client-Side State Management),
 * permettendo di mantenere lo stato in un'architettura intrinsecamente stateless.
 */
public class CarrelloDAOCookieImpl implements CarrelloDAO {

    /* * ====================================================================
     * COSTANTI DI SERIALIZZAZIONE (Custom Protocol)
     * Poiché i Cookie accettano esclusivamente stringhe di testo semplice,
     * è necessario definire un micro-protocollo di serializzazione per
     * mappare una struttura dati complessa (Map<Integer, Integer>) in stringa.
     * ==================================================================== */
    private static final String CART_COOKIE_NAME = "carrello";

    // Delimitatore primario: separa i diversi item del carrello (Record)
    private static final String COOKIE_DELIMITER = "#";

    // Delimitatore secondario: separa l'ID del prodotto dalla sua Quantità (Campi)
    private static final String ITEM_DELIMITER = ":";

    // Riferimenti ai flussi HTTP necessari per leggere e scrivere i Cookie
    private HttpServletRequest request;
    private HttpServletResponse response;

    /* * Costruttore: riceve l'Environment HTTP dalla DAOFactory.
     * A differenza di un DAO JDBC che riceve una Connection,
     * questo DAO necessita di request e response.
     */
    public CarrelloDAOCookieImpl(HttpServletRequest request, HttpServletResponse response) {
        this.request = request;
        this.response = response;
    }

    /* * ====================================================================
     * AZIONE: AGGIUNTA PRODOTTO
     * ==================================================================== */
    @Override
    public void aggiungiProdotto(int idProdotto, int quantita) {
        // 1. Deserializza lo stato attuale dal browser
        Map<Integer, Integer> cartItems = getProdottiCarrello();

        // 2. Aggiorna lo stato in memoria.
        // getOrDefault previene eccezioni NullPointer se il prodotto è nuovo.
        cartItems.put(idProdotto, cartItems.getOrDefault(idProdotto, 0) + quantita);

        // 3. Riserializza il nuovo stato e lo invia al client
        salvaCarrello(cartItems);
    }

    /* * ====================================================================
     * AZIONE: RECUPERO CARRELLO (Fase di Deserializzazione / Unmarshalling)
     * Trasforma la stringa testuale del Cookie nella struttura dati Java (Map).
     * ==================================================================== */
    @Override
    public Map<Integer, Integer> getProdottiCarrello() {
        Map<Integer, Integer> cartItems = new HashMap<>();

        // Estrae l'array di tutti i Cookie inviati dal client in questa richiesta
        Cookie[] cookies = request.getCookies();

        // Controllo di guardia: il client potrebbe non aver inviato alcun cookie
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                // Ricerca lineare per identificare il cookie di pertinenza ("carrello")
                if (CART_COOKIE_NAME.equals(cookie.getName()) && cookie.getValue() != null && !cookie.getValue().isEmpty()) {

                    /* * PROCESSO DI PARSING (es. payload in ingresso: "1:2#5:1")
                     * 1. Primo split per ottenere un array di record (es. ["1:2", "5:1"])
                     */
                    String[] items = cookie.getValue().split(COOKIE_DELIMITER);

                    for (String item : items) {
                        // 2. Secondo split per dividere ID e Quantità (es. ["1", "2"])
                        String[] parts = item.split(ITEM_DELIMITER);

                        // Controllo di integrità del dato (evita eccezioni su stringhe malformate)
                        if (parts.length == 2) {
                            try {
                                // Casting da String a Integer e popolamento della mappa
                                cartItems.put(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]));
                            } catch (NumberFormatException e) {
                                // Se il cookie è stato manomesso dall'utente con lettere anziché numeri, lo ignora
                            }
                        }
                    }
                }
            }
        }
        return cartItems; // Ritorna il Modello ricostruito
    }

    /* * ====================================================================
     * AZIONE: DIMINUISCI QUANTITÀ
     * ==================================================================== */
    @Override
    public Map<Integer, Integer> diminuisciQuantitaProdotto(int idProdotto, HttpServletRequest request, HttpServletResponse response) {
        Map<Integer, Integer> carrello = getProdottiCarrello();

        if (carrello.containsKey(idProdotto)) {
            int quantitaAttuale = carrello.get(idProdotto);
            if (quantitaAttuale > 1) {
                // Decremento standard
                carrello.put(idProdotto, quantitaAttuale - 1);
            } else {
                // Regola di business: se la quantità scende sotto 1, l'item viene rimosso dalla collezione
                carrello.remove(idProdotto);
            }
            salvaCarrello(carrello);
        }
        return carrello;
    }

    /* * ====================================================================
     * AZIONE: AUMENTA QUANTITÀ
     * ==================================================================== */
    @Override
    public Map<Integer, Integer> aumentaQuantitaProdotto(int idProdotto, HttpServletRequest request, HttpServletResponse response) {
        Map<Integer, Integer> carrello = getProdottiCarrello();
        if (carrello.containsKey(idProdotto)) {
            carrello.put(idProdotto, carrello.get(idProdotto) + 1);
            salvaCarrello(carrello);
        }
        return carrello;
    }

    /* * ====================================================================
     * METODO HELPER: SALVATAGGIO (Fase di Serializzazione / Marshalling)
     * Compone la mappa Java in una stringa di testo e inietta il Cookie
     * negli header della risposta HTTP.
     * ==================================================================== */
    private void salvaCarrello(Map<Integer, Integer> cart) {
        /* * Ottimizzazione delle performance: l'uso di StringBuilder
         * Previene la creazione di multipli oggetti String in memoria (overhead del Garbage Collector)
         * durante le operazioni di concatenazione nei cicli.
         */
        StringBuilder cartValue = new StringBuilder();

        // Cicla l'intera Mappa e costruisce il payload
        for (Map.Entry<Integer, Integer> entry : cart.entrySet()) {
            if (cartValue.length() > 0) {
                // Aggiunge il separatore di record solo tra un elemento e l'altro
                cartValue.append(COOKIE_DELIMITER);
            }
            // Appende l'ID, i due punti, e la Quantità
            cartValue.append(entry.getKey()).append(ITEM_DELIMITER).append(entry.getValue());
        }

        // Instanziazione dell'oggetto Cookie nativo di Jakarta
        Cookie cartCookie = new Cookie(CART_COOKIE_NAME, cartValue.toString());

        // Imposta il Time-to-Live (TTL). 60*60*24*7 = 604800 secondi = 7 giorni.
        cartCookie.setMaxAge(60 * 60 * 24 * 7);

        // Imposta il perimetro di validità (scope) del cookie sull'intero dominio web
        cartCookie.setPath("/");

        // Inietta materialmente il costrutto nell'header HTTP "Set-Cookie" della response
        response.addCookie(cartCookie);
    }
}