package smk.systems.svev.mqlib.common;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.sql.DataSource;
import org.postgresql.ds.PGSimpleDataSource;
import smk.systems.svev.mqlib.models.Status;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileSystemException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Timestamp;

@Getter
@Setter
@NoArgsConstructor
public class Database {
    private String uri;
    private DataSource dataSource;
    private java.sql.Connection connection;

    /**
     * Database connetion init
     * @param uri "jdbc:postgresql://localhost:5432/mqsqldb?user=mqsqluser&password=mqsqluserpassword"
     * @return
     */
    public Database(String uri) throws SQLException, IOException {
        this.dataSource = createDataSource(uri);
        this.connection = this.dataSource.getConnection();
    }

    public void createTable() throws IOException, SQLException, FileSystemException {
        ClassLoader classloader = Thread.currentThread().getContextClassLoader();
        InputStream inputStream = (InputStream) classloader.getResourceAsStream("database-ddl.sql");
        InputStreamReader streamReader = new InputStreamReader(inputStream, StandardCharsets.UTF_8);
        BufferedReader reader = new BufferedReader(streamReader);
        String ddl = "";
        for (String line; (line = reader.readLine()) != null;) {
            ddl = ddl + line + "\n";
        }
        PreparedStatement preparedStatementDDL = connection.prepareStatement(
                ddl
        );
        preparedStatementDDL.executeUpdate();
    }

    public void cleanTable() throws IOException, SQLException {
        PreparedStatement preparedStatementDDL = connection.prepareStatement(
                new String(Files.readAllBytes(Paths.get("database-clean.sql")))
        );
        preparedStatementDDL.executeUpdate();

        createTable();
    }

    /**
     * Datasource factory
     * @param uri "jdbc:postgresql://localhost:5432/mqsqldb?user=mqsqluser&password=mqsqluserpassword"
     * @return
     */
    private static DataSource createDataSource(String uri) {
        final String url = uri;
        final PGSimpleDataSource dataSource = new PGSimpleDataSource();
        dataSource.setUrl(url);
        return dataSource;
    }

    /**
     * Write status line to Database
     * @param status Status class object
     * @throws SQLException
     */
    public void pushLine(Status status) throws SQLException {
        PreparedStatement preparedStatementInsert = connection.prepareStatement(
                    "INSERT INTO mqlib.mqlib_status"
                        +"(\"messageId\",\"from\",\"route\",\"userId\",\"status\",\"statusMessage\",\"timestamp\")"
                        +" VALUES (?, ?, ?, ?, ?, ?, ?)"
        );
        preparedStatementInsert.setString(1, status.getMessageId());
        preparedStatementInsert.setString(2, status.getFrom());
        preparedStatementInsert.setString(3, status.getRoute());
        preparedStatementInsert.setString(4, status.getUserId());
        preparedStatementInsert.setString(5, status.getStatus());
        preparedStatementInsert.setString(6, status.getStatusMessage());
        preparedStatementInsert.setTimestamp(7, new Timestamp(status.getTimestamp() * 1000));
        preparedStatementInsert.executeUpdate();
    }
}
