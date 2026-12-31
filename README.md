# Girar POS

Girar POS is a Java Capstone 2 project for Year Up United. It is a customizable Ethiopian restaurant ordering application inspired by [Girar Bar & Restaurant](https://girars.com) in Seattle.

The project includes a console application and a JavaFX desktop register. Both use the same Java models, pricing rules and receipt files.

## Features

- Custom platters with three sizes, preparation options, ingredients and extra portions
- Vegetarian platters limited to fasting-friendly ingredients
- Four signature platters that can be customized without changing the original recipe
- Drinks and sides, item quantities, order editing, copying and removal
- Desktop quick-add ordering and keyboard shortcuts
- Order review, checkout and itemized text receipts
- Receipt history, search, preview and printing through the system printing application
- Automatic receipt preview after desktop checkout

## Technologies

Java 17, Maven, JavaFX 17, JUnit 5, IntelliJ IDEA, Git and GitHub.

## Run the application

1. Clone the repository and open the project folder in IntelliJ IDEA.
2. Set the project SDK to Java 17 and load the Maven project using `pom.xml`.
3. Run either entry point using the green Run button:

| Application | Entry point                            |
| ----------- | -------------------------------------- |
| Console     | `com.pluralsight.GirarPosApp`          |
| Desktop     | `com.pluralsight.GirarDesktopLauncher` |

The desktop application can also be launched from the Maven panel under Plugins → javafx → javafx:run. This is the supported JavaFX runtime configuration. Running the launcher directly in IntelliJ may display a JavaFX classpath warning.

Run from the project root so both interfaces use the same `receipts/` folder.

### Desktop shortcuts

| Key | Action     |
| --- | ---------- |
| F1  | All items  |
| F2  | Signatures |
| F3  | Platters   |
| F4  | Drinks     |
| F5  | Sides      |
| F9  | Checkout   |

## Project structure

```text
src/
  main/
    java/com/pluralsight/
      GirarPosApp.java
      GirarDesktopLauncher.java
      model/
      service/
      data/
      ui/
        console/
        gui/
    resources/
      girar_prices.properties
      girar_gui.css
      girar-round-logo.png
  test/java/com/pluralsight/
    model/
    service/
    data/
docs/diagrams/
```

Prices are loaded from `girar_prices.properties`. The application uses `BigDecimal` for currency calculations. `OrderService` handles checkout and `ReceiptFileManager` saves receipts as UTF-8 text files using the `yyyyMMdd-HHmmss.txt` filename format. Existing receipts are not overwritten. The order is preserved if saving fails.

The graphical receipt preview reads the original saved file rather than recalculating past prices. Printing sends the original text file to the system printing application, with a manual fallback if printing is unavailable. Generated receipts are excluded from Git.

## Testing

Run Maven → Lifecycle → test in IntelliJ, or run `mvn test` from the project root if Maven is installed.

Original Capstone 2 test result: **63 passed, 0 failures, 0 errors, 0 skipped** (December 4, 2026).

| Area                           | Tests  |
| ------------------------------ | -----: |
| Model validation               | 22     |
| Pricing                        | 12     |
| Signature recipes              | 6      |
| Order management               | 10     |
| Receipt formatting and storage | 10     |
| Checkout                       | 3      |
| **Total**                      | **63** |

File tests use JUnit temporary directories instead of the actual receipt folder. The tests cover selected business rules and file operations; desktop interactions require manual testing. Physical printer output has not been verified.

## Technical diagrams

- [UML class diagram](docs/diagrams/uml_class_diagram.svg)
- [System architecture](docs/diagrams/system_architecture.svg)
- [Application flowchart](docs/diagrams/application_flowchart.svg)
- [Checkout sequence diagram](docs/diagrams/sequence_diagram.svg)
- [Use case diagram](docs/diagrams/use_case_diagram.svg)

## Girar Market Integration

After completing Capstone 2, I connected Girar POS with my Capstone 3 e commerce project.

The desktop register now includes an Online Orders section where authorized administrators can retrieve customer orders from Girar Market.

### Online Order Features

- Secure administrator sign in
- Automatic order refresh every 15 seconds while the dashboard is active
- Order status filters and status counts
- Customer and pickup information
- Separate grocery and restaurant item groups
- Customized meal preparation details
- Order totals and status information
- Confirmation before changing order status
- Connection error handling and recovery

Orders progress through NEW, ACCEPTED, PREPARING, READY and COMPLETED.

The original register and receipt history remain available independently of the online order dashboard.

### Running Online Orders

Start the Girar Market backend before opening Online Orders.

The default API address is http://127.0.0.1:8080.

To configure a different API address, set the GIRAR_MARKET_API_URL environment variable before starting the desktop application.

Sign in with an authorized administrator account. The API client keeps the authentication token in memory.

### Additional Technologies

Java HttpClient, Jackson JSON processing, REST APIs and JavaFX background tasks.

### Integrated Test Results

The integrated POS passed 101 automated tests with no failures, errors or skipped tests on December 30, 2026.

The tests include the original restaurant business rules and additional API client, configuration, order status and customization tests.

The original technical diagrams describe the standalone Capstone 2 register.

### Related Projects

- [Girar Market API](https://github.com/nebiyumekonnen10/girar_market)
- [Girar Market Storefront](https://github.com/nebiyumekonnen10/girar_market_client)
- [Integration Guide](https://github.com/nebiyumekonnen10/girar_market/blob/main/docs/integration_guide.md)

## Academic project

Year Up United — Java Software Development

Capstone II: The Custom
