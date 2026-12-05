package util;

/** Dependency-free self-check. Run: java -ea -cp out util.PasswordHasherCheck */
public final class PasswordHasherCheck {

    public static void main(String[] args) {
        String h1 = PasswordHasher.hash("S3cret!pass");
        String h2 = PasswordHasher.hash("S3cret!pass");
        check(PasswordHasher.isHashed(h1), "hash has prefix");
        check(!h1.equals(h2), "salts differ");
        check(PasswordHasher.verify("S3cret!pass", h1), "correct password verifies");
        check(!PasswordHasher.verify("wrong", h1), "wrong password rejected");
        check(!PasswordHasher.verify("x", "password123"), "plaintext is never a valid hash");
        check(!PasswordHasher.verify("x", "pbkdf2$bad"), "malformed hash rejected");
        check(PasswordHasher.matchesLegacyPlaintext("password123", "password123"), "legacy match");
        check(!PasswordHasher.matchesLegacyPlaintext("a", h1), "hash is not legacy");
        System.out.println("All PasswordHasher checks passed.");
    }

    private static void check(boolean ok, String name) {
        if (!ok) {
            throw new AssertionError("FAILED: " + name);
        }
    }
}
