///usr/bin/env jbang "$0" "$@" ; exit $?
//DEPS org.seleniumhq.selenium:selenium-java:4.27.0
//DEPS io.github.bonigarcia:webdrivermanager:5.9.2
//DEPS info.picocli:picocli:4.7.5
//DEPS com.opencsv:opencsv:5.9

import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

import org.openqa.selenium.*;
import org.openqa.selenium.chrome.*;
import org.openqa.selenium.support.ui.*;
import io.github.bonigarcia.wdm.WebDriverManager;

import com.opencsv.CSVWriter;

import java.io.File;
import java.io.FileWriter;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.*;

@Command(name = "gmaps", description = "Scrape phone numbers from Google Maps", mixinStandardHelpOptions = true)
public class maps implements Runnable {

    @Option(names = {"--business_type", "-bt"}, required = true, description = "Business type", arity = "1..*")
    private List<String> businessType = new ArrayList<>();

    @Option(names = {"--location", "-l"}, required = true, description = "Location", arity = "1..*")
    private List<String> locationParts = new ArrayList<>();

    @Option(names = {"--max_results", "-m"}, description = "Maximum results to collect (default: 500)")
    private int maxResults = 500;

    @Option(names = {"--headless", "-h"}, description = "Run in headless mode")
    private boolean headless = false;

    public static void main(String[] args) {
        new CommandLine(new maps()).execute(args);
    }

