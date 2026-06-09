package edu.upc.prop.askora.usuari;

import edu.upc.prop.askora.domini.usuari.Enquestador;
import edu.upc.prop.askora.domini.usuari.ExcAtributInvalid;
import org.junit.Test;
import static org.junit.Assert.*;

public class EnquestadorTest {

    @Test
    public void creaEnquestadorBasico() {
        Enquestador e = new Enquestador("Chris","123456");
        assertEquals("Chris", e.getUsername());
        assertEquals("123456", e.getContrasenya());
    }

    @Test(expected = ExcAtributInvalid.class)
    public void rechazaUsernameVacio() {
        new Enquestador("", "pwd");
    }

    @Test(expected = ExcAtributInvalid.class)
    public void rechazaPasswordVacia() {
        new Enquestador("Chris", "");
    }

    @Test
    public void creaEnquestadorConCorreoValido() {
        Enquestador e = new Enquestador("Chris", "123456", "Chris@example.com");
        assertEquals("Chris", e.getUsername());
        assertEquals("123456", e.getContrasenya());
        assertTrue(e.getCorreu().isPresent());
        assertEquals("Chris@example.com", e.getCorreu().get());
    }

    @Test
    public void permiteCorreoNuloOVacio() {
        Enquestador conNull = new Enquestador("Chris", "123456", null);
        assertFalse(conNull.getCorreu().isPresent());

        Enquestador conVacio = new Enquestador("Chris", "123456", "   ");
        assertFalse(conVacio.getCorreu().isPresent());
    }

    @Test(expected = ExcAtributInvalid.class)
    public void rechazaCorreoInvalido() {
        new Enquestador("Chris", "123456", "no-es-un-email");
    }

    @Test
    public void permiteCambiarContrasenyaYCorreo() {
        Enquestador e = new Enquestador("Chris", "123456");

        e.setContrasenya("nueva1");
        assertEquals("nueva1", e.getContrasenya());

        e.setCorreu("Chris@example.com");
        assertTrue(e.getCorreu().isPresent());
        assertEquals("Chris@example.com", e.getCorreu().get());

        // borrar correu amb null
        e.setCorreu(null);
        assertFalse(e.getCorreu().isPresent());
    }

    @Test(expected = ExcAtributInvalid.class)
    public void rechazaContrasenyaVaciaEnSetter() {
        Enquestador e = new Enquestador("Chris", "123456");
        e.setContrasenya("");
    }
}


