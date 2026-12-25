package util;

import java.net.URI;
import java.net.URISyntaxException;
import java.net.URLDecoder;
import java.io.UnsupportedEncodingException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import javax.naming.Context;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;

/**
 * On Render: DATABASE_URL is set, so connect to the online Postgres database.
 * In NetBeans: DATABASE_URL is not set, so use GlassFish + Derby as before.
 */
public class DBConnection {

    private static boolean tablesReady = false;

    public static Connection getConnection() throws SQLException {
        String databaseUrl = System.getenv("DATABASE_URL");
        if (databaseUrl != null && !databaseUrl.trim().isEmpty()) {
            return getPostgresConnection(databaseUrl.trim());
        }
        return getGlassFishConnection();
    }

    private static Connection getGlassFishConnection() throws SQLException {
        try {
            Context context = new InitialContext();
            DataSource dataSource = (DataSource)
                    context.lookup("jdbc/myDatasource");
            return dataSource.getConnection();
        } catch (NamingException ex) {
            throw new SQLException(
                    "Unable to locate TIGO database resource.", ex);
        }
    }

    // Converts postgresql://user:password@host:port/name to JDBC format.
    private static Connection getPostgresConnection(String databaseUrl)
            throws SQLException {
        try {
            Class.forName("org.postgresql.Driver");
            URI uri = new URI(databaseUrl);
            String[] login = uri.getRawUserInfo().split(":", 2);
            int port = uri.getPort() == -1 ? 5432 : uri.getPort();
            String jdbcUrl = "jdbc:postgresql://" + uri.getHost() + ":"
                    + port + uri.getRawPath();

            Properties properties = new Properties();
            properties.setProperty("user", URLDecoder.decode(login[0], "UTF-8"));
            properties.setProperty("password",
                    URLDecoder.decode(login[1], "UTF-8"));
            Connection connection =
                    DriverManager.getConnection(jdbcUrl, properties);
            try {
                createTablesOnce(connection);
                return connection;
            } catch (SQLException ex) {
                connection.close();
                throw ex;
            }
        } catch (ClassNotFoundException ex) {
            throw new SQLException("Postgres driver is missing.", ex);
        } catch (URISyntaxException | UnsupportedEncodingException
                | RuntimeException ex) {
            // The URL holds the password, so it is not put in the message.
            throw new SQLException("DATABASE_URL has an invalid format.");
        }
    }

    private static synchronized void createTablesOnce(Connection connection)
            throws SQLException {
        if (!tablesReady) {
            PostgresTables.create(connection);
            tablesReady = true;
        }
    }
}