    @Override
    public void run() {
        String business = String.join(" ", businessType);
        String location = String.join(" ", locationParts);
        System.out.println("Searching for: " + business + " in " + location);
        System.out.println("Target: " + maxResults + " results\n");

        new File("output").mkdirs();

        WebDriverManager.chromedriver().setup();
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--lang=en");
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");
        options.addArguments("--disable-blink-features=AutomationControlled");
        options.setExperimentalOption("prefs", Map.of("intl.accept_languages", "en-US,en"));
        
        if (headless) {
            options.addArguments("--headless=new");
        }

        WebDriver driver = new ChromeDriver(options);
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));

        try {
            driver.get("https://www.google.com/maps");
            driver.manage().window().maximize();

            // Accept cookies if they appear
            try {
                WebElement accept = wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//button[contains(., 'Accept') or contains(., 'I agree') or @aria-label='Accept all']")));
                accept.click();
                Thread.sleep(1000);
            } catch (Exception e) {}

            // Find search box
            WebElement searchBox = wait.until(ExpectedConditions.elementToBeClickable(By.id("searchboxinput")));
            searchBox.clear();
            searchBox.sendKeys(business + " " + location);
            searchBox.sendKeys(Keys.ENTER);

            // Wait for results
            wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("a.hfpxzc")));
            Thread.sleep(2000);

            // Find the scrollable results panel
            WebElement scrollableDiv = wait.until(ExpectedConditions.presenceOfElementLocated(
                By.cssSelector("div[role='feed']")));

            Set<String> urls = new LinkedHashSet<>();
            int consecutiveNoChange = 0;
            int lastSize = 0;
            int scrollAttempts = 0;

            System.out.println("Scrolling through results...");

            // Aggressive scrolling loop
            while (urls.size() < maxResults && consecutiveNoChange < 10) {
                // Collect current links
                List<WebElement> links = driver.findElements(By.cssSelector("a.hfpxzc"));
                for (WebElement link : links) {
                    String href = link.getAttribute("href");
                    if (href != null) {
                        urls.add(href);
                    }
                }

                // Check if we got new results
                if (urls.size() == lastSize) {
                    consecutiveNoChange++;
                } else {
                    consecutiveNoChange = 0;
                    System.out.println("Collected " + urls.size() + " businesses so far...");
                }
                lastSize = urls.size();

                // Multiple scroll strategies to trigger loading
                scrollAttempts++;
                
                // Strategy 1: Scroll the feed container
                ((JavascriptExecutor) driver).executeScript(
                    "arguments[0].scrollTop = arguments[0].scrollHeight;", scrollableDiv);
                
                Thread.sleep(800);
                
                // Strategy 2: Scroll to last element
                if (!links.isEmpty()) {
                    ((JavascriptExecutor) driver).executeScript(
                        "arguments[0].scrollIntoView({block: 'end'});", links.get(links.size() - 1));
                }
                
                Thread.sleep(800);
                
                // Strategy 3: Small scroll back and forth to trigger lazy loading
                if (scrollAttempts % 3 == 0) {
                    ((JavascriptExecutor) driver).executeScript(
                        "arguments[0].scrollBy(0, -200);", scrollableDiv);
                    Thread.sleep(300);
                    ((JavascriptExecutor) driver).executeScript(
                        "arguments[0].scrollBy(0, 400);", scrollableDiv);
                }
                
                Thread.sleep(1000);

                // Check for "You've reached the end" message
                try {
                    WebElement endMessage = driver.findElement(By.xpath(
                        "//*[contains(text(), \"You've reached the end\") or " +
                        "contains(text(), 'reached the end') or " +
                        "contains(text(), 'no more results')]"));
                    if (endMessage.isDisplayed()) {
                        System.out.println("Reached end of results.");
                        break;
                    }
                } catch (org.openqa.selenium.NoSuchElementException e) {
                    // Continue scrolling
                }
            }

            System.out.println("\nFound " + urls.size() + " businesses. Extracting details...\n");

            List<String[]> data = new ArrayList<>();
            int count = 0;

            for (String url : urls) {
                count++;
                try {
                    driver.get(url);
                    Thread.sleep(2000);

                    String name = "";
                    String phone = "";
                    String website = "";
                    String address = "";

                    try { 
                        name = driver.findElement(By.cssSelector("h1.DUwDvf.lfPIob")).getText(); 
                    } catch (Exception e) {}

                    try {
                        phone = driver.findElement(By.cssSelector("button[data-item-id^='phone'] .Io6YTe")).getText();
                    } catch (Exception e) {}

                    try {
                        website = driver.findElement(By.cssSelector("a[data-item-id='authority']")).getAttribute("href");
                    } catch (Exception e) {}

                    try {
                        address = driver.findElement(By.cssSelector("button[data-item-id^='address'] .Io6YTe")).getText();
                    } catch (Exception e) {}

                    if (!name.isEmpty()) {
                        data.add(new String[]{name, phone.isEmpty() ? "N/A" : phone, website, address, url});
                        if (!phone.isEmpty()) {
                            System.out.println("[" + count + "/" + urls.size() + "] ✓ " + name + " → " + phone);
                        } else {
                            System.out.println("[" + count + "/" + urls.size() + "] ○ " + name + " (no phone)");
                        }
                    }
                } catch (Exception e) {
                    System.out.println("[" + count + "/" + urls.size() + "] ✗ Failed to extract details");
                }
            }

            // Save to CSV
            String filename = "output/" + business.replaceAll("[^\\w-]", "_") + "_" + 
                             location.replaceAll("[^\\w-]", "_") + ".csv";
            try (CSVWriter writer = new CSVWriter(new FileWriter(filename, StandardCharsets.UTF_8))) {
                writer.writeNext(new String[]{"Name", "Phone", "Website", "Address", "Google Maps URL"});
                writer.writeAll(data);
            }

            long withPhone = data.stream().filter(row -> !row[1].equals("N/A")).count();

            System.out.println("\n" + "=".repeat(60));
            System.out.println("SUCCESS! Results saved to: " + filename);
            System.out.println("Total businesses: " + data.size());
            System.out.println("With phone numbers: " + withPhone);
            System.out.println("Without phone numbers: " + (data.size() - withPhone));
            System.out.println("=".repeat(60));

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            driver.quit();
        }
    }
}
