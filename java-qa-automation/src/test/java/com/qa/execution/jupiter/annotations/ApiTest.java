package com.qa.execution.jupiter.annotations;

import com.qa.execution.jupiter.extensions.CleanupRegistryExtension;
import com.qa.execution.jupiter.extensions.FrameworkComponentsExtension;
import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.extension.ExtendWith;

/** API test class: tag {@code api} plus per-test FrameworkComponents and CleanupRegistry. */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Tag("api")
@ExtendWith({FrameworkComponentsExtension.class, CleanupRegistryExtension.class})
public @interface ApiTest {}
