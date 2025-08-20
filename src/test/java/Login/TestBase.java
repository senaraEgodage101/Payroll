package Login;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.annotations.*;

public class TestBase {
    public WebDriver driver;

    @BeforeClass
    public void beforeClass() {
        WebDriverManager.chromedriver().setup();
    }

    @BeforeMethod
    public void setUp() {
        ChromeOptions opts = new ChromeOptions();
        opts.setBrowserVersion("138");
        driver = new ChromeDriver(opts);
        driver.manage().window().maximize();
    }

  /* @AfterMethod
    public void tearDown() {
        if (driver != null) driver.quit();
    }*/
}

