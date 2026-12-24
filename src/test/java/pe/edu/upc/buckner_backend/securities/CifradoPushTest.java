package pe.edu.upc.buckner_backend.securities;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.security.*;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;

class CifradoPushTest {

    @Test
    @DisplayName("RFC 8291, sección 5: el mensaje cifrado es idéntico al del ejemplo oficial")
    void ejemploOficial() throws Exception {
        KeyPair servidor = new KeyPair(
                CifradoPush.textoAPublica("BP4z9KsN6nGRTbVYI_c7VJSPQTBtkgcy27mlmlMoZIIgDll6e3vCYLocInmYWAmS6TlzAC8wEqKK6PBru3jl7A8"),
                CifradoPush.textoAPrivada("yfWPiYE-n46HLnH0KqZOF1fJJU3MYrct3AELtAQ-oRw"));
        byte[] r = CifradoPush.cifrar("When I grow up, I want to be a watermelon".getBytes(StandardCharsets.UTF_8),
                "BCVxsr7N_eNgVRqvHtD0zTZsEc6-VV-JvLexhqUzORcxaOzi6-AYWXvTBHm4bjyPjs7Vd8pZGH6SRpkNtoIAiw4",
                "BTBZMqHH6r4Tts7J_aSIgg", servidor, Base64.getUrlDecoder().decode("DGv6ra1nlYgDCS1FRnbzlw"));
        assertEquals("DGv6ra1nlYgDCS1FRnbzlwAAEABBBP4z9KsN6nGRTbVYI_c7VJSPQTBtkgcy27mlmlMoZIIgDll6e3vCYLocInmYWAmS6TlzAC8wEqKK6PBru3jl7A_yl95bQpu6cVPTpK4Mqgkf1CXztLVBSt2Ks3oZwbuwXPXLWyouBWLVWGNWQexSgSxsj_Qulcy4a-fN",
                Base64.getUrlEncoder().withoutPadding().encodeToString(r));
    }

    @Test
    @DisplayName("La firma VAPID se comprueba con la clave pública")
    void firma() throws Exception {
        KeyPair par = CifradoPush.nuevoPar();
        String publica = CifradoPush.publicaATexto(par.getPublic());
        String a = CifradoPush.autorizacion("https://fcm.googleapis.com", "https://ejemplo.test", 2000000000L, publica, CifradoPush.privadaATexto(par.getPrivate()));
        String[] jwt = a.substring("vapid t=".length(), a.indexOf(", k=")).split("\\.");
        Signature s = Signature.getInstance("SHA256withECDSAinP1363Format");
        s.initVerify(CifradoPush.textoAPublica(publica));
        s.update((jwt[0] + "." + jwt[1]).getBytes(StandardCharsets.US_ASCII));
        assertTrue(s.verify(Base64.getUrlDecoder().decode(jwt[2])));
    }

    @Test
    @DisplayName("Una clave que no está en la curva se rechaza")
    void claveInvalida() {
        byte[] p = new byte[65];
        p[0] = 4;
        p[64] = 9;
        assertThrows(GeneralSecurityException.class, () -> CifradoPush.textoAPublica(Base64.getUrlEncoder().encodeToString(p)));
    }
}
