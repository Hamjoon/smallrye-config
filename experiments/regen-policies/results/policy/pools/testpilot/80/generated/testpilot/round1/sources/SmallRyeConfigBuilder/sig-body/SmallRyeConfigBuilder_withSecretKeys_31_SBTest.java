package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import java.lang.reflect.Field;
import java.util.Set;

public class SmallRyeConfigBuilder_withSecretKeys_31_SBTest {

    @Test
    public void testWithSecretKeys() throws Exception {
        // Create a new builder instance
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // First invocation – add two keys
        builder.withSecretKeys("db.password", "api.key");

        // Use reflection to obtain the private 'secretKeys' field
        Field secretKeysField = SmallRyeConfigBuilder.class.getDeclaredField("secretKeys");
        secretKeysField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<String> secretKeys = (Set<String>) secretKeysField.get(builder);

        // Verify that both keys are present
        assertThat(secretKeys, containsInAnyOrder("db.password", "api.key"));

        // Second invocation – add a new key and a duplicate of an existing one
        builder.withSecretKeys("service.token", "db.password");

        // Re‑read the field (the same Set instance is mutated)
        @SuppressWarnings("unchecked")
        Set<String> secretKeysAfter = (Set<String>) secretKeysField.get(builder);

        // The set should contain exactly three distinct keys
        assertThat(secretKeysAfter, containsInAnyOrder("db.password", "api.key", "service.token"));
        // Ensure no duplicate entries were added
        assertEquals(3, secretKeysAfter.size());
    }
}
