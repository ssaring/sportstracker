package de.saring.util.crypto;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class SecretHandlerTest {

    @Test
    void testEncryptDecryptWithValidString() throws Exception {
        String original = "Hello World! 123 @#$";
        String encrypted = SecretHandler.encrypt(original);
        String decrypted = SecretHandler.decrypt(encrypted);

        assertNotEquals(original, encrypted);
        assertEquals(original, decrypted);
    }

    @Test
    void testEncryptDecryptWithEmptyString() throws Exception {
        String original = "";
        String encrypted = SecretHandler.encrypt(original);
        String decrypted = SecretHandler.decrypt(encrypted);

        assertNotNull(encrypted);
        assertNotEquals(original, encrypted);
        assertEquals(original, decrypted);
    }
}
