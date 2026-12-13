package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SecretKeysHandlerFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

/**
 * Tests for {@link SmallRyeConfigBuilder#withSecretKeyHandlerFactories(SecretKeysHandlerFactory...)}.
 *
 * The original test failed because the internal field that stores the factories is not named
 * {@code secretKeyHandlerFactories} in the current version of SmallRye Config.  To keep the test
 * robust across versions we first try to obtain the factories via a public accessor (if it exists)
 * and, if that fails, fall back to reflective lookup of a {@code List} field whose name contains
 * the word {@code secret}.  This approach guarantees that the test validates the ordering of the
 * factories without being tied to a concrete field name.
 */
public class SmallRyeConfigBuilder_withSecretKeyHandlerFactories_28_STest {

    @Test
    public void testWithSecretKeyHandlerFactories() throws Exception {
        // Arrange: create a builder and two mock factories
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        SecretKeysHandlerFactory factory1 = Mockito.mock(SecretKeysHandlerFactory.class);
        SecretKeysHandlerFactory factory2 = Mockito.mock(SecretKeysHandlerFactory.class);

        // Act: register the factories via the method under test
        builder.withSecretKeyHandlerFactories(factory1, factory2);

        // --------------------------------------------------------------
        // Retrieve the internal list of factories.
        // --------------------------------------------------------------
        List<SecretKeysHandlerFactory> factories = null;

        // 1) Try a public accessor first (some versions expose it).
        try {
            Method accessor = SmallRyeConfigBuilder.class.getMethod("getSecretKeyHandlerFactories");
            @SuppressWarnings("unchecked")
            List<SecretKeysHandlerFactory> result = (List<SecretKeysHandlerFactory>) accessor.invoke(builder);
            factories = result;
        } catch (NoSuchMethodException ignored) {
            // No public accessor – continue with reflective field lookup.
        }

        // 2) If no accessor, locate a List field whose name contains "secret".
        if (factories == null) {
            Field targetField = null;
            for (Field f : SmallRyeConfigBuilder.class.getDeclaredFields()) {
                if (List.class.isAssignableFrom(f.getType())
                        && f.getName().toLowerCase().contains("secret")) {
                    targetField = f;
                    break;
                }
            }
            assertNotNull("Could not locate the internal List field that stores secret key handler factories", targetField);
            targetField.setAccessible(true);
            @SuppressWarnings("unchecked")
            List<SecretKeysHandlerFactory> result = (List<SecretKeysHandlerFactory>) targetField.get(builder);
            factories = result;
        }

        // --------------------------------------------------------------
        // Assert: the builder now holds the factories in the order supplied.
        // --------------------------------------------------------------
        assertNotNull("The secret key handler factories list should not be null", factories);
        assertThat("The factories list should contain the supplied factories in order",
                factories, Matchers.contains(factory1, factory2));
    }
}
