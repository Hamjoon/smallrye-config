package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Set;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_withSecretKeys_28_SBTest {

    @Test
    public void testWithSecretKeys() throws Exception {
        // Create a new builder and add a couple of secret keys
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .withSecretKeys("db.password", "api.key");

        // Use reflection to obtain the private 'secretKeys' field
        Field secretKeysField = SmallRyeConfigBuilder.class.getDeclaredField("secretKeys");
        secretKeysField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<String> secretKeys = (Set<String>) secretKeysField.get(builder);

        // Verify that the keys were added correctly
        assertNotNull("secretKeys set should not be null", secretKeys);
        assertEquals("There should be exactly 2 secret keys", 2, secretKeys.size());
        assertTrue("secretKeys should contain 'db.password'", secretKeys.contains("db.password"));
        assertTrue("secretKeys should contain 'api.key'", secretKeys.contains("api.key"));

        // Adding duplicate keys should not increase the set size (set semantics)
        builder.withSecretKeys("api.key", "new.secret");
        Set<String> updatedSecretKeys = (Set<String>) secretKeysField.get(builder);
        assertEquals("After adding a duplicate and a new key, size should be 3", 3, updatedSecretKeys.size());
        assertTrue(updatedSecretKeys.contains("new.secret"));
    }
}
