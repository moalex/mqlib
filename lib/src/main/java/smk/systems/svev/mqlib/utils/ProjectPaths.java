package smk.systems.svev.mqlib.utils;

import java.io.File;
import java.nio.file.Path;
import java.time.LocalDate;

public class ProjectPaths {

    private ProjectPaths() {}

    public static final String TMP_DIR = System.getProperty("java.io.tmpdir") + File.separator + "sro-temporary" ;
    public static final String FILE_STORE_DIR = "local-storage";

//    URL dbFile = ServiceSQL.class.getResource("status.mv.db");

    public static Path getTmpDir() {
        return Path.of( TMP_DIR );
    }

    public static Path getLocalFileStorageDir() {
        return Path.of( "", FILE_STORE_DIR );
    }

    public static Path resolve(Path root, LocalDate date, String ... others) {
        String d = DateTimeUtil.format( DateTimeUtil.DATE_PATTERN_FOR_PATH, date );
        Path path = root.resolve( d );
        for (String o : others)
            path = path.resolve(o);
        return path;
    }
}
