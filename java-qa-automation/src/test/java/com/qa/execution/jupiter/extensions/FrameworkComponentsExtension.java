package com.qa.execution.jupiter.extensions;

import com.qa.support.FrameworkComponents;
import java.lang.reflect.Method;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.ParameterContext;
import org.junit.jupiter.api.extension.ParameterResolver;

public class FrameworkComponentsExtension implements ParameterResolver {

    private static final ExtensionContext.Namespace NAMESPACE =
            ExtensionContext.Namespace.create(FrameworkComponentsExtension.class);

    @Override
    public boolean supportsParameter(
            ParameterContext parameterContext, ExtensionContext extensionContext) {
        return parameterContext.getParameter().getType() == FrameworkComponents.class
                && parameterContext.getDeclaringExecutable() instanceof Method
                && extensionContext.getTestMethod().isPresent();
    }

    @Override
    public Object resolveParameter(
            ParameterContext parameterContext, ExtensionContext extensionContext) {
        return extensionContext
                .getStore(NAMESPACE)
                .computeIfAbsent(
                        FrameworkComponents.class,
                        key -> new FrameworkComponents(),
                        FrameworkComponents.class);
    }
}
