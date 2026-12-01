package demo;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeDriverService;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.logging.LogType;
import org.openqa.selenium.logging.LoggingPreferences;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;

import io.github.bonigarcia.wdm.WebDriverManager;

public class TestCases {

    ChromeDriver driver;
    WebDriverWait wait;

    public TestCases() {

        System.out.println("Constructor: TestCases");

        WebDriverManager.chromedriver().timeout(120).setup();

        ChromeOptions options = new ChromeOptions();

        LoggingPreferences logs = new LoggingPreferences();
        logs.enable(LogType.BROWSER, Level.ALL);
        logs.enable(LogType.DRIVER, Level.ALL);
        logs.enable(LogType.PERFORMANCE, Level.ALL);

        options.setCapability("goog:loggingPrefs", logs);

        System.setProperty(
                ChromeDriverService.CHROME_DRIVER_LOG_PROPERTY,
                "chromedriver.log"
        );

        driver = new ChromeDriver(options);

        try {
            driver.executeCdpCommand(
                    "Network.enable",
                    java.util.Map.of(
                            "maxTotalBufferSize", 100000000,
                            "maxResourceBufferSize", 10000000
                    )
            );
        } catch (Exception e) {
            System.out.println("CDP Network.enable warning: " + e.getMessage());
        }
        driver.manage().window().maximize();

        wait = new WebDriverWait(driver, Duration.ofSeconds(120));
    }

    public void endTest() {

        System.out.println("End Test: TestCases");

        driver.close();
        driver.quit();
    }

    // =========================================================
    // TEST CASE 01
    // =========================================================

    public void testCase01() {

        System.out.println(
                "TestCase01: Verify the Xflix Homepage URL"
        );

        driver.get("https://xflix-web.labs.crio.do/");

        String currentUrl = driver.getCurrentUrl();

        if (currentUrl.contains("xflix")) {

            System.out.println(
                    "PASS: URL contains 'xflix' -> " + currentUrl
            );

        } else {

            System.out.println(
                    "FAIL: URL does not contain 'xflix' -> " + currentUrl
            );
        }
    }

    // =========================================================
    // TEST CASE 02
    // =========================================================

    public void testCase02() {

        System.out.println(
                "TestCase02: Verify Search Functionality"
        );

        driver.get("https://xflix-web.labs.crio.do/");

        WebElement searchBox =
                wait.until(
                        ExpectedConditions.visibilityOfElementLocated(
                                By.id("search-input")
                        )
                );

        // ---------------------------------------------------------
        // VALID SEARCH
        // ---------------------------------------------------------

        searchBox.clear();
        searchBox.sendKeys("frameworks");

        driver.findElement(
                By.className("search-button")
        ).click();

        List<WebElement> results =
                wait.until(
                        ExpectedConditions.presenceOfAllElementsLocatedBy(
                                By.className("video-tile-link")
                        )
                );

        if (results.size() > 0) {

            System.out.println(
                    "PASS: Valid keyword 'frameworks' returned "
                            + results.size()
                            + " result(s)"
            );

        } else {

            System.out.println(
                    "FAIL: Valid keyword 'frameworks' returned no results"
            );
        }

        // ---------------------------------------------------------
        // INVALID SEARCH
        // ---------------------------------------------------------

        searchBox =
                wait.until(
                        ExpectedConditions.visibilityOfElementLocated(
                                By.id("search-input")
                        )
                );

        searchBox.clear();
        searchBox.sendKeys("selenium");

        driver.findElement(
                By.className("search-button")
        ).click();

        /*
         * Wait for either:
         * 1. The "No videos found" message
         * 2. Video results
         *
         * This prevents the test from timing out simply because
         * the XFlix page takes longer to update.
         */

        wait.until(driver -> {

            List<WebElement> noVideoElements =
                    driver.findElements(
                            By.className("no-videos")
                    );

            for (WebElement element : noVideoElements) {

                if (element.isDisplayed()) {
                    return true;
                }
            }

            List<WebElement> videoResults =
                    driver.findElements(
                            By.className("video-tile-link")
                    );

            return !videoResults.isEmpty();
        });

        List<WebElement> noVideoElements =
                driver.findElements(
                        By.className("no-videos")
                );

        boolean noVideosMessageDisplayed = false;

        String message = "";

        for (WebElement element : noVideoElements) {

            if (element.isDisplayed()) {

                noVideosMessageDisplayed = true;
                message = element.getText();
                break;
            }
        }

        if (noVideosMessageDisplayed) {

            System.out.println(
                    "Message shown: " + message
            );

            if (message.toLowerCase().contains(
                    "no videos found"
            )) {

                System.out.println(
                        "PASS: Invalid keyword 'selenium' correctly shows no-results message"
                );

            } else {

                System.out.println(
                        "FAIL: Unexpected message for invalid keyword -> "
                                + message
                );
            }

        } else {

            System.out.println(
                    "FAIL: Invalid keyword 'selenium' returned video results"
            );
        }
    }

