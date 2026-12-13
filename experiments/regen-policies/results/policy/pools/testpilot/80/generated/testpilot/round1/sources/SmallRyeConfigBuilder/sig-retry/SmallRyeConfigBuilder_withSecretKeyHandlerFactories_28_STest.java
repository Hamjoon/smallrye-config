package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SecretKeysHandlerFactory;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.hamcrest.CoreMatchers.sameInstance;
import static org.hamcrest.Matchers.contains;
import static org.junit.Assert.assertThat;
import static org.junit.Assert.fail;

public class SmallRyeConfigBuilder_withSecretKeyHandlerFactories_28_STest {

    @Test
    public void testWithSecretKeyHandlerFactories() {
        // Arrange: create a mock SecretKeysHandlerFactory
        SecretKeysHandlerFactory mockFactory = Mockito.mock(SecretKeysHandlerFactory.class);

        // Act: invoke the method under test
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        SmallRyeConfigBuilder returned = builder.withSecretKeyHandlerFactories(mockFactory);

        // Assert: the method returns the same builder (fluent API)
        assertThat(returned, sameInstance(builder));

        // Assert: the builder now holds the supplied factory.
        // The internal field name may change across versions, so we locate it
        // dynamically by looking for a List<SecretKeysHandlerFactory> field.
        try {
            Field secretFactoriesField = null;
            for (Field f : SmallRyeConfigBuilder.class.getDeclaredFields()) {
                if (List.class.isAssignableFrom(f.getType())) {
                    f.setAccessible(true);
                    Object value = f.get(builder);
                    if (value instanceof List) {
                        List<?> list = (List<?>) value;
                        if (!list.isEmpty() && list.get(0) instanceof SecretKeysHandlerFactory) {
                            secretFactoriesField = f;
                            break;
                        }
                    }
                }
            }

            if (secretFactoriesField == null) {
                fail("Unable to locate a List<SecretKeysHandlerFactory> field in SmallRyeConfigBuilder");
                return; // unreachable, but keeps the compiler happy
            }

            @SuppressWarnings("unchecked")
            List<SecretKeysHandlerFactory> factories =
                    (List<SecretKeysHandlerFactory>) secretFactoriesField.get(builder);
            assertThat(factories, contains(mockFactory));
        } catch (IllegalAccessException e) {
            fail("Unable to access the secret key handler factories field: " + e);
        }
    }
}
