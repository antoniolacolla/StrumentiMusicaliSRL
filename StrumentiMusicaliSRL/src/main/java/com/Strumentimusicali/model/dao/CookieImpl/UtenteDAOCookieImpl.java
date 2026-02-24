package com.Strumentimusicali.model.dao.CookieImpl;

import com.Strumentimusicali.model.dao.UtenteDAO;
import com.Strumentimusicali.model.mo.Utente;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.List;

public class UtenteDAOCookieImpl implements UtenteDAO {

    private HttpServletRequest request;
    private HttpServletResponse response;

    public UtenteDAOCookieImpl(HttpServletRequest request, HttpServletResponse response) {
        this.request = request;
        this.response = response;
    }

    @Override
    public Utente findLoggedUtente() {
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if (cookie.getName().equals("emailUtente")) {
                    Utente utente = new Utente();
                    utente.setEmail(cookie.getValue());
                    return utente;
                }
            }
        }
        return null;
    }

    @Override
    public void delete(Utente utente) {
        Cookie cookie = new Cookie("emailUtente", "");
        cookie.setMaxAge(0);
        cookie.setPath("/");
        response.addCookie(cookie);
    }

    // --- METODI DEL CONTRATTO (NON SUPPORTATI SUI COOKIE) ---
    @Override
    public Utente findById(int id) { throw new UnsupportedOperationException("Non supportato dai Cookie"); }

    @Override
    public Utente findByEmail(String email) { throw new UnsupportedOperationException("Non supportato dai Cookie"); }

    @Override
    public Utente create(String nome, String cognome, String email, String password, String ruolo) { throw new UnsupportedOperationException("Non supportato dai Cookie"); }

    @Override
    public List<Utente> findAll() { throw new UnsupportedOperationException("Non supportato dai Cookie"); }

    @Override
    public void update(Utente utente) { throw new UnsupportedOperationException("Non supportato dai Cookie"); }

    @Override
    public void cambiaRuolo(int id, String nuovoRuolo) { throw new UnsupportedOperationException("Non supportato dai Cookie"); }

    @Override
    public void cambiaStatoBlocco(int id, boolean bloccato) { throw new UnsupportedOperationException("Non supportato dai Cookie"); }
}