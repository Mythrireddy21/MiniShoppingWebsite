MINI SHOPPING WEBSITE - JAVA 21 + MYSQL

FEATURES
- Display products from MySQL in a browser.
- Add products to a shared demo shopping cart.
- Show quantities and total price.
- Remove products from the cart.

REQUIREMENTS
- Java JDK 21
- MySQL Server and MySQL Workbench
- MySQL Connector/J .jar file

STEP 1 - DATABASE
1. Open MySQL Workbench and connect to your local server.
2. Open database.sql from this project.
3. Execute the whole script.
4. It creates mini_shopping, products, cart_items and four sample products.

STEP 2 - MYSQL CONNECTOR
1. Copy your MySQL Connector/J .jar file into this project's lib folder.
2. Open src/com/minishopping/DBConnection.java.
3. Replace YOUR_MYSQL_PASSWORD with your MySQL password.
4. Save the file.

STEP 3 - OPEN IN VS CODE
Open the MiniShoppingWebsite folder in VS Code.
Choose Terminal > New Terminal.
Make sure the terminal path ends with MiniShoppingWebsite.

STEP 4 - COMPILE (Windows PowerShell)
javac --add-modules jdk.httpserver -cp "lib/*" -d out src/com/minishopping/*.java

STEP 5 - RUN
java --add-modules jdk.httpserver -cp "out;lib/*" com.minishopping.ShoppingServer

STEP 6 - OPEN WEBSITE
Open Chrome and visit http://localhost:8080

Keep the terminal open while using the website. Stop it with Ctrl+C.

NOTE
This is a beginner local demo. The cart is shared by all visitors to this local demo.
There are no accounts, payments or production security features. Do not deploy it publicly as-is.
