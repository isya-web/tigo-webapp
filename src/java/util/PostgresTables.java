package util;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

/** Creates the TIGO tables in the online database if they do not exist. */
class PostgresTables {

    static void create(Connection connection) throws SQLException {
        try (Statement statement = connection.createStatement()) {
            statement.execute("CREATE SCHEMA IF NOT EXISTS APP");
            statement.execute("CREATE TABLE IF NOT EXISTS APP.CUSTOMER ("
                    + "CUSTOMER_ID INTEGER NOT NULL PRIMARY KEY, "
                    + "CUSTOMER_CODE VARCHAR(20), "
                    + "FULL_NAME VARCHAR(100), "
                    + "PHONE VARCHAR(20), "
                    + "ADDRESS VARCHAR(250), "
                    + "EMAIL VARCHAR(254), "
                    + "PASSWORD_HASH VARCHAR(255), "
                    + "ACCOUNT_STATUS VARCHAR(20), "
                    + "REGISTRATION_DATE DATE)");
            statement.execute("CREATE TABLE IF NOT EXISTS APP.ADMIN ("
                    + "ADMIN_ID INTEGER NOT NULL PRIMARY KEY, "
                    + "ADMIN_CODE VARCHAR(20), "
                    + "FULL_NAME VARCHAR(100), "
                    + "PHONE VARCHAR(20), "
                    + "EMAIL VARCHAR(254), "
                    + "PASSWORD_HASH VARCHAR(255), "
                    + "ACCOUNT_STATUS VARCHAR(20), "
                    + "REGISTRATION_DATE DATE)");
            statement.execute("CREATE TABLE IF NOT EXISTS APP.MARKETER ("
                    + "MARKETER_ID INTEGER NOT NULL PRIMARY KEY, "
                    + "FULL_NAME VARCHAR(100), "
                    + "PHONE VARCHAR(20), "
                    + "EMAIL VARCHAR(254), "
                    + "PASSWORD_HASH VARCHAR(255), "
                    + "ACCOUNT_STATUS VARCHAR(20), "
                    + "REGISTRATION_DATE DATE)");
            statement.execute("CREATE TABLE IF NOT EXISTS APP.PACKAGE ("
                    + "PACKAGE_ID INTEGER NOT NULL PRIMARY KEY, "
                    + "PACKAGE_NAME VARCHAR(255), "
                    + "PACKAGE_TYPE VARCHAR(100), "
                    + "TRIP_LOCATION VARCHAR(255), "
                    + "DESCRIPTION TEXT, "
                    + "AVAILABILITY_START DATE, "
                    + "AVAILABILITY_END DATE, "
                    + "DURATION_DAYS SMALLINT, "
                    + "DURATION_NIGHTS SMALLINT, "
                    + "PRICE_PER_PAX DECIMAL(10,2), "
                    + "CAPACITY INTEGER, "
                    + "MEAL_OPTION VARCHAR(255), "
                    + "IMAGE_URL TEXT, "
                    + "PACKAGE_STATUS VARCHAR(50), "
                    + "CREATED_BY_ADMIN_ID INTEGER, "
                    + "CREATED_BY_MARKETER_ID INTEGER, "
                    + "CREATED_AT TIMESTAMP, "
                    + "UPDATED_AT TIMESTAMP)");
        }
    }
}
