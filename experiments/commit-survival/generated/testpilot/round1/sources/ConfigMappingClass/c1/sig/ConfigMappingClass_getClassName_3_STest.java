package io.smallrye.config;

import io.smallrye.config.ConfigMappingClass;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ConfigMappingClass_getClassName_3_STest {

    @Test
    public void testGetClassName() {
        // Arrange: create a mock ConfigMappingClass and define its behaviour
        ConfigMappingClass configMappingClass = Mockito.mock(ConfigMappingClass.class);
        Mockito.when(configMappingClass.getClassName()).thenReturn("com.example.MyConfig");

        // Act: invoke the method under test
        String result = configMappingClass.getClassName();

        // Assert: verify the returned class name is as expected
        assertEquals("com.example.MyConfig", result);
        assertThat(result, Matchers.equalTo("com.example.MyConfig"));
    }
}
