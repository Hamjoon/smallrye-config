package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SecretKeysHandler;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests that {@code SmallRyeConfigBuilder#withSecretKeysHandlers(SecretKeysHandler...)}
 * correctly registers the supplied handlers and that they are invoked when a
 * configuration property is read.
 */
public class SmallRyeConfigBuilder_withSecretKeysHandlers_27_STest {

    /**
     * A minimal {@link ConfigSource} implementation used only for the test.
     */
    private static final class TestConfigSource implements ConfigSource {
        private final Map<String, String> properties;

        TestConfigSource(Map<String, String> properties) {
            this.properties = properties;
        }

        @Override
        public Map<String, String> getProperties() {
            return properties;
        }

        @Override
        public String getValue(String name) {
            return properties.get(name);
        }

        @Override
        public String getName() {
            return "test-config-source";
        }

        @Override
        public int getOrdinal() {
            return 100;
        }
    }

    @Test
    public void testWithSecretKeysHandlers() {
        // Arrange – a mock SecretKeysHandler that simply returns a fixed string
        SecretKeysHandler handler = Mockito.mock(SecretKeysHandler.class);
        Mockito.when(handler.handle("secret.prop", "raw-value")).thenReturn("handled-value");

        // Arrange – a config source that provides a property whose value should be processed
        Map<String, String> data = new HashMap<>();
        data.put("secret.prop", "raw-value");
        ConfigSource source = new TestConfigSource(data);

        // Act – build the configuration with the source and the secret‑keys handler
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .withSources(source)
                .withSecretKeysHandlers(handler);
        SmallRyeConfig config = builder.build();

        // Assert – the value returned by the config is the one produced by the handler
        String result = config.getValue("secret.prop", String.class);
        assertEquals("handled-value", result);

        // Verify – the handler was invoked exactly once with the expected arguments
        Mockito.verify(handler, Mockito.times(1)).handle("secret.prop", "raw-value");
    }
}
