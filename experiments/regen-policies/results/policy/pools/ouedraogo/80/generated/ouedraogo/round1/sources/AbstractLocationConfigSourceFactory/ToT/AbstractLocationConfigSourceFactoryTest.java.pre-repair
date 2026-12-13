package io.smallrye.config;

import static io.smallrye.config.SmallRyeConfig.SMALLRYE_CONFIG_LOCATIONS;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.io.IOException;
import java.net.URL;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * Comprehensive JUnit‑4 test suite for {@link AbstractLocationConfigSourceFactory}.
 *
 * <p>
 * The tests focus on the two concrete methods provided by the abstract class:
 * <ul>
 *   <li>{@code failOnMissingFile()} – should always return {@code true}.</li>
 *   <li>{@code getConfigSources(ConfigSourceContext)} – the main entry point that
 *        reads the {@code SMALLRYE_CONFIG_LOCATIONS} property, converts it to a
 *        {@code String[]} and delegates to {@code loadConfigSources(String[],int)}.</li>
 * </ul>
 *
 * <p>
 * Because {@code AbstractLocationConfigSourceFactory} is abstract we create a minimal
 * concrete test implementation that supplies the required abstract members and records
 * the arguments passed to {@code loadConfigSources(String[],int)}.  This allows us to
 * verify that:
 * <ul>
 *   <li>the factory returns an empty iterable when the configuration value is {@code null}.</li>
 *   <li>the conversion from a comma‑separated string to a {@code String[]} works as expected.</li>
 *   <li>the ordinal from {@link ConfigValue} is correctly propagated.</li>
 *   <li>the method {@code failOnMissingFile()} indeed returns {@code true}.</li>
 * </ul>
 *
 * <p>
 * No mocking or subclassing of library abstract classes other than the test‑specific subclass
 * is performed; all other collaborators ( {@link ConfigSourceContext} and {@link ConfigValue} )
 * are mocked with Mockito, which is permitted because they are not part of the library’s
 * abstract hierarchy.
 */
public class AbstractLocationConfigSourceFactoryTest {

    /**
     * Minimal concrete implementation of {@link AbstractLocationConfigSourceFactory}
     * used only for testing.  It records the arguments received by the
     * {@code loadConfigSources(String[],int)} method and returns a deterministic
     * {@link ConfigSource} list.
     */
    private static class TestFactory extends AbstractLocationConfigSourceFactory {

        String[] capturedLocations;
        int capturedOrdinal;

        @Override
        protected String[] getFileExtensions() {
            // No file‑extension handling needed for the tests.
            return new String[0];
        }

        @Override
        protected ConfigSource loadConfigSource(URL url, int ordinal) throws IOException {
            // Not exercised by the tests – return {@code null} to keep it simple.
            return null;
        }

        @Override
        protected List<ConfigSource> loadConfigSources(String[] locations, int ordinal) {
            // Record the parameters for assertions.
            this.capturedLocations = locations;
            this.capturedOrdinal = ordinal;
            // Return a single dummy ConfigSource so the caller receives a non‑empty result.
            return Collections.singletonList(new DummyConfigSource());
        }

        // The other overloads delegate to the primary one for completeness.
        @Override
        protected List<ConfigSource> loadConfigSources(String[] locations, int ordinal,
                                                       ClassLoader classLoader) {
            return loadConfigSources(locations, ordinal);
        }

        @Override
        protected List<ConfigSource> loadConfigSources(String location, int ordinal) {
            // Not used in the current test suite.
            return super.loadConfigSources(location, ordinal);
        }

        @Override
        protected List<ConfigSource> loadConfigSources(String location, int ordinal,
                                                       ClassLoader classLoader) {
            // Not used in the current test suite.
            return super.loadConfigSources(location, ordinal, classLoader);
        }
    }

    /**
     * Very small {@link ConfigSource} implementation used as a placeholder
     * in the test factory's return value.
     */
    private static class DummyConfigSource implements ConfigSource {

        @Override
        public String getName() {
            return "dummy";
        }

        @Override
        public int getOrdinal() {
            // The ordinal does not matter for the tests.
            return 0;
        }

        @Override
        public String getValue(String propertyName) {
            return null;
        }

        @Override
        public java.util.Map<String, String> getProperties() {
            return Collections.emptyMap();
        }
    }

    /** Helper to create a {@link ConfigSourceContext} mock that returns the supplied {@link ConfigValue}. */
    private ConfigSourceContext mockContext(ConfigValue value) {
        ConfigSourceContext ctx = Mockito.mock(ConfigSourceContext.class);
        Mockito.when(ctx.getValue(SMALLRYE_CONFIG_LOCATIONS)).thenReturn(value);
        return ctx;
    }