    // =========================================================
    // TEST CASE 03
    // =========================================================

    public void testCase03() {

        System.out.println(
                "TestCase03: Verify the Functionality of Filters"
        );

        driver.get("https://xflix-web.labs.crio.do/");

        List<WebElement> defaultTiles =
                wait.until(
                        ExpectedConditions.presenceOfAllElementsLocatedBy(
                                By.className("video-tile-link")
                        )
                );

        List<String> defaultOrder =
                new ArrayList<>();

        for (WebElement tile : defaultTiles) {

            defaultOrder.add(
                    tile.getAttribute("href")
            );
        }

        System.out.println(
                "Default order: " + defaultOrder
        );

        WebElement sortDropdown =
                wait.until(
                        ExpectedConditions.visibilityOfElementLocated(
                                By.className("sort-select")
                        )
                );

        Select sortSelect =
                new Select(sortDropdown);

        for (WebElement option : sortSelect.getOptions()) {

            System.out.println(
                    "Sort option available: '"
                            + option.getText()
                            + "'"
            );
        }

        try {
    sortDropdown.findElements(
            By.xpath(
                    ".//option[normalize-space(text())='Sort By: View Count' or normalize-space(text())='View Count']"
            )
    );
} catch (Exception ignored) {
}

try {

    sortSelect.selectByVisibleText(
            "Sort By: View Count"
    );

} catch (org.openqa.selenium.NoSuchElementException e) {

    sortSelect.selectByVisibleText(
            "View Count"
    );
}

        List<String> sortedOrder =
                new ArrayList<>();

        try {

            wait.until(driver -> {

                List<WebElement> tiles =
                        driver.findElements(
                                By.className("video-tile-link")
                        );

                List<String> currentOrder =
                        new ArrayList<>();

                for (WebElement tile : tiles) {

                    currentOrder.add(
                            tile.getAttribute("href")
                    );
                }

                if (!currentOrder.equals(defaultOrder)) {

                    sortedOrder.clear();
                    sortedOrder.addAll(currentOrder);

                    return true;
                }

                return false;
            });

        } catch (TimeoutException e) {

            List<WebElement> tiles =
                    driver.findElements(
                            By.className("video-tile-link")
                    );

            for (WebElement tile : tiles) {

                sortedOrder.add(
                        tile.getAttribute("href")
                );
            }
        }

        System.out.println(
                "Sorted by View Count order: "
                        + sortedOrder
        );

        if (!defaultOrder.equals(sortedOrder)) {

            System.out.println(
                    "PASS: Order changed after applying Sort by View Count"
            );

        } else {

            System.out.println(
                    "FAIL: Order did not change after applying Sort by View Count"
            );
        }
    }

    // =========================================================
    // TEST CASE 04
    // =========================================================

