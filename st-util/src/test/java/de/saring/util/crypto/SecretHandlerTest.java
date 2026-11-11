package de.saring.util.crypto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.fail;

import java.security.GeneralSecurityException;
import org.junit.jupiter.api.Test;

class SecretHandlerTest {

  @Test
  void testEncryptDecryptWithValidString() throws GeneralSecurityException {
    String original = "Hello World! 123 @#$";
    String encrypted = SecretHandler.encrypt(original);
    String decrypted = SecretHandler.decrypt(encrypted);

    assertNotEquals(original, encrypted);
    assertEquals(original, decrypted);
  }

  @Test
  void testEncryptDecryptWithEmptyString() throws GeneralSecurityException {
    String original = "";
    String encrypted = SecretHandler.encrypt(original);
    String decrypted = SecretHandler.decrypt(encrypted);

    assertNotNull(encrypted);
    assertNotEquals(original, encrypted);
    assertEquals(original, decrypted);
  }

  @Test
  void testEncryptDecryptWithLongString() throws GeneralSecurityException {
    String original = "A".repeat(1000);
    String encrypted = SecretHandler.encrypt(original);
    String decrypted = SecretHandler.decrypt(encrypted);

    assertNotEquals(original, encrypted);
    assertEquals(original, decrypted);
  }

  @Test
  void testEncryptDecryptWithNewlinesAndTabs() throws GeneralSecurityException {
    String original = "Line 1\nLine 2\tTabbed";
    String encrypted = SecretHandler.encrypt(original);
    String decrypted = SecretHandler.decrypt(encrypted);

    assertNotEquals(original, encrypted);
    assertEquals(original, decrypted);
  }

  @Test
  void testEncryptDecryptUniqueness() throws GeneralSecurityException {
    String original = "Same secret";
    String encrypted1 = SecretHandler.encrypt(original);
    String encrypted2 = SecretHandler.encrypt(original);

    assertNotEquals(encrypted1, encrypted2);
    assertEquals(original, SecretHandler.decrypt(encrypted1));
    assertEquals(original, SecretHandler.decrypt(encrypted2));
  }

  @Test
  void testDecryptWithInvalidInput() {
    try {
      SecretHandler.decrypt("invalid-base64-string-!!!");
      fail();
    } catch (Exception e) {
      // Expected
    }
  }
}
