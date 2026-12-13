package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;

public class SmallRyeConfigBuilder_getPropertiesSources_16_SBTest {

    @Test
    public void testGetPropertiesSources() {
        // Mock ConfigSource instances that will be returned by the overridden methods
        final ConfigSource fileSystemSource = Mockito.mock(ConfigSource.class);
        final ConfigSource classPathSource1 = Mockito.mock(ConfigSource.class);
        final ConfigSource classPathSource2 = Mockito.mock(ConfigSource.class);

        // Subclass SmallRyeConfigBuilder to override the protected helper methods
        class TestBuilder extends SmallRyeConfigBuilder {
            private final ConfigSource fs;
            private final ConfigSource cp1;
            private final ConfigSource cp2;

            TestBuilder(ConfigSource fs, ConfigSource cp1, ConfigSource cp2) {
                this.fs = fs;
                this.cp1 = cp1;
                this.cp2 = cp2;
            }

            @Override
            protected List<ConfigSource> inFileSystem(String uri, int ordinal, ClassLoader classLoader) {
                // Return the mocked file‑system source
                return Collections.singletonList(fs);
            }

            @Override
            protected List<ConfigSource> inClassPath(String name, int ordinal, ClassLoader classLoader) {
                // Return the appropriate mocked class‑path source based on the file name
                if ("application.properties".equals(name)) {
                    return Collections.singletonList(cp1);
                }
                if ("META-INF/microprofile-config.properties".equals(name)) {
                    return Collections.singletonList(cp2);
                }
                return Collections.emptyList();
            }

            // Expose the protected method for the test
            public List<ConfigSource> exposePropertiesSources() {
                return super.getPropertiesSources();
            }
        }

        // Create the builder and invoke the method under test
        TestBuilder builder = new TestBuilder(fileSystemSource, classPathSource1, classPathSource2);
        List<ConfigSource> sources = builder.exposePropertiesSources();

        // Verify that the list contains exactly the three mocked sources in the expected order
        assertThat(sources, contains(fileSystemSource, classPathSource1, classPathSource2));
    }
}
