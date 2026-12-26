package tests;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.List;

public class SeleniumTest {
    private WebDriver driver;
    private final String URL = "https://old.vyatsu.ru";

    @Before
    public void setup() {
        driver = new ChromeDriver();
    }

    @Test
    public void titleTest() throws IOException {
        driver.get(URL);
        saveScreenshot("screenshots/titleTest.png");
        Assert.assertEquals("Официальный сайт ВятГУ", driver.getTitle());
    }

    @After
    public void quit() {
        if (driver != null) {
            driver.quit();
        }
    }

    private void saveScreenshot(String targetPath) throws IOException {
        Path path = Paths.get(targetPath);
        Files.createDirectories(path.getParent());
        File src = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
        Files.copy(src.toPath(), path, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
    }

    @Test
    public void educationalStandardsTest() throws IOException {
        driver.get(URL);
        saveScreenshot("screenshots/vyatsu_s1_home.png");

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        try {
            WebElement firstLi = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(By.xpath("//*[@id='jsddm']/li[1]"))
            );

            Actions action = new Actions(driver);
            action.moveToElement(firstLi).perform();
            saveScreenshot("screenshots/vyatsu_s1_menu_open.png");

            WebElement targetMenuItem = wait.until(
                    ExpectedConditions.elementToBeClickable(
                            By.xpath("//*[@id='jsddm']/li[1]//ul/li/a[contains(normalize-space(), 'Образовательные стандарты')] | //*[@id='jsddm']/li[1]//ul/li[contains(normalize-space(), 'Образовательные стандарты')]")
                    )
            );
            targetMenuItem.click();

            wait.until(ExpectedConditions.titleContains("Образовательные стандарты"));
            saveScreenshot("screenshots/vyatsu_s1_result.png");

            Assert.assertTrue(
                    "Ожидался заголовок с 'Образовательные стандарты', но был: " + driver.getTitle(),
                    driver.getTitle().contains("Образовательные стандарты")
            );
        } catch (AssertionError | RuntimeException e) {
            saveScreenshot("screenshots/vyatsu_s1_fail.png");
            throw e;
        }
    }

    @Test
    public void searchVacationTest() throws IOException {
        driver.get(URL);
        saveScreenshot("screenshots/vyatsu_s2_home.png");

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        try {
            WebElement searchInput = wait.until(
                    ExpectedConditions.elementToBeClickable(By.cssSelector("div.search input[name='query']"))
            );
            searchInput.clear();
            searchInput.sendKeys("отпуск");
            saveScreenshot("screenshots/vyatsu_s2_typed.png");

            // Обход перекрытия input.submit элементом input.text:
            searchInput.submit();

            wait.until(ExpectedConditions.urlContains("/search/"));
            By resultLinksLocator = By.cssSelector(".column-center > div > h4 > a");
            List<WebElement> results = wait.until(
                    ExpectedConditions.presenceOfAllElementsLocatedBy(resultLinksLocator)
            );
            saveScreenshot("screenshots/vyatsu_s2_results.png");

            Assert.assertFalse("Результаты поиска по слову 'отпуск' не должны быть пустыми", results.isEmpty());
            System.out.println("Найдено результатов на 1-й странице: " + results.size());
        } catch (AssertionError | RuntimeException e) {
            saveScreenshot("screenshots/vyatsu_s2_fail.png");
            throw e;
        }
    }

    private enum AlertExpectation {
        NONE,
        INVALID_EMAIL,
        DUPLICATE_EMAIL
    }

    @Test
    public void studentNewsletterTest() throws IOException {
        driver.get(URL);
        saveScreenshot("screenshots/vyatsu_s3_home.png");

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        try {
            WebElement studentLink = wait.until(
                    ExpectedConditions.elementToBeClickable(
                            By.cssSelector("div.home-categories a[href='/studentu-1.html']")
                    )
            );
            ((JavascriptExecutor) driver)
                    .executeScript("arguments[0].scrollIntoView({block: 'center'});", studentLink);
            studentLink.click();

            wait.until(ExpectedConditions.urlContains("/studentu-1.html"));
            saveScreenshot("screenshots/vyatsu_s3_student_page.png");

            // 1. Некорректный e-mail
            String invalidResult = submitSubscription(
                    "not-an-email",
                    "screenshots/vyatsu_s3_invalid.png",
                    AlertExpectation.INVALID_EMAIL
            );
            System.out.println("1. Некорректный e-mail: " + invalidResult);

            // 2. Уникальный корректный e-mail
            String uniqueEmail = "qa.test." + System.currentTimeMillis() + "@vyatsu.ru";
            String validResult = submitSubscription(
                    uniqueEmail,
                    "screenshots/vyatsu_s3_valid.png",
                    AlertExpectation.NONE
            );
            System.out.println("2. Новый e-mail (" + uniqueEmail + "): " + validResult);
            Assert.assertFalse("Ответ при подписке нового e-mail пуст", validResult.isBlank());

            // 3. Повторная отправка того же e-mail (понимаю, что в тз не было)
            String duplicateResult = submitSubscription(
                    uniqueEmail,
                    "screenshots/vyatsu_s3_duplicate.png",
                    AlertExpectation.DUPLICATE_EMAIL
            );
            System.out.println("3. Повторный e-mail: " + duplicateResult);
        } catch (AssertionError | RuntimeException e) {
            saveScreenshot("screenshots/vyatsu_s3_fail.png");
            throw e;
        }
    }

    private String submitSubscription(
            String email,
            String shotPath,
            AlertExpectation expectation
    ) throws IOException {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        By formLocator = By.cssSelector("div.subscription form[action='/subscription/add']");
        WebElement form = wait.until(ExpectedConditions.presenceOfElementLocated(formLocator));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", form);

        WebElement emailInput = wait.until(
                ExpectedConditions.elementToBeClickable(By.cssSelector("div.subscription input#email-input"))
        );
        emailInput.click();
        emailInput.clear();
        emailInput.sendKeys(email);
        saveScreenshot(shotPath.replace(".png", "_filled.png"));

        driver.findElement(By.cssSelector("div.subscription input.submit")).click();

        String alertText = null;
        try {
            Alert alert = new WebDriverWait(driver, Duration.ofSeconds(3))
                    .until(ExpectedConditions.alertIsPresent());
            alertText = alert.getText().trim();
            alert.accept();
        } catch (org.openqa.selenium.TimeoutException | NoAlertPresentException ignored) {
        }

        wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("body")));
        saveScreenshot(shotPath);

        if (alertText != null) {
            String lower = alertText.toLowerCase();
            if (expectation == AlertExpectation.INVALID_EMAIL) {
                Assert.assertTrue(
                        "Неожиданный текст алерта для некорректного e-mail: " + alertText,
                        lower.contains("неправильно введен e-mail")
                );
            } else if (expectation == AlertExpectation.DUPLICATE_EMAIL) {
                Assert.assertTrue(
                        "Неожиданный текст алерта для дубля e-mail: " + alertText,
                        lower.contains("уже") || lower.contains("существ")
                );
            }
            return "ALERT: " + alertText + " | URL=" + driver.getCurrentUrl();
        }

        String currentUrl = driver.getCurrentUrl();
        String bodyText = driver.findElement(By.tagName("body")).getText().replaceAll("\\s+", " ").trim();
        return "URL=" + currentUrl + " | text=" + bodyText;
    }
}