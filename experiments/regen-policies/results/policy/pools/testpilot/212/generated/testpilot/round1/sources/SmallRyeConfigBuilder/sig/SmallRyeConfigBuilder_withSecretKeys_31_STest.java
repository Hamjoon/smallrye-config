package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collection;
import java.util.Set;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_withSecretKeys_31_STest {

    @Test
    public void testWithSecretKeys() throws Exception {
        // Create a new builder instance
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Verify the fluent API – the method must return the same builder instance
        SmallRyeConfigBuilder returned = builder.withSecretKeys("my.secret", "another.secret");
        assertSame("withSecretKeys should return the same builder instance", builder, returned);

        // Use reflection to obtain the private field that stores the secret keys.
        // The actual field name in SmallRyeConfigBuilder is "secretKeys".
        Field secretKeysField = SmallRyeConfigBuilder.class.getDeclaredField("secretKeys");
        secretKeysField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Collection<String> secretKeys = (Collection<String>) secretKeysField.get(builder);

        // The collection must contain exactly the keys we supplied
        assertNotNull("Secret keys collection should not be null", secretKeys);
        assertEquals("There should be exactly two secret keys registered", 2, secretKeys.size());
        assertTrue("Secret keys must contain 'my.secret'", secretKeys.contains("my.secret"));
        assertTrue("Secret keys must contain 'another.secret'", secretKeys.contains("another.secret"));
    }
}
