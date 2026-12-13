package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import java.lang.reflect.AnnotatedType;
import java.lang.reflect.AnnotatedParameterizedType;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class ConfigMappingInterface_typeOfParameter_14_SBTest {

    @Test
    public void testTypeOfParameter() {
        // ----- Scenario 1: type is an AnnotatedParameterizedType -----
        // Mock the actual type argument that should be returned
        AnnotatedType expectedArgument = Mockito.mock(AnnotatedType.class);

        // Mock the AnnotatedParameterizedType and configure it to return the expected argument
        AnnotatedParameterizedType parameterizedType = Mockito.mock(AnnotatedParameterizedType.class);
        Mockito.when(parameterizedType.getAnnotatedActualTypeArguments())
               .thenReturn(new AnnotatedType[] { expectedArgument });

        // Invoke the method under test
        AnnotatedType resultFromParameterized = ConfigMappingInterface.typeOfParameter(parameterizedType, 0);

        // Verify that the returned type is the mocked argument
        assertSame("When the type is an AnnotatedParameterizedType, the method should return the corresponding actual type argument.",
                   expectedArgument, resultFromParameterized);

        // ----- Scenario 2: type is NOT an AnnotatedParameterizedType -----
        // Mock a plain AnnotatedType (not parameterized)
        AnnotatedType plainType = Mockito.mock(AnnotatedType.class);

        // Invoke the method under test with the plain type
        AnnotatedType resultFromPlain = ConfigMappingInterface.typeOfParameter(plainType, 0);

        // Verify that the method returns the original type unchanged
        assertSame("When the type is not an AnnotatedParameterizedType, the method should return the original type.",
                   plainType, resultFromPlain);
    }
}
