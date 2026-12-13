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
        List<Object> storedHandlers = (List<Object>) field.get(builder);

        // Assert – the list contains exactly two entries
        assertThat("Number of stored secret‑key handlers", storedHandlers, hasSize(2));

        // Each entry should be an instance of the private wrapper class SecretKeysHandlerWithName
        for (Object wrapper : storedHandlers) {
            assertThat(wrapper.getClass().getSimpleName(),
                    endsWith("SecretKeysHandlerWithName"));
        }

        // Verify that the original handlers are wrapped (by inspecting the private 'handler' field)
        Field innerHandlerField = storedHandlers.get(0).getClass()
                .getDeclaredField("handler");
        innerHandlerField.setAccessible(true);
        Object inner1 = innerHandlerField.get(storedHandlers.get(0));
        Object inner2 = innerHandlerField.get(storedHandlers.get(1));

        assertSame("First handler should be wrapped correctly", handler1, inner1);
        assertSame("Second handler should be wrapped correctly", handler2, inner2);
    }
}
