package ru.smk_systems.svev.mqlib.common;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.sql.DataSource;
import org.postgresql.ds.PGSimpleDataSource;
import ru.smk_systems.svev.mqlib.models.Status;
import ru.smk_systems.svev.mqlib.utils.ColorDump;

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
    public Database(String uri) {
        this.dataSource = createDataSource(uri);
        try {
            this.connection = this.dataSource.getConnection();
        } catch (SQLException e) {
            ColorDump.println("SQLException: SQLState(" + e.getSQLState() + ") by Database() "+ e.getMessage(), ColorDump.ANSI_YELLOW);
//            throw new RuntimeException(e);
        }
    }

    private static DataSource createDataSource(String uri) {
        final String url = uri;
        final PGSimpleDataSource dataSource = new PGSimpleDataSource();
        dataSource.setUrl(url);
        return dataSource;
    }


    public void createTable() throws IOException  {
        ClassLoader classloader = Thread.currentThread().getContextClassLoader();
        InputStream inputStream = (InputStream) classloader.getResourceAsStream("database-ddl.sql");
        InputStreamReader streamReader = new InputStreamReader(inputStream, StandardCharsets.UTF_8);
        BufferedReader reader = new BufferedReader(streamReader);
        String ddl = "";
        for (String line; (line = reader.readLine()) != null;) {
            ddl = ddl + line + "\n";
        }
        try {
            PreparedStatement preparedStatementDDL = connection.prepareStatement(ddl);
            preparedStatementDDL.executeUpdate();
        } catch (SQLException e) {
            ColorDump.println("SQLException: SQLState(" + e.getSQLState() + ") by createTable() "+ e.getMessage(), ColorDump.ANSI_YELLOW);
//            throw new RuntimeException(e);
        }
    }

    public void cleanTable() throws IOException {
        try {
            PreparedStatement preparedStatementDDL = connection.prepareStatement(
                    new String(Files.readAllBytes(Paths.get("database-clean.sql")))
            );
            preparedStatementDDL.executeUpdate();
            createTable();
        } catch (SQLException e) {
                ColorDump.println("SQLException: SQLState(" + e.getSQLState() + ") by cleanTable() "+ e.getMessage(), ColorDump.ANSI_YELLOW);
                // throw new RuntimeException(e);
        }
    }

}
