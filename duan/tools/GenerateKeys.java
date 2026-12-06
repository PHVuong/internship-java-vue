import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyPairGenerator;
import java.util.Base64;

public class GenerateKeys {
    public static void main(String[] args) throws Exception {
        Path directory = Path.of(".local", "keys");
        Files.createDirectories(directory.getParent());
        Files.createDirectory(directory);

        var generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(2048);
        var keyPair = generator.generateKeyPair();

        writePem(directory.resolve("private.pem"), "PRIVATE KEY",
                keyPair.getPrivate().getEncoded());
        writePem(directory.resolve("public.pem"), "PUBLIC KEY",
                keyPair.getPublic().getEncoded());

        System.out.println("Da tao khoa RSA tai " + directory.toAbsolutePath());
    }

    private static void writePem(Path file, String type, byte[] key) throws Exception {
        String encoded = Base64.getMimeEncoder(64, new byte[] { '\n' })
                .encodeToString(key);

        Files.writeString(file, "-----BEGIN " + type + "-----\n"
                + encoded + "\n-----END " + type + "-----\n");
    }
}