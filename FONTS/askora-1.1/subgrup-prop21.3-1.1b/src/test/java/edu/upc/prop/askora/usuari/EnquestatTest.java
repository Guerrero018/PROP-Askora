package edu.upc.prop.askora.usuari;

import edu.upc.prop.askora.domini.usuari.Enquestat;
import edu.upc.prop.askora.domini.usuari.ExcAtributBuit;
import edu.upc.prop.askora.domini.usuari.ExcAtributInvalid;
import org.junit.Test;

import java.time.LocalDate;

import static org.junit.Assert.*;

public class EnquestatTest {

    @Test
    public void aceptaHMayusYMinuscula() {
        Enquestat e = new Enquestat("usuari1", "pwd123", "h",
                LocalDate.of(2000,1,1), "Barcelona");
        assertEquals("H", e.getGenere());

        e.setGenere("H");
        assertEquals("H", e.getGenere());
    }

    @Test
    public void aceptaDMayusYMinuscula() {
        Enquestat e = new Enquestat("usuari2", "pwd123", "d",
                LocalDate.of(2000,1,1), "Barcelona");
        assertEquals("D", e.getGenere());
    }

    @Test(expected = ExcAtributInvalid.class)
    public void rechazaGeneroVacioEnConstructor() {
        new Enquestat("u3", "pwd", "",
                LocalDate.of(2000,1,1), "BCN");
    }

    @Test(expected = ExcAtributInvalid.class)
    public void rechazaGeneroNuloEnConstructor() {
        new Enquestat("u4", "pwd", null,
                LocalDate.of(2000,1,1), "BCN");
    }

    @Test(expected = ExcAtributInvalid.class)
    public void rechazaGeneroDistintoDeHyDEnConstructor() {
        new Enquestat("u5", "pwd", "X",
                LocalDate.of(2000,1,1), "BCN");
    }

    @Test(expected = ExcAtributInvalid.class)
    public void rechazaFechaFuturaEnConstructor() {
        new Enquestat("u6", "pwd", "H",
                LocalDate.now().plusDays(1), "BCN");
    }

    @Test
    public void creaEnquestatConCorreoValido() {
        LocalDate d = LocalDate.of(1990,1,1);
        Enquestat e = new Enquestat("usuari7", "pwd123", "user@example.com",
                "H", d, "BCN");

        assertEquals("usuari7", e.getUsername());
        assertEquals("pwd123", e.getContrasenya());
        assertEquals("H", e.getGenere());
        assertEquals(d, e.getDataNaixement());
        assertEquals("BCN", e.getCiutat());
        assertTrue(e.getCorreu().isPresent());
        assertEquals("user@example.com", e.getCorreu().get());
    }

    @Test
    public void permiteCambiarDatosPersonalesValidos() {
        LocalDate d = LocalDate.of(2000,1,1);
        Enquestat e = new Enquestat("usuari8", "pwd123", "H",
                d, "BCN");

        // canviar gènere
        e.setGenere("d");
        assertEquals("D", e.getGenere());

        // canviar data
        LocalDate nuevaFecha = LocalDate.of(1995,5,10);
        e.setDataNaixement(nuevaFecha);
        assertEquals(nuevaFecha, e.getDataNaixement());

        // canviar ciutat (trim intern)
        e.setCiutat("  Girona  ");
        assertEquals("Girona", e.getCiutat());
    }

    @Test(expected = ExcAtributInvalid.class)
    public void rechazaGeneroVacioEnSetter() {
        LocalDate d = LocalDate.of(2000,1,1);
        Enquestat e = new Enquestat("u9", "pwd", "H",
                d, "BCN");
        e.setGenere("");
    }

    @Test(expected = ExcAtributBuit.class)
    public void rechazaCiudadVaciaEnSetter() {
        LocalDate d = LocalDate.of(2000,1,1);
        Enquestat e = new Enquestat("usuari10", "pwd123", "H",
                d, "BCN");
        e.setCiutat("   ");
    }

    @Test(expected = ExcAtributInvalid.class)
    public void rechazaFechaFuturaEnSetter() {
        LocalDate d = LocalDate.of(2000,1,1);
        Enquestat e = new Enquestat("u11", "pwd", "H",
                d, "BCN");
        e.setDataNaixement(LocalDate.now().plusDays(1));
    }

    @Test
    public void normalizeGenereAceptaValorsValids() {
        assertEquals("H", Enquestat.normalizeGenere("h"));
        assertEquals("H", Enquestat.normalizeGenere("H"));
        assertEquals("D", Enquestat.normalizeGenere("d"));
        assertEquals("D", Enquestat.normalizeGenere("D"));
    }

    @Test(expected = ExcAtributBuit.class)
    public void normalizeGenereRechazaNull() {
        Enquestat.normalizeGenere(null);
    }

    @Test(expected = ExcAtributInvalid.class)
    public void normalizeGenereRechazaValorInvalido() {
        Enquestat.normalizeGenere("X");
    }
}


