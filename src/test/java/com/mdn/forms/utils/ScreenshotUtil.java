package com.mdn.forms.utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Takes a browser screenshot and saves it to reports/screenshots/.
 * Returns the path relative to the reports/ folder, so the Extent HTML report can link to it.
 */
public final class ScreenshotUtil {

    private static final Logger log = LogManager.getLogger(ScreenshotUtil.class);
    public static final Path SCREENSHOT_DIR = Paths.get("reports", "screenshots");
    private static final DateTimeFormatter STAMP = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

    private ScreenshotUtil() {
    }

    public static String capture(WebDriver driver, String name) {
        if (driver == null) {
            return null;
        }
        try {
            Files.createDirectories(SCREENSHOT_DIR);
            String safeName = name.replaceAll("[^A-Za-z0-9_-]", "_");
            String fileName = safeName + "_" + LocalDateTime.now().format(STAMP) + ".png";
            File src = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            Path target = SCREENSHOT_DIR.resolve(fileName);
            Files.copy(src.toPath(), target, StandardCopyOption.REPLACE_EXISTING);
            log.info("Screenshot saved: {}", target);
            return "screenshots/" + fileName;
        } catch (IOException | RuntimeException e) {
            log.error("Could not take screenshot for {}: {}", name, e.getMessage());
            return null;
        }
    }
}
