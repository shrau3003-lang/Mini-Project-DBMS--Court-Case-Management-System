package main.util;

import java.sql.SQLException;

/**
 * Converts raw MySQL/JDBC errors into messages a normal user can understand.
 * The password is never part of any message.
 */
public class DbErrorHelper {

    public static String explain(SQLException e) {
        String friendly;
        switch (e.getErrorCode()) {
            case 1062:
                friendly = "Duplicate value. A record with the same ID or the same "
                         + "contact number already exists.";
                break;
            case 1451:
                friendly = "This record cannot be deleted or changed because other "
                         + "records still depend on it (foreign key constraint).";
                break;
            case 1452:
                friendly = "The referenced record does not exist. Please choose an "
                         + "existing Court / Judge / Case / Client / Lawyer.";
                break;
            case 3819:
                friendly = "A CHECK constraint failed. The value entered is not "
                         + "allowed (for example an invalid status).";
                break;
            case 1048:
                friendly = "A required field was left empty.";
                break;
            case 1406:
                friendly = "A value is too long for its column.";
                break;
            case 1264:
            case 1366:
                friendly = "A number or value is not valid for its column.";
                break;
            case 1045:
                friendly = "Access denied. Check the MySQL username and password "
                         + "in DBConnection.java.";
                break;
            case 1049:
                friendly = "The database was not found. Check the database name "
                         + "in DBConnection.java.";
                break;
            case 1146:
                friendly = "A table was not found in the database.";
                break;
            case 1054:
                friendly = "A column name used in a query does not exist.";
                break;
            case 1644:
                friendly = "The database rejected this action (raised by a trigger).";
                break;
            default:
                String state = e.getSQLState();
                if (state != null && state.startsWith("08")) {
                    friendly = "Cannot connect to MySQL. Make sure the MySQL server "
                             + "is running and the host/port are correct.";
                } else {
                    friendly = "A database error occurred.";
                }
        }
        return friendly + "\n\nDetails from MySQL:\n" + e.getMessage();
    }
}
