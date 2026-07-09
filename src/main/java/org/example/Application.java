package org.example;

import com.vaadin.flow.component.page.AppShellConfigurator;
import com.vaadin.flow.component.page.Push;
import com.vaadin.flow.theme.Theme;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Spring Boot entry point.
 * <p>
 * Implementing {@link AppShellConfigurator} lets Vaadin discover application
 * level configuration (theme, PWA, etc.). {@code @Theme} activates the custom
 * CSS theme living in {@code frontend/themes/carrental}.
 */
@SpringBootApplication
@Theme("carrental")
@Push
public class Application implements AppShellConfigurator {

    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }
}
