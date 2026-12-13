package io.smallrye.config;

import io.smallrye.config.DefaultValuesConfigSource;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class DefaultValuesConfigSource_addDefaults_3_SBTest {

    @Test
    public void testAddDefaults() {
        // Create a spy so we can verify internal calls to addDefault(...)
        DefaultValuesConfigSource source = Mockito.spy(new DefaultValuesConfigSource());

        // Prepare a map with a couple of entries
        Map<String, String> defaults = new HashMap<>();
        defaults.put("first.key", "firstValue");
        defaults.put("second.key", "secondValue");

        // Call the method under test
        source.addDefaults(defaults);

        // Verify that addDefault was invoked for each entry with the correct arguments
        Mockito.verify(source).addDefault("first.key", "firstValue");
        Mockito.verify(source).addDefault("second.key", "secondValue");

        // Verify that no more than the expected number of invocations happened
        Mockito.verify(source, Mockito.times(2))
               .addDefault(Mockito.anyString(), Mockito.anyString());
    }
}
