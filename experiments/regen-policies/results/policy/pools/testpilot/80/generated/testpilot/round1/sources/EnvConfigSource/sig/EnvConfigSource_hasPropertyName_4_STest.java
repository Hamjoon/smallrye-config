package io.smallrye.config;

import io.smallrye.config.EnvConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Map;
import java.util.HashMap;

/**
 * Tests for {@link EnvConfigSource#hasPropertyName(String)}.
 *
 * The test creates a spy of {@link EnvConfigSource} and stubs its {@code getProperties()}
 * method to return a controlled map of environment variables. This allows us to verify
 * the conversion logic (e.g., {@code my.prop} → {@code MY_PROP}) without depending on the
 * real process environment.
 */
public class EnvConfigSource_hasPropertyName_4_STest {

    @Test
    public void testHasPropertyName() {
        // Prepare a fake environment map.
        Map<String, String> fakeEnv = new HashMap<>();
        fakeEnv.put("MY_PROP", "value1");          // corresponds to property name "my.prop"
        fakeEnv.put("ANOTHER_PROP", "value2");     // corresponds to "another.prop"

        // Create a spy of the real EnvConfigSource and stub getProperties() to return the fake map.
        EnvConfigSource envSource = Mockito.spy(new EnvConfigSource());
        Mockito.doReturn(fakeEnv).when(envSource).getProperties();

        // Positive cases – the property name should be recognised after conversion.
        assertThat(envSource.hasPropertyName("my.prop"), Matchers.is(true));
        assertThat(envSource.hasPropertyName("another.prop"), Matchers.is(true));

        // Negative cases – property names that do not map to any entry in the fake environment.
        assertThat(envSource.hasPropertyName("missing.prop"), Matchers.is(false));
        assertThat(envSource.hasPropertyName("MY_PROP"), Matchers.is(true)); // direct env name also works
        assertThat(envSource.hasPropertyName("my_prop"), Matchers.is(false)); // wrong format
    }
}
