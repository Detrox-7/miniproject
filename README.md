# Online Book Store (Servlets + HTML)

A small Java 17 Maven WAR project for Apache Tomcat 10.1+. All pages are HTML emitted by Jakarta Servlets. It has no database, JSP, template engine, JavaScript framework, or application framework.

## Requirements

- JDK 17 or newer (set `JAVA_HOME` to the JDK, not a JRE)
- Apache Maven 3.8+
- Apache Tomcat 10.1.x (Tomcat 10.1 implements Jakarta Servlet 6.0)
- VS Code with the **Extension Pack for Java** and **Maven for Java** extensions

## Open and build in VS Code

1. Install the JDK and Maven, then verify in a terminal: `java -version` and `mvn -version`.
2. In VS Code, choose **File → Open Folder…** and select the `online-book-store` project folder containing this README and `pom.xml`. Do not open `target/online-book-store`; Maven creates that folder as part of the build, and it is not the project root.
3. If prompted, install the recommended Java and Maven extensions. Allow the Java extension to import the Maven project.
4. Open **Terminal → New Terminal**, confirm the terminal is in this project folder, and run:

   ```shell
   mvn clean package
   ```

5. A successful build creates `target/online-book-store.war`.

If the terminal prompt ends in `target\online-book-store>`, return to the project root with `Set-Location ..\..` before running Maven.

## Deploy to Tomcat 10.1

1. Stop Tomcat if it is running.
2. Copy `target/online-book-store.war` into Tomcat's `webapps` directory.
3. Start Tomcat (`bin\startup.bat` on Windows, or `bin/startup.sh` on macOS/Linux) and wait for deployment to finish.
4. Open `http://localhost:8080/online-book-store/`.

Tomcat deploys the WAR under `/online-book-store`. If you rename the WAR, the URL context path changes to match its filename. The app can also be run from VS Code using a Tomcat server extension: add the local Tomcat 10.1 installation, deploy the WAR, then use the server panel to start it.

## Credentials and walkthrough

| Username | Password |
| --- | --- |
| `student` | `book123` |
| `admin` | `admin123` |

1. Visit the app and sign in. Try a wrong password to see the validation message.
2. On Home, see the active session count and home visit count.
3. Browse the catalogue; submit an Add to cart form with a quantity from 1 to 99.
4. Open Cart to review quantities, line totals, and the grand total. Remove a line or check out.
5. Checkout shows the order summary and clears the cart. Sign out using the POST button.
6. Sign in again and check **Remember my username**. The username is stored in a 30-day HttpOnly cookie; the password is never stored.
7. Open a private/incognito window and try `/online-book-store/catalog`; you should be redirected to sign in.

## Included servlet topics

- Servlet lifecycle: `PageServlet.init()` reads the catalogue and currency setting; `destroy()` is managed by the container. The page servlet uses `load-on-startup`.
- `ServletContext` context parameter, shared catalogue, visit counter, and active-session counter are initialized by the application listener.
- `ServletConfig` init parameter supplies the currency label (`Rs.`).
- `web.xml` declares servlets, filters, welcome file, 20-minute session timeout, tracking modes, and error pages.
- Authentication filter protects every route other than login and error rendering. Request log filter records method, URI, response status, duration, and client address in the Tomcat log.
- Cart mutations and checkout/logout use POST and redirect after successful mutation. Unknown book IDs return 404; malformed quantities and IDs return 400. Output containing usernames/book text is HTML-escaped.
- Session URL rewriting is enabled as a Servlet container fallback. Tomcat normally uses the HttpOnly session cookie; `encodeURL`/`encodeRedirectURL` add a session URL parameter when the client does not accept cookies.

## Troubleshooting

- **`mvn` is not recognized:** install Maven and add its `bin` folder to `PATH`, then open a new VS Code terminal.
- **Wrong Java version:** set `JAVA_HOME` to a JDK 17+ installation and make sure `java -version` reports that version.
- **HTTP 404 at the app URL:** confirm Tomcat finished deployment, the WAR is named `online-book-store.war`, and the URL includes `/online-book-store/`.
- **Jakarta class or method errors:** use Tomcat 10.1+, not Tomcat 9 (which uses the older `javax.servlet` API).
- **Port 8080 is occupied:** change Tomcat's HTTP connector port in `conf/server.xml` and use that port in the URL.
- **Inspect logs:** check Tomcat's `logs/catalina.*` or `logs/localhost.*` for startup failures and request entries.

## Notes

This is a teaching demo: credentials are hard-coded and there is no payment processing or persistent storage. Session carts are cleared when a session expires or Tomcat restarts. For a real deployment, use a proper identity provider, TLS, durable storage, and production security controls.
