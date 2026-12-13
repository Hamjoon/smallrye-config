package io.smallrye.config;

import io.smallrye.config.DefaultValuesConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

public class DefaultValuesConfigSource_addDefaults_3_SBTest {

    @Test
    public void testAddDefaults() {
        // Arrange: create a spy of the class under test.
        // The DefaultValuesConfigSource does not have a no‑arg constructor, so we
        // provide the required arguments (an empty defaults map, a name and an
        // ordinal) and then spy on the resulting instance.
        DefaultValuesConfigSource source = Mockito.spy(
                new DefaultValuesConfigSource(new HashMap<>(), "test-source", 0));

        // Prepare a map with several entries
        Map<String, String> defaults = new HashMap<>();
        defaults.put("first.key", "firstValue");
        defaults.put("second.key", "secondValue");
        defaults.put("third.key", "thirdValue");

        // Act: invoke the method under test
        source.addDefaults(defaults);

        // Assert: verify that addDefault was called for each entry
        Mockito.verify(source).addDefault("first.key", "firstValue");
        Mockito.verify(source).addDefault("second.key", "secondValue");
        Mockito.verify(source).addDefault("third.key", "thirdValue");

        // Ensure no other interactions occurred
        Mockito.verifyNoMoreInteractions(source);
    }
}
