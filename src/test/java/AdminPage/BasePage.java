package AdminPage;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;
import java.util.List;

public abstract class BasePage {
    protected final WebDriver driver;
    protected final WebDriverWait wait;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    // ---------- ELEMENT LOCATORS ----------

    /**
     * Waits for an element to be visible, then returns it.
     * Use when you need to interact with or read from a visible element.
     */
    protected WebElement waitForVisible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    /**
     * Waits for all elements matching the locator to be present in the DOM, then returns them.
     * Use when you expect multiple results like table rows or list items.
     */
    protected List<WebElement> waitForAllPresent(By locator) {
        wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(locator));
        return driver.findElements(locator);
    }

    // ---------- ELEMENT ACTIONS ----------

    /**
     * Waits for an element to be clickable, then clicks it.
     * Use for buttons, links, or any clickable UI element.
     */
    protected void clickWhenReady(By locator) {
        wait.until(ExpectedConditions.elementToBeClickable(locator)).click();
    }

    /**
     * Waits for an element to be visible, clears any existing text, and types new text.
     * Use for input fields like text boxes or search bars.
     */
    protected void clearAndType(By locator, String text) {
        WebElement element = waitForVisible(locator);
        element.clear();
        element.sendKeys(text == null ? "" : text);
    }

    // ---------- UTILITY HELPERS ----------

    /**
     * Checks if an element is present in the DOM (does not wait).
     * Use for quick checks like "is the toast message visible?"
     */
    protected boolean isPresent(By locator) {
        return !driver.findElements(locator).isEmpty();
    }

    /**
     * Waits until an element is no longer visible or removed from the DOM.
     * Use for loaders, spinners, or messages that disappear.
     */
    protected void waitUntilGone(By locator) {
        wait.until(ExpectedConditions.invisibilityOfElementLocated(locator));
    }

    /**
     * Gets the trimmed text from an element after waiting for it to be visible.
     * Use for labels, titles, or any static text.
     */
    protected String getText(By locator) {
        return waitForVisible(locator).getText().trim();
    }

    /**
     * Scrolls an element into the center of the viewport.
     * Use when an element is off-screen and Selenium can't click it.
     */
    protected void scrollToElement(By locator) {
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({block:'center'});", waitForVisible(locator));
    }

    /**
     * Waits until the browser's DOM is fully loaded.
     * Use after navigation or actions that cause a full page load.
     */
    protected void waitForPageLoad() {
        wait.until(d -> "complete".equals(
                ((JavascriptExecutor) d).executeScript("return document.readyState")));
    }

    /**
     * Selects an option from a custom dropdown (<div> or <ul> with role='listbox'>) by visible text.
     * Use when the app uses styled dropdowns instead of <select>.
     */
    protected void selectFromCustomDropdown(String visibleText) {
        By option = By.xpath("//*[@role='listbox']//*[normalize-space()='" + visibleText + "']"
                + "|//ul[@role='listbox']//*[normalize-space()='" + visibleText + "']");
        clickWhenReady(option);
    }
}
