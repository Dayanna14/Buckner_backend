package pe.edu.upc.buckner_backend.securities;

import javax.crypto.Cipher;
import javax.crypto.KeyAgreement;
import javax.crypto.Mac;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.io.ByteArrayOutputStream;
import java.math.BigInteger;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.security.interfaces.ECPrivateKey;
import java.security.interfaces.ECPublicKey;
import java.security.spec.*;
import java.util.Base64;

/**
 * Cifrado de los avisos al celular (Web Push), solo con las clases que ya trae Java:
 * - RFC 8291: el mensaje viaja cifrado y solo lo abre el navegador de la usuaria.
 * - RFC 8292 (VAPID): RedBeca firma cada envío para que Google, Apple, Mozilla o Microsoft lo acepten.
 */
public final class CifradoPush {

    private static final Base64.Encoder B64 = Base64.getUrlEncoder().withoutPadding();
    private static final Base64.Decoder DEB64 = Base64.getUrlDecoder();

    private CifradoPush() {
    }

    public static KeyPair nuevoPar() throws GeneralSecurityException {
        KeyPairGenerator g = KeyPairGenerator.getInstance("EC");
        g.initialize(new ECGenParameterSpec("secp256r1"));
        return g.generateKeyPair();
    }

    // Clave pública como la usa el navegador: 0x04 + X + Y en base64url
    public static String publicaATexto(PublicKey publica) {
        return B64.encodeToString(aPunto((ECPublicKey) publica));
    }

    public static String privadaATexto(PrivateKey privada) {
        return B64.encodeToString(fijo(((ECPrivateKey) privada).getS()));
    }

    public static ECPublicKey textoAPublica(String texto) throws GeneralSecurityException {
        byte[] p = DEB64.decode(texto);
        if (p.length != 65 || p[0] != 4) {
            throw new InvalidKeyException("La clave del navegador no es válida.");
        }
        ECPoint punto = new ECPoint(new BigInteger(1, p, 1, 32), new BigInteger(1, p, 33, 32));
        ECParameterSpec curva = curva();
        // El punto tiene que estar en la curva: y² = x³ + ax + b
        BigInteger primo = ((ECFieldFp) curva.getCurve().getField()).getP();
        BigInteger x = punto.getAffineX();
        BigInteger y = punto.getAffineY();
        BigInteger derecha = x.pow(3).add(curva.getCurve().getA().multiply(x)).add(curva.getCurve().getB()).mod(primo);
        if (x.compareTo(primo) >= 0 || y.compareTo(primo) >= 0 || !y.multiply(y).mod(primo).equals(derecha)) {
            throw new InvalidKeyException("La clave del navegador no es válida.");
        }
        return (ECPublicKey) KeyFactory.getInstance("EC").generatePublic(new ECPublicKeySpec(punto, curva));
    }

    public static ECPrivateKey textoAPrivada(String texto) throws GeneralSecurityException {
        return (ECPrivateKey) KeyFactory.getInstance("EC")
                .generatePrivate(new ECPrivateKeySpec(new BigInteger(1, DEB64.decode(texto)), curva()));
    }

    // Mensaje cifrado para un navegador (p256dh y auth salen de su suscripción)
    public static byte[] cifrar(String mensaje, String p256dh, String auth) throws GeneralSecurityException {
        byte[] sal = new byte[16];
        new SecureRandom().nextBytes(sal);
        return cifrar(mensaje.getBytes(StandardCharsets.UTF_8), p256dh, auth, nuevoPar(), sal);
    }

    static byte[] cifrar(byte[] mensaje, String p256dh, String auth, KeyPair par, byte[] sal) throws GeneralSecurityException {
        ECPublicKey navegador = textoAPublica(p256dh);
        byte[] puntoNavegador = aPunto(navegador);
        byte[] puntoServidor = aPunto((ECPublicKey) par.getPublic());

        KeyAgreement acuerdo = KeyAgreement.getInstance("ECDH");
        acuerdo.init(par.getPrivate());
        acuerdo.doPhase(navegador, true);

        byte[] info = unir("WebPush: info\0".getBytes(StandardCharsets.US_ASCII), puntoNavegador, puntoServidor, new byte[]{1});
        byte[] ikm = hmac(hmac(DEB64.decode(auth), acuerdo.generateSecret()), info);
        byte[] prk = hmac(sal, ikm);
        byte[] clave = recortar(hmac(prk, "Content-Encoding: aes128gcm\0\1".getBytes(StandardCharsets.US_ASCII)), 16);
        byte[] nonce = recortar(hmac(prk, "Content-Encoding: nonce\0\1".getBytes(StandardCharsets.US_ASCII)), 12);

        Cipher aes = Cipher.getInstance("AES/GCM/NoPadding");
        aes.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(clave, "AES"), new GCMParameterSpec(128, nonce));
        byte[] cifrado = aes.doFinal(unir(mensaje, new byte[]{2}));

        byte[] cabecera = ByteBuffer.allocate(21).put(sal).putInt(4096).put((byte) puntoServidor.length).array();
        return unir(cabecera, puntoServidor, cifrado);
    }

    // Cabecera Authorization que identifica a RedBeca ante el servicio de avisos
    public static String autorizacion(String destino, String contacto, long venceEnSegundos, String publica, String privada) throws GeneralSecurityException {
        String cab = B64.encodeToString("{\"typ\":\"JWT\",\"alg\":\"ES256\"}".getBytes(StandardCharsets.UTF_8));
        String cuerpo = B64.encodeToString(("{\"aud\":\"" + destino + "\",\"exp\":" + venceEnSegundos + ",\"sub\":\"" + contacto + "\"}").getBytes(StandardCharsets.UTF_8));
        Signature firma = Signature.getInstance("SHA256withECDSAinP1363Format");
        firma.initSign(textoAPrivada(privada));
        firma.update((cab + "." + cuerpo).getBytes(StandardCharsets.US_ASCII));
        return "vapid t=" + cab + "." + cuerpo + "." + B64.encodeToString(firma.sign()) + ", k=" + publica;
    }

    private static ECParameterSpec curva() throws GeneralSecurityException {
        AlgorithmParameters p = AlgorithmParameters.getInstance("EC");
        p.init(new ECGenParameterSpec("secp256r1"));
        return p.getParameterSpec(ECParameterSpec.class);
    }

    private static byte[] aPunto(ECPublicKey k) {
        return unir(new byte[]{4}, fijo(k.getW().getAffineX()), fijo(k.getW().getAffineY()));
    }

    // Número de 32 bytes exactos (BigInteger puede traer un cero de más o bytes de menos)
    private static byte[] fijo(BigInteger n) {
        byte[] b = n.toByteArray();
        byte[] r = new byte[32];
        int largo = Math.min(b.length, 32);
        System.arraycopy(b, b.length - largo, r, 32 - largo, largo);
        return r;
    }

    private static byte[] hmac(byte[] clave, byte[] dato) throws GeneralSecurityException {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(clave, "HmacSHA256"));
        return mac.doFinal(dato);
    }

    private static byte[] recortar(byte[] b, int n) {
        return java.util.Arrays.copyOf(b, n);
    }

    private static byte[] unir(byte[]... partes) {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        for (byte[] p : partes) {
            o.writeBytes(p);
        }
        return o.toByteArray();
    }
}
