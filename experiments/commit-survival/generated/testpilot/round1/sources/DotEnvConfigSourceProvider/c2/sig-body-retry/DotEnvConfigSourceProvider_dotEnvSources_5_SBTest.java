package io.smallrye.config;

import io.smallrye.config.DotEnvConfigSourceProvider;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class DotEnvConfigSourceProvider_dotEnvSources_5_SBTest {

    /**
     * Verifies that {@code DotEnvConfigSourceProvider.dotEnvSources(String, ClassLoader)}
     * correctly loads a synthetic .env resource using a custom {@link ClassLoader}
     * and exposes the defined key/value pairs via the returned {@link ConfigSource}.
     */
    @Test
    public void testDotEnvSources() throws Exception {
        // Arrange – a simple ClassLoader that returns a known .env content for the requested location.
        final String payload = "FOO=bar\nBAZ=qux\n# comment line\nEMPTY=\n";

        class TestClassLoader extends ClassLoader {
            @Override
            public InputStream getResourceAsStream(String name) {
                if ("test.env".equals(name)) {
                    return new ByteArrayInputStream(payload.getBytes(StandardCharsets.UTF_8));
                }
                return super.getResourceAsStream(name);
            }

            @Override
            public Enumeration<URL> getResources(String name) throws IOException {
                if ("test.env".equals(name)) {
                    // Create a synthetic URL that returns the same payload via its URLConnection.
                    URL synthetic = new URL(null, "memory:test.env", new URLStreamHandler() {
                        @Override
                        protected URLConnection openConnection(URL u) {
                            return new URLConnection(u) {
                                @Override
                                public void connect() {
                                    // no-op
                                }

                                @Override
                                public InputStream getInputStream() {
                                    return new ByteArrayInputStream(payload.getBytes(StandardCharsets.UTF_8));
                                }
                            };
                        }
                    });
                    return Collections.enumeration(Collections.singletonList(synthetic));
                }
                return super.getResources(name);
            }
        }

        // Act – invoke the static helper method with the synthetic location and class loader.
        List<ConfigSource> sources = DotEnvConfigSourceProvider.dotEnvSources("test.env", new TestClassLoader());

        // Assert – at least one ConfigSource is produced and it contains the expected properties.
        assertThat("ConfigSource list should not be empty", sources, is(not(empty())));

        // The provider may return multiple sources (e.g., one per file). We check the union of all properties.
        Map<String, String> merged = sources.stream()
                .map(ConfigSource::getProperties)
                .reduce((m1, m2) -> {
                    m1.putAll(m2);
                    return m1;
                })
                .orElseThrow(() -> new AssertionError("No properties found"));

        assertThat("Property FOO should be present with value 'bar'", merged, hasEntry("FOO", "bar"));
        assertThat("Property BAZ should be present with value 'qux'", merged, hasEntry("BAZ", "qux"));
        // Empty values are allowed – ensure the key exists even if the value is empty.
        assertThat("Property EMPTY should be present (empty value)", merged, hasKey("EMPTY"));
        assertThat("EMPTY value should be an empty string", merged.get("EMPTY"), isEmptyString());
    }
}
