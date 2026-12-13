package io.smallrye.config;

import io.smallrye.config.ConfigurableConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.Answers;

public class ConfigurableConfigSource_getValue_3_SBTest {

    @Test
    public void testGetValue() {
        // Create a mock that calls real (default) methods on the interface
        ConfigurableConfigSource source = Mockito.mock(ConfigurableConfigSource.class, Answers.CALLS_REAL_METHODS);
        // Invoke the method under test
        String result = source.getValue("any.property.name");
        // Verify that the default implementation returns null
        assertNull("Expected getValue to return null for any property name", result);
        assertThat(result, Matchers.nullValue());
    }
}
