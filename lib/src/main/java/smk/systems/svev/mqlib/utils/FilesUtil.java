package smk.systems.svev.mqlib.utils;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.utils.FileNameUtils;
import org.apache.tika.config.TikaConfig;
import org.apache.tika.mime.MimeType;
import org.apache.tika.mime.MimeTypeException;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.RandomAccessFile;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;

@Slf4j
public class FilesUtil {

    private FilesUtil() {

    }

    public static String md5Hex( File file ) throws IOException {
        try (InputStream is = Files.newInputStream( file.toPath() )) {
            return md5Hex(is);
        }
    }

    public static String md5Hex( InputStream is ) throws IOException {
        return org.apache.commons.codec.digest.DigestUtils.md5Hex(is);
    }

    public static String md5Hex( String content ) {
        return org.apache.commons.codec.digest.DigestUtils.md5Hex( content );
    }


    public static String getExtension( String filename, String contentType ) {
        String extension = null;
        if ( filename != null ) {
            extension = FileNameUtils.getExtension( filename );
        }
        else if ( contentType != null ) {
            try {
                TikaConfig config = TikaConfig.getDefaultConfig();
                MimeType mimeType = config.getMimeRepository().forName( contentType );
                extension = mimeType.getExtension();
            } catch (MimeTypeException e) {
                log.warn( e.getMessage() );
            }
        }
        return extension != null ? extension : "unknown";
    }

    public static boolean isArchive(File f) {
        if ( f == null || ! f.exists()) return false;
        int fileSignature = 0;
        try (RandomAccessFile raf = new RandomAccessFile(f, "r")) {
            fileSignature = raf.readInt();
        } catch (IOException e) {
            log.error( e.getMessage(), e );
        }
        return fileSignature == 0x504B0304 || fileSignature == 0x504B0506 || fileSignature == 0x504B0708;
    }

    public static void deleteAll(File... files) throws IOException {
        deleteAll(Arrays.asList( files ));
    }

    public static void deleteAll(List<File> files) throws IOException {
        for ( File f : files ) {
            deleteDirectoryWithFiles( f );
        }
    }

    public static void deleteDirectoryWithFiles(Path toBeDeleted) throws IOException {
        deleteDirectoryWithFiles( toBeDeleted.toFile() );
    }

    public static void deleteDirectoryWithFiles(File toBeDeleted) throws IOException {
        if ( toBeDeleted.isDirectory() ) {
            File[] allContents = toBeDeleted.listFiles();
            if (allContents != null) {
                for (File file : allContents) {
                    deleteDirectoryWithFiles(file);
                }
            }
        }
        if ( !Files.deleteIfExists( toBeDeleted.toPath() ))
            log.warn( "Can't delete file or directory: {}", toBeDeleted );
        else
            log.trace( "Deleted file or directory: {}", toBeDeleted );
    }
}
