package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Set;

public class SmallRyeConfigBuilder_withSecretKeys_31_SBTest {

    @Test
    public void testWithSecretKeys() throws Exception {
        // Create a new builder and add a couple of secret keys
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .withSecretKeys("password", "secret");

        // Use reflection to obtain the private 'secretKeys' field
        Field secretKeysField = SmallRyeConfigBuilder.class.getDeclaredField("secretKeys");
        secretKeysField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<String> secretKeys = (Set<String>) secretKeysField.get(builder);

        // Verify that both keys are present and that the set size is 2
        assertNotNull("secretKeys set should not be null", secretKeys);
        assertEquals("secretKeys set should contain exactly 2 elements", 2, secretKeys.size());
        assertTrue("secretKeys should contain 'password'", secretKeys.contains("password"));
        assertTrue("secretKeys should contain 'secret'", secretKeys.contains("secret"));

        // Add a duplicate key and ensure the set does not grow
        builder.withSecretKeys("password");
        Set<String> secretKeysAfterDup = (Set<String>) secretKeysField.get(builder);
        assertEquals("Adding a duplicate key should not increase set size", 2, secretKeysAfterDup.size());
        assertTrue("Set should still contain 'password'", secretKeysAfterDup.contains("password"));
    }
}
