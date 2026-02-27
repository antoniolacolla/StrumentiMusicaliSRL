package com.Strumentimusicali.model.mo;

import java.util.Objects;

/**
 * Entità di dominio che rappresenta un prodotto (Strumento Musicale).
 * Implementa le regole di Object Identity (equals/hashCode) basate sulla Primary Key.
 */
public class Strumento {

    // Attributi che mappano le colonne della tabella relazionale 'strumento'
    private int id;
    private String nome;
    private String marca;
    private String categoria;
    private String descrizione;
    private double prezzo;
    private int quantitaDisponibile;
    private String urlImmagine;
    private boolean inVetrina;
    private boolean attivo;

    // Costruttore vuoto di default (Standard JavaBean)
    public Strumento() {}

    /* * ====================================================================
     * METODI ACCESSORI (GETTER E SETTER)
     * ==================================================================== */

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getMarca() { return marca; }
    public void setMarca(String marca) { this.marca = marca; }

    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }

    public String getDescrizione() { return descrizione; }
    public void setDescrizione(String descrizione) { this.descrizione = descrizione; }

    public double getPrezzo() { return prezzo; }
    public void setPrezzo(double prezzo) { this.prezzo = prezzo; }

    public int getQuantitaDisponibile() { return quantitaDisponibile; }
    public void setQuantitaDisponibile(int quantitaDisponibile) { this.quantitaDisponibile = quantitaDisponibile; }

    public String getUrlImmagine() { return urlImmagine; }
    public void setUrlImmagine(String urlImmagine) { this.urlImmagine = urlImmagine; }

    public boolean isInVetrina() { return inVetrina; }
    public void setInVetrina(boolean inVetrina) { this.inVetrina = inVetrina; }

    public boolean isAttivo() { return attivo; }
    public void setAttivo(boolean attivo) { this.attivo = attivo; }

    /* * ====================================================================
     * CONTRATTO DELL'OBJECT IDENTITY (equals e hashCode)
     * ==================================================================== */

    /**
     * Sovrascrittura del metodo equals().
     * Istruisce la JVM a considerare identici due strumenti se e solo se
     * condividono la stessa Primary Key (id), indipendentemente dall'area di memoria.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Strumento strumento = (Strumento) o;
        return id == strumento.id;
    }

    /**
     * Sovrascrittura del metodo hashCode().
     * Genera un intero univoco basato sulla Primary Key (id) per il corretto
     * posizionamento all'interno di collezioni basate su Hash (es. la Map del Carrello).
     */
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}