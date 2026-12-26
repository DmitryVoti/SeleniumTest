package tests;

import org.junit.Assert;
import org.junit.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.io.IOException;

public class OtzovikTest extends BaseTest {
    private static final String URL = "https://otzovik.com";

    @Test
    public void scenario1SearchYandexMetro() throws IOException {
        driver.get(URL);
        saveScreenshot("screenshots/otzovik_s1_home.png");

        try {
            WebElement searchInput = wait.until(
                    ExpectedConditions.elementToBeClickable(By.id("header-search-input"))
            );
            searchInput.clear();
            searchInput.sendKeys("яндекс");
            saveScreenshot("screenshots/otzovik_s1_typed.png");

            WebElement suggestItem = wait.until(
                    ExpectedConditions.elementToBeClickable(
                            By.cssSelector("form.header-search-form .pi-popup a.popup-obj[href*='yandex_metro']")
                    )
            );
            suggestItem.click();

            wait.until(ExpectedConditions.urlContains("/reviews/yandex_metro"));
            saveScreenshot("screenshots/otzovik_s1_product.png");

            WebElement reviewsCountEl = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(
                            By.cssSelector("a.reviews.tab span.counter")
                    )
            );
            String countText = reviewsCountEl.getText().trim();

            System.out.println("Количество отзывов: " + countText);
            Assert.assertFalse("Количество отзывов не должно быть пустым", countText.isBlank());
            Assert.assertTrue(
                    "Ожидалось числовое значение количества отзывов, получено: " + countText,
                    countText.matches("\\d+") && Integer.parseInt(countText) > 0
            );
        } catch (AssertionError | RuntimeException e) {
            saveScreenshot("screenshots/otzovik_s1_fail.png");
            throw e;
        }
    }

    @Test
    public void scenario2PartialReviewErrors() throws IOException {
        driver.get(URL);
        saveScreenshot("screenshots/otzovik_s2_home.png");

        try {
            selectBotanicalGardenInReviewForm("screenshots/otzovik_s2");

            WebElement titleInput = wait.until(
                    ExpectedConditions.elementToBeClickable(By.id("content_title"))
            );
            titleInput.clear();
            titleInput.sendKeys("Тестовое общее впечатление");

            WebElement reviewText = wait.until(
                    ExpectedConditions.elementToBeClickable(
                            By.cssSelector(".editor-content textarea.text_area_auto_height_ta")
                    )
            );
            reviewText.clear();
            reviewText.sendKeys("Черновик текста отзыва для проверки валидации.");

            WebElement starFive = wait.until(
                    ExpectedConditions.elementToBeClickable(
                            By.cssSelector(".rating.star0 svg.star[data-value='5']")
                    )
            );
            starFive.click();
            saveScreenshot("screenshots/otzovik_s2_partial.png");

            WebElement previewBtn = wait.until(
                    ExpectedConditions.elementToBeClickable(By.id("previewbtn"))
            );
            previewBtn.click();

            WebElement errorDialog = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".dia.diAlert.diError"))
            );
            saveScreenshot("screenshots/otzovik_s2_errors.png");

            String errorText = errorDialog.findElement(By.cssSelector(".dia-body")).getText().trim();
            System.out.println("Текст ошибки:\n" + errorText);

            Assert.assertTrue(
                    "Ожидалось сообщение об обязательных полях",
                    errorText.contains("Обнаружены ошибки")
            );
            Assert.assertTrue(
                    "Ожидалось упоминание поля 'Плюсы'",
                    errorText.contains("Плюсы")
            );
            Assert.assertTrue(
                    "Ожидалось упоминание поля 'Минусы'",
                    errorText.contains("Минусы")
            );

            errorDialog.findElement(By.cssSelector(".dia-footer button")).click();
            wait.until(ExpectedConditions.invisibilityOf(errorDialog));
        } catch (AssertionError | RuntimeException e) {
            saveScreenshot("screenshots/otzovik_s2_fail.png");
            throw e;
        }
    }

    private void selectBotanicalGardenInReviewForm(String shotPrefix) throws IOException {
        WebElement writeBtn = wait.until(
                ExpectedConditions.elementToBeClickable(By.cssSelector("a.header-postreview-btn"))
        );
        writeBtn.click();

        wait.until(ExpectedConditions.urlContains("/postreview.php"));
        saveScreenshot(shotPrefix + "_form_open.png");

        WebElement objectInput = wait.until(
                ExpectedConditions.elementToBeClickable(By.id("tproduct"))
        );
        objectInput.clear();
        objectInput.sendKeys("Ботанический сад в Кирове");

        WebElement option = wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.cssSelector(".product-container .pi-popup a.popup-obj[href*='pid=2788664']")
                )
        );
        option.click();

        wait.until(ExpectedConditions.urlContains("pid=2788664"));
        saveScreenshot(shotPrefix + "_object_selected.png");
    }
}