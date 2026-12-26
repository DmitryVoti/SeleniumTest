package tests;

import org.junit.Assert;
import org.junit.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;

import java.io.IOException;
import java.util.List;

public class CdsVyatkaTest extends BaseTest {
    private static final String URL = "https://m.cdsvyatka.com";

    @Test
    public void scenario1BusInfoOnMap() throws IOException {
        driver.get(URL);
        saveScreenshot("screenshots/cds_s1_home.png");

        try {
            selectCityAndRouteAndStop("1", "50010", "307");
            saveScreenshot("screenshots/cds_s1_selected.png");

            clickPrediction();
            WebElement firstRow = waitForForecastRow();
            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            saveScreenshot("screenshots/cds_s1_forecast.png");

            WebElement mapLink = firstRow.findElement(By.cssSelector("td.likehref"));
            mapLink.click();

            if (driver.getWindowHandles().size() > 1) {
                for (String handle : driver.getWindowHandles()) {
                    driver.switchTo().window(handle);
                }
            }

            WebElement popupContent = clickAnyMarkerAndWaitPopup();
            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            saveScreenshot("screenshots/cds_s1_map_popup.png");

            String infoText = popupContent.getText().trim();
            System.out.println("Карточка транспорта:\n" + infoText);

            Assert.assertFalse("Карточка транспорта не должна быть пустой", infoText.isBlank());
            Assert.assertTrue("Ожидался гос. номер в карточке", infoText.contains("Гос. номер"));
            Assert.assertTrue("Ожидалась модель в карточке", infoText.contains("Модель"));
        } catch (AssertionError | RuntimeException e) {
            saveScreenshot("screenshots/cds_s1_fail.png");
            throw e;
        }
    }

    private WebElement clickAnyMarkerAndWaitPopup() {
        By markersLocator = By.cssSelector("canvas.leaflet-marker-icon.leaflet-clickable");
        List<WebElement> markers = wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(markersLocator));
        Assert.assertFalse("На карте не найдено ни одной иконки транспорта", markers.isEmpty());

        for (WebElement marker : markers) {
            try {
                wait.until(ExpectedConditions.elementToBeClickable(marker)).click();
            } catch (RuntimeException e) {
                ((JavascriptExecutor) driver).executeScript("arguments[0].click();", marker);
            }

            try {
                return new org.openqa.selenium.support.ui.WebDriverWait(driver, java.time.Duration.ofSeconds(3))
                        .until(ExpectedConditions.visibilityOfElementLocated(
                                By.cssSelector(".leaflet-popup .leaflet-popup-content")
                        ));
            } catch (org.openqa.selenium.TimeoutException ignored) {
                // Пробуем следующий
            }
        }

        Assert.fail("Ни по одному маркеру на карте не открылся попап с характеристиками");
        return null;
    }

    @Test
    public void scenario2ArrivalForecast() throws IOException {
        driver.get(URL);
        saveScreenshot("screenshots/cds_s2_home.png");

        try {
            selectCityAndRouteAndStop("1", "50010", "307");
            saveScreenshot("screenshots/cds_s2_selected.png");

            clickPrediction();
            WebElement firstRow = waitForForecastRow();
            saveScreenshot("screenshots/cds_s2_forecast.png");

            List<WebElement> cells = firstRow.findElements(By.tagName("td"));
            Assert.assertTrue("В строке прогноза ожидалось минимум 4 ячейки", cells.size() >= 4);

            String routeText = cells.get(0).getText().trim();
            String minutesText = firstRow.findElement(By.cssSelector("td.minutes")).getText().trim();
            String directionText = cells.get(2).getText().trim();
            String govNumberText = cells.get(3).getText().trim();

            System.out.printf("Прогноз: маршрут='%s', через='%s', направление='%s', гос.номер='%s'%n",
                    routeText, minutesText, directionText, govNumberText);

            Assert.assertTrue("Ожидался маршрут Т1, получено: " + routeText, routeText.contains("Т1"));
            Assert.assertTrue("Ожидалось время в минутах, получено: " + minutesText, minutesText.contains("мин"));
            Assert.assertFalse("Гос. номер не должен быть пустым", govNumberText.isBlank());
        } catch (AssertionError | RuntimeException e) {
            saveScreenshot("screenshots/cds_s2_fail.png");
            throw e;
        }
    }

    private void selectCityAndRouteAndStop(String cityValue, String marshValue, String stopValue) {
        WebElement cityEl = wait.until(ExpectedConditions.elementToBeClickable(By.id("id_CitySelect")));
        selectByValueWithRetry(By.id("id_CitySelect"), cityValue);

        // Ждём поак обновится список маршрутов
        wait.until(ExpectedConditions.presenceOfElementLocated(
                By.cssSelector("#id_MarshSelect option[value='" + marshValue + "']")
        ));
        selectByValueWithRetry(By.id("id_MarshSelect"), marshValue);

        // Ждём option остановки
        wait.until(d -> {
            List<WebElement> opts = d.findElements(
                    By.cssSelector("#id_StopSelect option[value='" + stopValue + "']")
            );
            if (opts.isEmpty()) {
                return false;
            }
            try {
                return opts.get(0).isEnabled();
            } catch (org.openqa.selenium.StaleElementReferenceException e) {
                return false;
            }
        });
        selectByValueWithRetry(By.id("id_StopSelect"), stopValue);
    }

    private void selectByValueWithRetry(By selectLocator, String value) {
        wait.until(driver -> {
            try {
                WebElement selectElement = driver.findElement(selectLocator);
                new Select(selectElement).selectByValue(value);
                String selected = new Select(driver.findElement(selectLocator))
                        .getFirstSelectedOption()
                        .getAttribute("value");
                return value.equals(selected);
            } catch (org.openqa.selenium.StaleElementReferenceException
                     | org.openqa.selenium.NoSuchElementException e) {
                return false;
            }
        });
    }

    private void clickPrediction() {
        WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(By.id("id_buttonPrediction")));
        btn.click();
    }

    private WebElement waitForForecastRow() {
        By rowLocator = By.cssSelector("table tbody tr td.minutes");
        WebElement minutesCell = wait.until(ExpectedConditions.visibilityOfElementLocated(rowLocator));
        return minutesCell.findElement(By.xpath("./ancestor::tr[1]"));
    }
}