    /** Helper to create a {@link ConfigValue} mock with the given string and ordinal. */
    private ConfigValue mockValue(String value, int ordinal) {
        ConfigValue cv = Mockito.mock(ConfigValue.class);
        Mockito.when(cv.getValue()).thenReturn(value);
        Mockito.when(cv.getConfigSourceOrdinal()).thenReturn(ordinal);
        return cv;
    }

    /** --------------------------------------------------------------------- **/
    /** Test that {@code failOnMissingFile()} always returns {@code true}.      **/
    /** --------------------------------------------------------------------- **/
    @Test
    public void failOnMissingFileShouldReturnTrue() {
        TestFactory factory = new TestFactory();
        // The method is protected; we access it via reflection to keep the test clean.
        try {
            java.lang.reflect.Method m = AbstractLocationConfigSourceLoader.class
                    .getDeclaredMethod("failOnMissingFile");
            m.setAccessible(true);
            Object result = m.invoke(factory);
            assertTrue("failOnMissingFile() must return true", (Boolean) result);
        } catch (Exception e) {
            fail("Reflection failed: " + e);
        }
    }

    /** --------------------------------------------------------------------- **/
    /** When the configuration property is missing (null) the factory must     **/
    /** return an empty {@link Iterable}.                                     **/
    /** --------------------------------------------------------------------- **/
    @Test
    public void getConfigSourcesWhenValueIsNullReturnsEmpty() {
        ConfigValue cv = mockValue(null, 100);
        ConfigSourceContext ctx = mockContext(cv);

        TestFactory factory = new TestFactory();
        Iterable<ConfigSource> result = factory.getConfigSources(ctx);

        assertNotNull("Result must not be null", result);
        assertFalse("Result should be empty when value is null", result.iterator().hasNext());
    }

    /** --------------------------------------------------------------------- **/
    /** Single location string should be converted to a one‑element array   **/
    /** and passed unchanged to {@code loadConfigSources}.                    **/
    /** --------------------------------------------------------------------- **/
    @Test
    public void getConfigSourcesSingleLocation() {
        String location = "file:/tmp/app.properties";
        ConfigValue cv = mockValue(location, 150);
        ConfigSourceContext ctx = mockContext(cv);

        TestFactory factory = new TestFactory();
        Iterable<ConfigSource> result = factory.getConfigSources(ctx);

        // Verify that the factory delegated correctly.
        assertArrayEquals("Factory should receive exactly the supplied location",
                new String[]{location}, factory.capturedLocations);
        assertEquals("Ordinal must be propagated", 150, factory.capturedOrdinal);

        // Verify that the returned iterable contains the dummy source.
        Iterator<ConfigSource> it = result.iterator();
        assertTrue("Result should contain at least one ConfigSource", it.hasNext());
        ConfigSource cs = it.next();
        assertThat(cs, instanceOf(DummyConfigSource.class));
        assertFalse("Only one ConfigSource expected", it.hasNext());
    }

    /** --------------------------------------------------------------------- **/
    /** Multiple comma‑separated locations must be split correctly.           **/
    /** --------------------------------------------------------------------- **/
    @Test
    public void getConfigSourcesMultipleLocations() {
        String value = "file:/a.properties,classpath:/b.properties,  jar:file:/c.jar!/";
        ConfigValue cv = mockValue(value, 200);
        ConfigSourceContext ctx = mockContext(cv);

        TestFactory factory = new TestFactory();
        factory.getConfigSources(ctx);

        // Expected split – the converter trims whitespace around entries.
        String[] expected = new String[]{
                "file:/a.properties",
                "classpath:/b.properties",
                "jar:file:/c.jar!/"
        };
        assertArrayEquals("Factory should receive the correctly split locations",
                expected, factory.capturedLocations);
        assertEquals("Ordinal must be propagated unchanged", 200, factory.capturedOrdinal);
    }

    /** --------------------------------------------------------------------- **/
    /** Empty string should result in an empty array passed to the loader.   **/
    /** --------------------------------------------------------------------- **/
    @Test
    public void getConfigSourcesEmptyStringResultsInEmptyArray() {
        ConfigValue cv = mockValue("", 300);
        ConfigSourceContext ctx = mockContext(cv);

        TestFactory factory = new TestFactory();
        factory.getConfigSources(ctx);

        assertNotNull("Captured locations array must not be null", factory.capturedLocations);
        assertEquals("Empty string should produce an empty locations array",
                0, factory.capturedLocations.length);
        assertEquals("Ordinal must be propagated", 300, factory.capturedOrdinal);
    }
}
