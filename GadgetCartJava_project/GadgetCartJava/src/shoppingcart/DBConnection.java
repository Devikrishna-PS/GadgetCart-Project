package shoppingcart;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import javax.swing.JOptionPane;

/**
 * Single point of contact with the SQLite database.
 * The database file "gadgetcart.db" is created automatically (in the project's
 * working directory) the first time the app runs, using sql/schema.sql.
 * You can open the same gadgetcart.db file in DB Browser for SQLite to inspect
 * or edit the data directly.
 */
public class DBConnection {

    // gadgetcart.db will be created next to where the program is run from
    // (in NetBeans that is the project's root folder).
    private static final String URL = "jdbc:sqlite:gadgetcart.db";

    private static Connection connection;

    public static Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                Class.forName("org.sqlite.JDBC");
                connection = DriverManager.getConnection(URL);
                try (Statement st = connection.createStatement()) {
                    st.execute("PRAGMA foreign_keys = ON");
                }
            }
        } catch (ClassNotFoundException e) {
            JOptionPane.showMessageDialog(null,
                    "SQLite JDBC driver not found.\n"
                  + "Download sqlite-jdbc-x.x.x.jar and add it to\n"
                  + "Project Properties -> Libraries in NetBeans.",
                    "Driver Missing", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null,
                    "Could not connect to database:\n" + e.getMessage(),
                    "Connection Error", JOptionPane.ERROR_MESSAGE);
        }
        return connection;
    }
}
