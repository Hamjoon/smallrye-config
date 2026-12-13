package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Set;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_withSecretKeys_28_SBTest {

    @Test
    public void testWithSecretKeys() throws Exception {
        // Create a fresh builder
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // First invocation – add two distinct keys
        builder.withSecretKeys("password", "secret.key");

        // Use reflection to obtain the private `secretKeys` field
        Field secretKeysField = SmallRyeConfigBuilder.class.getDeclaredField("secretKeys");
        secretKeysField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<String> secretKeys = (Set<String>) secretKeysField.get(builder);

        // Verify that both keys are present
        assertTrue("secretKeys should contain 'password'", secretKeys.contains("password"));
        assertTrue("secretKeys should contain 'secret.key'", secretKeys.contains("secret.key"));
        assertEquals("secretKeys size should be 2 after first call", 2, secretKeys.size());

        // Second invocation – add a duplicate key and a new one
        builder.withSecretKeys("password", "api.token");

        // Re‑read the field (the same Set instance is mutated)
        @SuppressWarnings("unchecked")
        Set<String> secretKeysAfterSecondCall = (Set<String>) secretKeysField.get(builder);

        // Verify that the duplicate was not added again and the new key is present
        assertTrue("secretKeys should still contain 'password'", secretKeysAfterSecondCall.contains("password"));
        assertTrue("secretKeys should contain newly added 'api.token'", secretKeysAfterSecondCall.contains("api.token"));
        assertEquals("secretKeys size should be 3 after adding a new key", 3, secretKeysAfterSecondCall.size());
    }
}
