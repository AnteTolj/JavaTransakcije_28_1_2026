import com.microsoft.sqlserver.jdbc.SQLServerDataSource;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class Main {

    private static DataSource createDataSource() {
        SQLServerDataSource ds = new SQLServerDataSource();
        ds.setServerName("localhost");
        ds.setDatabaseName("AdventureWorksOBP");
        ds.setUser("sa");
        ds.setPassword("SQL");
        ds.setEncrypt(false);
        return ds;
    }

    public static void main(String[] args) {
        DataSource dataSource = createDataSource();
        try (Connection connection = dataSource.getConnection()) {
            connection.setAutoCommit(false);
            
            double currentPrice8 = getCurrentPrice(connection, 8);
            double currentPrice9 = getCurrentPrice(connection, 9);

            System.out.println("Trenutna cijena stavke 8: " + currentPrice8);
            System.out.println("Trenutna cijena stavke 9: " + currentPrice9);

            String increasePriceQuery = "UPDATE Stavka SET CijenaPoKomadu = CijenaPoKomadu + 10 WHERE IDStavka = ?"; // Ažurirano
            String decreasePriceQuery = "UPDATE Stavka SET CijenaPoKomadu = CijenaPoKomadu - 10 WHERE IDStavka = ?"; // Ažurirano

            try (PreparedStatement increaseStmt = connection.prepareStatement(increasePriceQuery);
                 PreparedStatement decreaseStmt = connection.prepareStatement(decreasePriceQuery)) {

                increaseStmt.setInt(1, 8);
                increaseStmt.executeUpdate();

                decreaseStmt.setInt(1, 9);
                decreaseStmt.executeUpdate();

                connection.commit();
                System.out.println("Cijene su uspješno ažurirane.");

                currentPrice8 += 10;
                currentPrice9 -= 10;
                System.out.println("Nova cijena stavke 8: " + currentPrice8);
                System.out.println("Nova cijena stavke 9: " + currentPrice9);
            } catch (SQLException e) {
                connection.rollback();
                System.out.println("Došlo je do greške, transakcija je poništena: " + e.getMessage());
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private static double getCurrentPrice(Connection connection, int id) throws SQLException {
        String selectQuery = "SELECT CijenaPoKomadu FROM Stavka WHERE IDStavka = ?";
        try (PreparedStatement stmt = connection.prepareStatement(selectQuery)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getDouble("CijenaPoKomadu");
            } else {
                throw new SQLException("Stavka s ID-om " + id + " ne postoji.");
            }
        }
    }
}
