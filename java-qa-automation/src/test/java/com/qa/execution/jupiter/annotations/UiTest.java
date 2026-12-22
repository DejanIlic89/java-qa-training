package com.qa.execution.jupiter.annotations;

import com.qa.execution.jupiter.extensions.BrowserSessionExtension;
import com.qa.execution.jupiter.extensions.CleanupRegistryExtension;
import com.qa.execution.jupiter.extensions.FrameworkComponentsExtension;
import com.qa.execution.jupiter.extensions.UiPagesExtension;
import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.extension.ExtendWith;

/**
 * UI test class: tag {@code ui} plus per-test FrameworkComponents, CleanupRegistry, BrowserSession
 * (including failure diagnostics) and UiPages. All resources are created lazily.
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Tag("ui")
@ExtendWith({
    FrameworkComponentsExtension.class,
    CleanupRegistryExtension.class,
    BrowserSessionExtension.class,
    UiPagesExtension.class
})
public @interface UiTest {}
