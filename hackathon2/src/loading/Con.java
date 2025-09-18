package loading;

import java.sql.*;

public class Con implements AutoCloseable {
    public Connection connection;
    public Statement statement;

    public Con() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            connection = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/vehicle?useSSL=false&serverTimezone=UTC",
                    "root",
                    "root"
            );
            statement = connection.createStatement();
        } catch (Exception e) {
            connection = null;
            statement = null;
            e.printStackTrace();
        }
    }

    public boolean isConnected() {
        return connection != null;
    }

    @Override
    public void close() throws SQLException {
        if (statement != null) {
            try { statement.close(); } catch (SQLException ignored) { }
        }
        if (connection != null) {
            try { connection.close(); } catch (SQLException ignored) { }
        }
    }
}
