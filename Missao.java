
import java.security.SecureRandom;
import java.nio.charset.StandardCharsets;
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.IvParameterSpec;

public class Missao {

    public static void main(String[] args) throws Exception {

        if (args.length != 3) {
            System.out.println("Informe a semente, o texto parcial e o criptograma.");
            return;
        }

        String semente = args[0];
        String textoParcial = args[1];
        byte[] criptograma = hexParaBytes(args[2]);

        // Geracao da chave AES
        SecureRandom random = SecureRandom.getInstance("SHA1PRNG");
        random.setSeed(semente.getBytes(StandardCharsets.US_ASCII));

        KeyGenerator gerador = KeyGenerator.getInstance("AES");
        gerador.init(128, random);
        SecretKey chave = gerador.generateKey();

        Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");

        // Decriptacao inicial com IV zerado
        byte[] iv = new byte[16];

        cipher.init(Cipher.DECRYPT_MODE, chave, new IvParameterSpec(iv));
        byte[] textoBase = cipher.doFinal(criptograma);

        String restante = new String(textoBase, 16,
                textoBase.length - 16, StandardCharsets.UTF_8);

        System.out.println("Restante do texto: " + restante);

        // Inicio presumido a partir da mensagem recuperada
        byte[] inicio = "The Force runs s".getBytes(StandardCharsets.US_ASCII);

        // Determina os primeiros 10 caracteres do IV
        for (int i = 0; i < 10; i++) {
            iv[i] = (byte) (textoBase[i] ^ inicio[i]);

            if (iv[i] < '0' || iv[i] > '9') {
                System.out.println("Inicio presumido incorreto.");
                return;
            }
        }

        // Forca bruta dos 6 caracteres restantes
        for (int n = 0; n < 1000000; n++) {

            int valor = n;

            for (int i = 15; i >= 10; i--) {
                iv[i] = (byte) ('0' + valor % 10);
                valor /= 10;
            }

            boolean correto = true;

            for (int i = 10; i < 16; i++) {
                if ((textoBase[i] ^ iv[i]) != inicio[i]) {
                    correto = false;
                    break;
                }
            }

            if (correto) {
                cipher.init(Cipher.DECRYPT_MODE, chave,
                        new IvParameterSpec(iv));

                String texto = new String(cipher.doFinal(criptograma),
                        StandardCharsets.UTF_8);

                if (texto.contains(textoParcial)) {
                    System.out.println("Codigo secreto: " +
                            new String(iv, StandardCharsets.US_ASCII));

                    System.out.println("Texto plano: " + texto);
                    return;
                }
            }
        }

        System.out.println("Codigo nao encontrado.");
    }

    private static byte[] hexParaBytes(String hex) {

        byte[] bytes = new byte[hex.length() / 2];

        for (int i = 0; i < bytes.length; i++) {
            bytes[i] = (byte) Integer.parseInt(
                    hex.substring(2 * i, 2 * i + 2), 16);
        }

        return bytes;
    }
}
