package io.smallrye.config;

import io.smallrye.config.DefaultValuesConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests the {@code addDefaults(Map<String,String>)} method of {@link DefaultValuesConfigSource}.
 * The method should delegate each map entry to {@code addDefault(String, String)}.
 */
public class DefaultValuesConfigSource_addDefaults_3_SBTest {

    @Test
    public void testAddDefaults() {
        // Arrange – a map with a few entries
        Map<String, String> defaults = new HashMap<>();
        defaults.put("first.key", "firstValue");
        defaults.put("second.key", "secondValue");
        defaults.put("third.key", "thirdValue");

        // Create a spy so we can verify internal calls to addDefault(...)
        // DefaultValuesConfigSource requires a map in its constructor, so we pass an empty one.
        DefaultValuesConfigSource source = Mockito.spy(new DefaultValuesConfigSource(new HashMap<>()));

        // Act – invoke the method under test
        source.addDefaults(defaults);

        // Assert – verify that addDefault was called once for each entry
        for (Map.Entry<String, String> entry : defaults.entrySet()) {
            Mockito.verify(source).addDefault(entry.getKey(), entry.getValue());
        }

        // No other interactions should have happened
        Mockito.verifyNoMoreInteractions(source);
    }
}
