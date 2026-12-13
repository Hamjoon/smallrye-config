package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.lang.reflect.AnnotatedType;
import java.lang.reflect.AnnotatedParameterizedType;

public class ConfigMappingInterface_typeOfParameter_14_SBTest {

    @Test
    public void testTypeOfParameter() {
        // ----- Parameterized type case -----
        // Mock a parameterized type with two actual type arguments
        AnnotatedParameterizedType paramType = Mockito.mock(AnnotatedParameterizedType.class);
        AnnotatedType arg0 = Mockito.mock(AnnotatedType.class);
        AnnotatedType arg1 = Mockito.mock(AnnotatedType.class);
        Mockito.when(paramType.getAnnotatedActualTypeArguments())
               .thenReturn(new AnnotatedType[] { arg0, arg1 });

        // Request the second type argument (index 1)
        AnnotatedType resultParam = ConfigMappingInterface.typeOfParameter(paramType, 1);
        // Verify that the returned type is exactly the mocked second argument
        assertSame("Should return the type argument at the given index", arg1, resultParam);

        // ----- Non‑parameterized type case -----
        // Mock a plain AnnotatedType (not an AnnotatedParameterizedType)
        AnnotatedType plainType = Mockito.mock(AnnotatedType.class);

        // The method should simply return the same instance
        AnnotatedType resultPlain = ConfigMappingInterface.typeOfParameter(plainType, 0);
        assertSame("Should return the original type when not parameterized", plainType, resultPlain);
    }
}