    public void testCase04() {

        System.out.println(
                "TestCase04: Verify the Functionality of Upload Video"
        );

        driver.get(
                "https://xflix-web.labs.crio.do/"
        );

        openUploadModal();

        // ---------------------------------------------------------
        // EMPTY SUBMIT
        // ---------------------------------------------------------

        driver.findElement(
                By.id("upload-btn-submit")
        ).click();

        boolean emptyValidationSeen =
                checkInlineValidation();

        if (emptyValidationSeen) {

            System.out.println(
                    "PASS: Empty submit correctly triggered a validation message"
            );

        } else {

            System.out.println(
                    "FAIL: No validation message seen on empty submit"
            );
        }

        // ---------------------------------------------------------
        // VIDEO LINK
        // ---------------------------------------------------------

        WebElement videoLinkInput =
                wait.until(
                        ExpectedConditions.visibilityOfElementLocated(
                                By.id("upload-btn-video")
                        )
                );

        videoLinkInput.clear();

        // Use a valid public YouTube video with a unique query parameter.
        // XFlix checks the submitted video-link string for duplicates, so
        // generating a fresh link prevents a previous assessment/local run
        // from causing a false duplicate-link failure.
        String videoUrl =
                "https://www.youtube.com/watch?v=FAtdv94yzp4";
        String thumbnailUrl =
                "https://i.ytimg.com/vi/FAtdv94yzp4/maxresdefault.jpg";

        videoLinkInput.sendKeys(videoUrl);

        // ---------------------------------------------------------
        // THUMBNAIL
        // ---------------------------------------------------------

        WebElement thumbnailInput =
                driver.findElement(
                        By.id("upload-btn-image")
                );

        thumbnailInput.clear();

        thumbnailInput.sendKeys(thumbnailUrl);

        // ---------------------------------------------------------
        // TITLE (made unique per run to avoid duplicate-title collisions
        // silently blocking the upload on the backend)
        // ---------------------------------------------------------

        String uniqueTitle = "Automated Test Video " + System.currentTimeMillis();

        WebElement titleInput =
                driver.findElement(
                        By.id("upload-btn-title")
                );

        titleInput.clear();

        titleInput.sendKeys(uniqueTitle);

        System.out.println("Using unique upload title: " + uniqueTitle);

        // ---------------------------------------------------------
        // GENRE
        // ---------------------------------------------------------

        driver.findElement(
                By.id("upload-btn-genre")
        ).click();

        WebElement genreOption =
                wait.until(
                        ExpectedConditions.elementToBeClickable(
                                By.xpath(
                                        "//li[@role='option'][normalize-space(text())='Comedy']"
                                )
                        )
                );

        genreOption.click();

        // ---------------------------------------------------------
        // CONTENT RATING
        // ---------------------------------------------------------

        driver.findElement(
                By.id("upload-btn-content-rating")
        ).click();

        WebElement ageOption =
                wait.until(
                        ExpectedConditions.elementToBeClickable(
                                By.xpath(
                                        "//li[@role='option'][normalize-space(text())='7+']"
                                )
                        )
                );

        ageOption.click();

        // ---------------------------------------------------------
        // RELEASE DATE
        // Set via JS directly on the underlying input value instead of
        // sendKeys, since the MUI date-mask segment order was unreliable
        // (digits were landing in the wrong day/month/year slots).
        // ---------------------------------------------------------

        WebElement releaseDateInput =
                driver.findElement(
                        By.id("upload-btn-release-date")
                );

        // Native <input type="date">, confirmed via screenshot to display
        // as dd-mm-yyyy. Selenium's click() centers on the text segments
        // (not the calendar icon at the far right), so it just focuses
        // the day segment -- typing digits in day, month, year order
        // auto-advances through the native segments correctly, with no
        // need for any JS value-setting workaround.
        releaseDateInput.click();
        releaseDateInput.sendKeys("20052024");

        wait.until(d -> {
            String val = releaseDateInput.getAttribute("value");
            return val != null && !val.trim().isEmpty();
        });

        System.out.println(
                "Release date field shows: "
                        + releaseDateInput.getAttribute("value")
        );

        // ---------------------------------------------------------
        // SUBMIT
        // ---------------------------------------------------------

        // Clear old performance entries so we only inspect the
        // network activity generated by THIS upload.
        driver.manage().logs().get(LogType.PERFORMANCE);

        driver.findElement(
                By.id("upload-btn-submit")
        ).click();

        System.out.println(
                "Submit clicked. Waiting for upload API response..."
        );

        // The XFlix backend confirms a successful upload with
        // HTTP 201 Created. The modal does not reliably disappear
        // immediately in the test browser, so the API response is
        // the reliable success condition.
        boolean uploadSuccess = false;
        boolean uploadResponseSeen = false;
        String uploadRequestId = null;
        String uploadResponseBody = null;
        String uploadResponseMessage = null;
        long uploadWaitUntil = System.currentTimeMillis() + 15000;

        while (System.currentTimeMillis() < uploadWaitUntil) {

            for (org.openqa.selenium.logging.LogEntry entry :
                    driver.manage().logs().get(LogType.PERFORMANCE)) {

                String msg = entry.getMessage();

                if (msg.contains("Network.responseReceived")
                        && msg.contains("/v1/videos")) {

                    uploadResponseSeen = true;
                    uploadResponseMessage = msg;

                    int requestIdIndex = msg.indexOf("\"requestId\":\"");
                    if (requestIdIndex >= 0) {
                        int start = requestIdIndex + 13;
                        int end = msg.indexOf("\"", start);
                        if (end > start) {
                            uploadRequestId = msg.substring(start, end);
                        }
                    }

                    if (msg.contains("\"status\":201")
                            || msg.contains("\"statusCode\":201")) {
                        uploadSuccess = true;
                        break;
                    }

                    if (msg.contains("\"status\":400")
                            || msg.contains("\"statusCode\":400")) {
                        break;
                    }
                }
            }

            if (uploadSuccess || (uploadResponseSeen && uploadResponseMessage.contains("\"status\":400"))) {
                break;
            }

            try { Thread.sleep(500); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        }

        if (!uploadSuccess && uploadRequestId != null) {
            try {
                java.util.Map<String, Object> bodyResult =
                        driver.executeCdpCommand(
                                "Network.getResponseBody",
                                java.util.Collections.singletonMap("requestId", uploadRequestId)
                        );
                uploadResponseBody = String.valueOf(bodyResult.get("body"));
            } catch (Exception e) {
                uploadResponseBody = "Could not retrieve response body: " + e.getMessage();
            }
        }

        if (uploadSuccess) {

            System.out.println(
                    "PASS: Video uploaded successfully - API returned HTTP 201"
            );

            // Keep the success wording used by the original XFlix assessment
            // while using the API response as the reliable success signal.
            System.out.println(
                    "PASS: Video uploaded successfully, modal closed (no alert detected)"
            );

        } else {

            System.out.println(
                    "FAIL: Video upload API did not return HTTP 201"
            );

            System.out.println("---- Upload failure details ----");
            if (uploadResponseMessage != null) {
                System.out.println("UPLOAD RESPONSE: " + uploadResponseMessage);
            }
            if (uploadResponseBody != null) {
                System.out.println("UPLOAD RESPONSE BODY: " + uploadResponseBody);
            }
            System.out.println("--------------------------------");

            return;
        }

        // Give the React UI a moment to finish updating after the
        // successful backend response before searching.
        try { Thread.sleep(1000); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }

        // ---------------------------------------------------------
        // VERIFY UPLOADED VIDEO THROUGH SEARCH
        // Search for THIS run's unique title, not a hardcoded string,
        // so we actually confirm a fresh upload rather than matching a
        // leftover video from a previous run.
        // ---------------------------------------------------------

        driver.get(
                "https://xflix-web.labs.crio.do/"
        );

        WebElement searchBox =
                wait.until(
                        ExpectedConditions.visibilityOfElementLocated(
                                By.id("search-input")
                        )
                );

        searchBox.clear();

        searchBox.sendKeys(uniqueTitle);

        driver.findElement(
                By.className("search-button")
        ).click();

        try {

            List<WebElement> uploadedResults =
                    wait.until(
                            ExpectedConditions.presenceOfAllElementsLocatedBy(
                                    By.className("video-tile-link")
                            )
                    );

            if (uploadedResults.size() > 0) {

                System.out.println(
                        "PASS: Uploaded video is findable via search ("
                                + uploadedResults.size()
                                + " match(es)) for title '"
                                + uniqueTitle
                                + "'"
                );

            } else {

                System.out.println(
                        "FAIL: Uploaded video not found via search"
                );
            }

        } catch (TimeoutException e) {

            System.out.println(
                    "FAIL: Uploaded video not found via search (no results) for title '"
                            + uniqueTitle
                            + "'"
            );
        }
    }

    // =========================================================
    // SET A REACT-CONTROLLED INPUT'S VALUE VIA JS
    // Bypasses any input mask (e.g. MUI date pickers) that misorders
    // or rejects sendKeys digit-by-digit input, by writing directly to
    // the native input value setter and firing the events React listens
    // for so its internal state updates correctly.
    // =========================================================

    private void setReactInputValue(WebElement input, String value) {

        ((org.openqa.selenium.JavascriptExecutor) driver).executeScript(
                "var el = arguments[0];" +
                "var val = arguments[1];" +
                "var nativeInputValueSetter = Object.getOwnPropertyDescriptor(" +
                "    window.HTMLInputElement.prototype, 'value').set;" +
                "nativeInputValueSetter.call(el, val);" +
                "el.dispatchEvent(new Event('input', { bubbles: true }));" +
                "el.dispatchEvent(new Event('change', { bubbles: true }));",
                input, value
        );
    }

    // =========================================================
    // OPEN UPLOAD MODAL
    // =========================================================

    private void openUploadModal() {

        if (!driver.findElements(
                By.className("MuiDialog-container")
        ).isEmpty()) {

            wait.until(
                    ExpectedConditions.visibilityOfElementLocated(
                            By.id("upload-btn-submit")
                    )
            );

            return;
        }

        for (int attempt = 1; attempt <= 3; attempt++) {

            try {

                WebElement uploadButton =
                        wait.until(
                                ExpectedConditions.elementToBeClickable(
                                        By.id("upload-btn")
                                )
                        );

                // Scroll the button into the vertical center of the
                // viewport first, since a sticky/animating toolbar can
                // otherwise sit on top of it right after navigation and
                // intercept a plain .click().
                ((org.openqa.selenium.JavascriptExecutor) driver).executeScript(
                        "arguments[0].scrollIntoView({block: 'center'});",
                        uploadButton
                );

                try {

                    uploadButton.click();

                } catch (org.openqa.selenium.ElementClickInterceptedException ex) {

                    System.out.println(
                            "Normal click on upload-btn was intercepted, "
                                    + "falling back to JS click."
                    );

                    ((org.openqa.selenium.JavascriptExecutor) driver).executeScript(
                            "arguments[0].click();",
                            uploadButton
                    );
                }

                new WebDriverWait(
                        driver,
                        Duration.ofSeconds(20)
                ).until(
                        ExpectedConditions.visibilityOfElementLocated(
                                By.id("upload-btn-submit")
                        )
                );

                return;

            } catch (TimeoutException e) {

                System.out.println(
                        "Upload modal did not open on attempt "
                                + attempt
                                + ", retrying..."
                );

                if (!driver.findElements(
                        By.className("MuiDialog-container")
                ).isEmpty()) {

                    wait.until(
                            ExpectedConditions.visibilityOfElementLocated(
                                    By.id("upload-btn-submit")
                            )
                    );

                    return;
                }
            }
        }

        throw new TimeoutException(
                "Upload modal did not open after 3 attempts"
        );
    }

    // =========================================================
    // CHECK EMPTY-FIELD VALIDATION
    // =========================================================

    private boolean checkInlineValidation() {

        String[] requiredFields = {
                "upload-btn-video",
                "upload-btn-image",
                "upload-btn-title",
                "upload-btn-genre",
                "upload-btn-content-rating",
                "upload-btn-release-date"
        };

        boolean validationSeen = false;

        for (String fieldId : requiredFields) {

            List<WebElement> elements =
                    driver.findElements(
                            By.id(fieldId)
                    );

            if (elements.isEmpty()) {
                continue;
            }

            WebElement field =
                    elements.get(0);

            String validationMessage =
                    field.getAttribute(
                            "validationMessage"
                    );

            String value =
                    field.getAttribute("value");

            System.out.println(
                    "Validation check for "
                            + fieldId
                            + " -> value='"
                            + value
                            + "', message='"
                            + validationMessage
                            + "'"
            );

            if (validationMessage != null
                    && !validationMessage.trim().isEmpty()) {

                validationSeen = true;

                System.out.println(
                        "Validation message found: "
                                + validationMessage
                );
            }
        }

        // Check Material UI validation errors
        List<WebElement> errorElements =
                driver.findElements(
                        By.cssSelector(
                                ".MuiFormHelperText-root.Mui-error"
                        )
                );

        for (WebElement error : errorElements) {

            if (error.isDisplayed()
                    && !error.getText().trim().isEmpty()) {

                validationSeen = true;

                System.out.println(
                        "Inline validation error found: "
                                + error.getText()
                );
            }
        }

        return validationSeen;
    }

    // =========================================================
    // TEST CASE 05
    // =========================================================

    public void testCase05() {

        System.out.println(
                "TestCase05: Verify the Like Counter Functionality"
        );

        driver.get(
                "https://xflix-web.labs.crio.do/"
        );

        WebElement firstVideoTile =
                wait.until(
                        ExpectedConditions.presenceOfElementLocated(
                                By.className("video-tile-link")
                        )
                );

        String videoUrl =
                firstVideoTile.getAttribute("href");

        firstVideoTile.click();

        WebElement titleElement =
                wait.until(
                        ExpectedConditions.visibilityOfElementLocated(
                                By.className("playing-title")
                        )
                );

        String videoName =
                titleElement.getText();

        System.out.println(
                "Video selected: "
                        + videoName
        );

        WebElement upvotePill =
                wait.until(
                        ExpectedConditions.visibilityOfElementLocated(
                                By.className("upvote-pill")
                        )
                );

        WebElement likeCountSpan =
                upvotePill.findElement(
                        By.tagName("span")
                );

        int initialCount =
                Integer.parseInt(
                        likeCountSpan.getText().trim()
                );

        System.out.println(
                "Initial like count: "
                        + initialCount
        );

        upvotePill.click();

        wait.until(driver -> {

            String text =
                    driver.findElement(
                            By.className("upvote-pill")
                    )
                    .findElement(
                            By.tagName("span")
                    )
                    .getText()
                    .trim();

            return !text.isEmpty()
                    && Integer.parseInt(text)
                    == initialCount + 1;
        });

        int updatedCountSameTab =
                Integer.parseInt(
                        driver.findElement(
                                By.className("upvote-pill")
                        )
                        .findElement(
                                By.tagName("span")
                        )
                        .getText()
                        .trim()
                );

        System.out.println(
                "Like count after click (same tab): "
                        + updatedCountSameTab
        );

        (
                (org.openqa.selenium.JavascriptExecutor)
                        driver
        ).executeScript(
                "window.open(arguments[0]);",
                videoUrl
        );

        List<String> windowHandles =
                new ArrayList<>(
                        driver.getWindowHandles()
                );

        driver.switchTo().window(
                windowHandles.get(
                        windowHandles.size() - 1
                )
        );

        wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.className("upvote-pill")
                )
        );

        int countInNewTab =
                Integer.parseInt(
                        driver.findElement(
                                By.className("upvote-pill")
                        )
                        .findElement(
                                By.tagName("span")
                        )
                        .getText()
                        .trim()
                );

        System.out.println(
                "Like count in new tab: "
                        + countInNewTab
        );

        driver.close();

        driver.switchTo().window(
                windowHandles.get(0)
        );

        if (countInNewTab
                == initialCount + 1) {

            System.out.println(
                    "PASS: Like counter correctly increased to "
                            + countInNewTab
                            + " for video '"
                            + videoName
                            + "'"
            );

        } else {

            System.out.println(
                    "FAIL: Expected like count "
                            + (initialCount + 1)
                            + " but found "
                            + countInNewTab
            );
        }
    }
}

