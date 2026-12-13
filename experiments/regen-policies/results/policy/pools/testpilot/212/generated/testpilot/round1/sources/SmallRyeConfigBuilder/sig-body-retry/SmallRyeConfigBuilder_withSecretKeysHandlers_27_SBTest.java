package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SecretKeysHandler;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class SmallRyeConfigBuilder_withSecretKeysHandlers_27_SBTest {

    @Test
    public void testWithSecretKeysHandlers() throws Exception {
        // Arrange – create two mock SecretKeysHandler instances
        SecretKeysHandler handler1 = Mockito.mock(SecretKeysHandler.class);
        SecretKeysHandler handler2 = Mockito.mock(SecretKeysHandler.class);

        // Act – add the handlers to the builder
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        builder.withSecretKeysHandlers(handler1, handler2);

        // Use reflection to obtain the private list that stores the handlers
        Field field = SmallRyeConfigBuilder.class.getDeclaredField("secretKeysHandlers");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<SecretKeysHandler> storedHandlers = (List<SecretKeysHandler>) field.get(builder);

        // Assert – the list contains exactly the two handlers we added, in the same order
        assertThat("Number of stored secret‑key handlers", storedHandlers, hasSize(2));
        assertThat("Stored handlers are the ones supplied", storedHandlers, contains(handler1, handler2));

        // No wrapper class is used in the current implementation, so we simply verify the instances
        assertSame("First handler should be stored correctly", handler1, storedHandlers.get(0));
        assertSame("Second handler should be stored correctly", handler2, storedHandlers.get(1));
    }
}
