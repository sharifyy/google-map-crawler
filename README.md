# Google Maps Business Scraper

A powerful command-line tool to extract business information (name, phone, website, address) from Google Maps search results. Built with Java and Selenium, runnable with JBang - no project setup required!

## Features

- 🔍 **Smart Scrolling**: Automatically loads hundreds of results using multiple scroll strategies
- 📞 **Complete Data**: Extracts business name, phone number, website, address, and Google Maps URL
- 🌍 **Multi-language Support**: Works with any language including Persian, Arabic, Chinese, etc.
- 📊 **CSV Export**: Saves results in UTF-8 encoded CSV files compatible with Excel and Google Sheets
- ⚡ **Simple to Use**: Single command execution with JBang - no compilation needed
- 🎯 **Progress Tracking**: Real-time progress indicators and detailed statistics

## Prerequisites

You need Java 11 or higher and JBang installed on your system.

### Installing Java

#### Option 1: Using SDKMAN (Recommended - Linux/Mac/WSL)

```bash
# Install SDKMAN
curl -s "https://get.sdkman.io" | bash
source "$HOME/.sdkman/bin/sdkman-init.sh"

# Install Java (latest LTS version)
sdk install java

# Verify installation
java -version
```

#### Option 2: Manual Installation

**Ubuntu/Debian:**
```bash
sudo apt update
sudo apt install openjdk-17-jdk
```

**macOS (with Homebrew):**
```bash
brew install openjdk@17
```

**Windows:**
Download and install from [Adoptium](https://adoptium.net/) or [Oracle](https://www.oracle.com/java/technologies/downloads/)

### Installing JBang

#### Option 1: Using SDKMAN (Recommended)

```bash
sdk install jbang
```

#### Option 2: Using curl (Linux/Mac)

```bash
curl -Ls https://sh.jbang.dev | bash -s - app setup
```

#### Option 3: Using Homebrew (macOS)

```bash
brew install jbang
```

#### Option 4: Using Chocolatey (Windows)

```powershell
choco install jbang
```

#### Verify Installation

```bash
jbang version
```

## Installation

Clone this repository or download the `maps.java` file:

```bash
git clone https://github.com/yourusername/gmaps-scraper.git
cd gmaps-scraper
```

## Usage

### Basic Command

```bash
jbang maps.java --business_type "restaurant" --location "New York"
```

### Command-Line Options

| Option | Short | Required | Description | Example |
|--------|-------|----------|-------------|---------|
| `--business_type` | `-bt` | Yes | Type of business to search for | `restaurant`, `cafe`, `plumber` |
| `--location` | `-l` | Yes | City or area to search in | `New York`, `London` |
| `--max_results` | `-m` | No | Maximum number of results (default: 500) | `200`, `1000` |
| `--headless` | `-h` | No | Run without opening browser window | (flag, no value) |

### Examples

**Search for cafes in Kermanshah (Persian text):**
```bash
jbang maps.java -bt کافه cafe -l کرمانشاه Kermanshah
```

**Search for restaurants with result limit:**
```bash
jbang maps.java -bt restaurant -l "Los Angeles" --max_results 200
```

**Search in headless mode (faster, no GUI):**
```bash
jbang maps.java -bt "hair salon" -l Chicago -h
```

**Multi-word business types and locations:**
```bash
jbang maps.java -bt coffee shop -l San Francisco California
```

**Search with specific business category:**
```bash
jbang maps.java -bt "pizza restaurant" -l "Brooklyn, New York"
```

## Output

Results are saved in the `output/` directory as CSV files:

```
output/coffee_shop_San_Francisco_California.csv
```

### CSV Format

The CSV file contains the following columns:

1. **Name** - Business name
2. **Phone** - Phone number (or "N/A" if not available)
3. **Website** - Website URL (if available)
4. **Address** - Physical address (if available)
5. **Google Maps URL** - Direct link to the business on Google Maps

### Example Output

```
Name,Phone,Website,Address,Google Maps URL
Cafe Dolce,+1 415-555-0123,https://cafedolce.com,"123 Market St, SF",https://maps.google.com/?cid=...
Blue Bottle Coffee,+1 415-555-0456,https://bluebottle.com,"456 Mission St, SF",https://maps.google.com/?cid=...
```

## How It Works

1. **Search**: Opens Google Maps and performs your search query
2. **Scroll**: Intelligently scrolls through results using multiple strategies to load all available businesses
3. **Extract**: Visits each business page and extracts details
4. **Save**: Exports all data to a UTF-8 encoded CSV file

The scraper uses three scroll strategies:
- Direct scrolling of the results container
- Scrolling to the last visible element
- "Bounce" scrolling (up then down) to trigger lazy loading

## Tips for Best Results

- **Be Specific**: Use detailed business types like "italian restaurant" instead of just "restaurant"
- **Use English + Local**: Combine English and local language terms for better coverage (e.g., `کافه cafe`)
- **Adjust Max Results**: Start with default 500, increase if needed
- **Headless Mode**: Use `-h` flag for faster execution when you don't need to see the browser
- **Multiple Searches**: Run separate searches for different areas to collect more data

## Troubleshooting

### Chrome Driver Issues

If you see warnings about CDP version mismatch, the script will still work. To eliminate warnings, ensure Chrome/Chromium is up to date:

```bash
# Ubuntu/Debian
sudo apt update && sudo apt upgrade google-chrome-stable

# macOS
brew upgrade --cask google-chrome
```

### Slow Scrolling

If scrolling seems slow or stops early:
- Try running without headless mode to see what's happening
- Increase `--max_results` if you want more than 500
- Check your internet connection speed

### No Results Found

- Verify the business type exists in that location
- Try broader search terms
- Check if Google Maps has results for your query in a regular browser

## Legal & Ethical Considerations

- This tool is for personal use and research purposes
- Respect Google's Terms of Service and rate limits
- Don't use for spam or unsolicited marketing
- Be mindful of data privacy and local regulations
- Consider using Google's official APIs for commercial applications

## Dependencies

All dependencies are automatically downloaded by JBang:

- Selenium WebDriver 4.27.0
- WebDriverManager 5.9.2
- PicoCLI 4.7.5
- OpenCSV 5.9

## Contributing

Contributions are welcome! Please feel free to submit a Pull Request.

## License

MIT License - feel free to use and modify as needed.

## Acknowledgments

- Built with [JBang](https://www.jbang.dev/) - scripting Java made easy
- Uses [Selenium](https://www.selenium.dev/) for browser automation
- [WebDriverManager](https://github.com/bonigarcia/webdrivermanager) for automatic driver management

---

**Note**: This tool automates web browsing. Always ensure you're complying with the terms of service of the websites you're accessing.
