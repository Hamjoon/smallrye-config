package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import java.util.Optional;
import java.util.Collections;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

public class SmallRyeConfig_getConfigSource_42_SBTest {

    @Test
    public void testGetConfigSource() {
        // Arrange: create a mock ConfigSource with a known name
        ConfigSource mockSource = Mockito.mock(ConfigSource.class);
        Mockito.when(mockSource.getName()).thenReturn("mySource");
        // The other methods of ConfigSource are not used by getConfigSource,
        // but they need to return non‑null values to avoid NPEs in other parts of the config.
        Mockito.when(mockSource.getOrdinal()).thenReturn(100);
        Mockito.when(mockSource.getProperties()).thenReturn(Collections.emptyMap());

        // Build a SmallRyeConfig that contains the mock source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(mockSource)
                .build();

        // Act & Assert: existing source should be found
        Optional<ConfigSource> found = config.getConfigSource("mySource");
        assertTrue("Expected config source to be present", found.isPresent());
        assertSame("Returned ConfigSource should be the same instance that was added", mockSource, found.get());

        // Act & Assert: unknown source should result in empty Optional
        Optional<ConfigSource> missing = config.getConfigSource("unknown");
        assertFalse("Expected config source to be absent for unknown name", missing.isPresent());

        // Additional Hamcrest style verification (optional but demonstrates usage)
        assertThat(found, is(Optional.of(mockSource)));
        assertThat(missing, is(Optional.empty()));
    }
}
