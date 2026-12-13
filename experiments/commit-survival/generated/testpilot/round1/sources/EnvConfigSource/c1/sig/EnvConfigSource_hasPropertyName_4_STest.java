package io.smallrye.config;

import io.smallrye.config.EnvConfigSource;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class EnvConfigSource_hasPropertyName_4_STest {

    @Test
    public void testHasPropertyName() {
        // Prepare a fake environment map
        Map<String, String> fakeEnv = new HashMap<>();
        fakeEnv.put("MY_PROP", "someValue");          // corresponds to property "my.prop"
        fakeEnv.put("ANOTHER_PROP", "otherValue");    // corresponds to property "another.prop"

        // Create a spy of EnvConfigSource and stub the internal env map retrieval
        EnvConfigSource source = Mockito.spy(new EnvConfigSource());
        // EnvConfigSource in SmallRye reads the environment via a protected getEnv() method.
        // Stubbing it makes the source work with our fake map.
        Mockito.doReturn(fakeEnv).when(source).getEnv();

        // Positive cases – the property name should be recognised after conversion to the env format
        assertTrue("Property 'my.prop' should be found (mapped to MY_PROP)", source.hasPropertyName("my.prop"));
        assertTrue("Property 'another.prop' should be found (mapped to ANOTHER_PROP)", source.hasPropertyName("another.prop"));

        // Negative cases – property names that do not have a matching env entry must return false
        assertFalse("Unknown property should not be found", source.hasPropertyName("unknown.prop"));
        assertFalse("Exact env key without conversion should not be found", source.hasPropertyName("MY_PROP"));

        // Edge case – null input should safely return false (no NPE)
        assertFalse("Null property name should return false", source.hasPropertyName(null));
    }
}
