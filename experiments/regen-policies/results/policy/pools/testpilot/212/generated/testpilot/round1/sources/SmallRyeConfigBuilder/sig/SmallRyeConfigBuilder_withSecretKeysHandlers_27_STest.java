package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SecretKeysHandler;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.assertSame;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;

public class SmallRyeConfigBuilder_withSecretKeysHandlers_27_STest {

    @Test
    public void testWithSecretKeysHandlers() throws Exception {
        // Arrange: create a builder and two mock SecretKeysHandler instances
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        SecretKeysHandler handler1 = Mockito.mock(SecretKeysHandler.class);
        SecretKeysHandler handler2 = Mockito.mock(SecretKeysHandler.class);

        // Act: invoke the method under test
        SmallRyeConfigBuilder returned = builder.withSecretKeysHandlers(handler1, handler2);

        // Assert: the method returns the same builder (fluent API)
        assertSame("withSecretKeysHandlers should return the same builder instance", builder, returned);

        // Use reflection to inspect the private field that stores the handlers
        Field field = SmallRyeConfigBuilder.class.getDeclaredField("secretKeysHandlers");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<SecretKeysHandler> handlers = (List<SecretKeysHandler>) field.get(builder);

        // Verify that the handlers were added in the order supplied
        assertThat("SecretKeysHandlers should contain the supplied handlers in order",
                handlers, contains(handler1, handler2));
    }
}
