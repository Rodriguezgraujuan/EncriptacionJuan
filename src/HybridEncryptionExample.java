import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.security.*;
import java.util.Base64;
import java.util.Scanner;

public class HybridEncryptionExample {

    public static void main(String[] args) throws Exception {
        Scanner sc = new Scanner(System.in);

        // 1. Solicitar mensaje al usuario
        System.out.print("Introduce un mensaje: ");
        String mensaje = sc.nextLine();

        // 2. Generar clave AES y cifrar mensaje
        KeyGenerator keyGen = KeyGenerator.getInstance("AES");
        keyGen.init(128); // AES-128 bits
        SecretKey aesKey = keyGen.generateKey();

        Cipher aesCipher = Cipher.getInstance("AES");
        aesCipher.init(Cipher.ENCRYPT_MODE, aesKey);
        byte[] mensajeCifradoBytes = aesCipher.doFinal(mensaje.getBytes());
        String mensajeCifrado = Base64.getEncoder().encodeToString(mensajeCifradoBytes);

        // 3. Generar par de claves RSA
        KeyPairGenerator keyPairGen = KeyPairGenerator.getInstance("RSA");
        keyPairGen.initialize(2048);
        KeyPair keyPair = keyPairGen.generateKeyPair();
        PublicKey publicKey = keyPair.getPublic();
        PrivateKey privateKey = keyPair.getPrivate();

        // 4. Cifrar la clave AES con clave pública RSA
        Cipher rsaCipher = Cipher.getInstance("RSA");
        rsaCipher.init(Cipher.ENCRYPT_MODE, publicKey);
        byte[] aesKeyCifradaBytes = rsaCipher.doFinal(aesKey.getEncoded());
        String aesKeyCifrada = Base64.getEncoder().encodeToString(aesKeyCifradaBytes);

        // 5. Mostrar mensaje cifrado y clave AES cifrada
        System.out.println("Mensaje Cifrado: " + mensajeCifrado);
        System.out.println("Clave AES cifrada con RSA: " + aesKeyCifrada);

        // 6. Descifrar clave AES con clave privada RSA
        rsaCipher.init(Cipher.DECRYPT_MODE, privateKey);
        byte[] aesKeyDescifradaBytes = rsaCipher.doFinal(aesKeyCifradaBytes);
        SecretKey aesKeyDescifrada = new SecretKeySpec(aesKeyDescifradaBytes, "AES");

        // 7. Descifrar mensaje con la clave AES descifrada
        aesCipher.init(Cipher.DECRYPT_MODE, aesKeyDescifrada);
        byte[] mensajeDescifradoBytes = aesCipher.doFinal(mensajeCifradoBytes);
        String mensajeDescifrado = new String(mensajeDescifradoBytes);

        // 8. Mostrar mensaje descifrado
        System.out.println("Mensaje Descifrado: " + mensajeDescifrado);
    }
}
