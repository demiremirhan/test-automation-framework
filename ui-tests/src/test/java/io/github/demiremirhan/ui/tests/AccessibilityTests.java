package io.github.demiremirhan.ui.tests;

import com.deque.html.axecore.results.Results;
import com.deque.html.axecore.results.Rule;
import com.deque.html.axecore.selenium.AxeBuilder;
import io.qameta.allure.Allure;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertTrue;

@Epic("Saucedemo E2E")
@Feature("Accessibility (WCAG 2.1 AA)")
class AccessibilityTests extends BaseTest {

    // WCAG 2.0 + 2.1, Level A and AA (BFSG / EN 301 549 baseline)
    private static final List<String> WCAG_TAGS =
            List.of("wcag2a", "wcag2aa", "wcag21a", "wcag21aa");

    @Test
    @Severity(SeverityLevel.CRITICAL)
    @DisplayName("Login page has no critical accessibility violations")
    void loginPageHasNoCriticalViolations() {
        driver.get(baseUrl);
        assertNoCriticalViolations("Login page");
    }

    @Test
    @Severity(SeverityLevel.CRITICAL)
    @DisplayName("Products page has no critical accessibility violations")
    void productsPageHasNoCriticalViolations() {
        loginAsStandardUser().getTitle(); // wait until the page is loaded
        assertNoCriticalViolations("Products page");
    }

    @Test
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Cart page has no critical accessibility violations")
    void cartPageHasNoCriticalViolations() {
        loginAsStandardUser()
                .addItemToCartByName("sauce-labs-backpack")
                .goToCart()
                .getItemCount(); // wait until the cart is loaded
        assertNoCriticalViolations("Cart page");
    }

    /**
     * Scans the current page with axe-core.
     * All violations go into the Allure report; only "critical" ones fail the test.
     */
    private void assertNoCriticalViolations(String pageName) {
        Results results = new AxeBuilder()
                .withTags(WCAG_TAGS)
                .analyze(driver);

        List<Rule> violations = results.getViolations();
        int passed = results.getPasses().size();                     // NEW
        int checked = passed + violations.size();                    // NEW

        String report = violations.isEmpty()
                ? "No violations found."
                : violations.stream()
                .map(r -> String.format("[%s] %s - %s (%d element(s))%n    %s",
                        r.getImpact(), r.getId(), r.getHelp(),
                        r.getNodes().size(), r.getHelpUrl()))
                .collect(Collectors.joining("\n"));

        report = String.format("Rules checked: %d (passed: %d, violated: %d)%n%n%s",   // NEW
                checked, passed, violations.size(), report);                         // NEW

        Allure.addAttachment(pageName + " - axe-core violations", "text/plain", report);

        assertTrue(checked > 0,                                          // NEW
                "axe-core ran no rules on " + pageName + " - check WCAG_TAGS");  // NEW

        List<Rule> critical = violations.stream()
                .filter(r -> "critical".equals(r.getImpact()))
                .toList();

        assertTrue(critical.isEmpty(),
                pageName + " has " + critical.size() + " critical violation(s):\n" + report);
    }
}