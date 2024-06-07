package smk.systems.svev.mqlib.utils;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;

import java.io.*;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.function.BiConsumer;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

@Slf4j
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class ZipUtil {

    private static final int BUFFER_SIZE = 2 * 2048;

    public static void zipMultipleFiles(File targetZipFile, File ... filesToZip) throws IOException {
        zipMultipleFiles(targetZipFile, Arrays.asList( filesToZip ), false);
    }

    public static void zipMultipleFiles(String path, Collection<File> filesToZip, boolean moveToArchive) throws IOException {
        zipMultipleFiles( Path.of( path ), filesToZip, moveToArchive );
    }

    public static void zipMultipleFiles(File targetZipFile, Collection<File> filesToZip, boolean moveToArchive) throws IOException {
        zipMultipleFiles( targetZipFile.toPath(), filesToZip, moveToArchive );
    }

    public static File zipMultipleFiles(Path path, Collection<File> filesToZip, boolean moveToArchive) throws IOException
    {
        File targetZipFile = path.toFile();
        try(FileOutputStream fos = new FileOutputStream(targetZipFile.getAbsolutePath()) ) {
            try(ZipOutputStream zip = new ZipOutputStream(fos, StandardCharsets.UTF_8)) {
                for (File fileToZip : filesToZip) {
                    try (FileInputStream fis = new FileInputStream(fileToZip)) {
                        ZipEntry zipEntry = new ZipEntry(fileToZip.getName());
                        zip.putNextEntry(zipEntry);

                        byte[] bytes = new byte[BUFFER_SIZE];
                        int length;
                        while ((length = fis.read(bytes)) >= 0) {
                            zip.write(bytes, 0, length);
                        }
                    }
                }
            }
        }

        if (moveToArchive) {
            for ( File f : filesToZip ) {
                if( !Files.deleteIfExists(f.toPath())) {
                    log.warn("Can't delete file: {}", f);
                    f.deleteOnExit();
                }
            }
        }
        return targetZipFile;
    }

    public static List<File> unzip(File fileZip, Path outDir) throws IOException {
        // Это корявая попытка угадать перебором кодировку внутри архива,
        // к сожалению информации, о том в какой кодировке сохранены файлы
        // внутри архива нигде нет и, кажется, не может быть ...
        for ( String csn : new String[] { "UTF-8", "Windows-1251", "CP866" }) {
            try {
                return unzip( fileZip, outDir, csn );
            } catch ( Exception e ) {
                log.error( "Can't extract archive {} to {} in charset {}", fileZip, outDir, csn );
            }
        }
        return Collections.emptyList();
    }

    public static List<File> unzip(File fileZip, Path outDir, String csn) throws IOException {
        List<File> files = new ArrayList<>();

        Charset cs = Charset.forName( csn );
        byte[] buffer = new byte[BUFFER_SIZE];
        try ( FileInputStream fis = new FileInputStream( fileZip );
              BufferedInputStream bis = new BufferedInputStream(fis);
              ZipInputStream stream = new ZipInputStream(bis, cs)) {

            ZipEntry zipEntry;
            while ((zipEntry = stream.getNextEntry()) != null) {
                File newFile = newFile(outDir, zipEntry );
                files.add(newFile);
                if (zipEntry.isDirectory()) {
                    if (!newFile.isDirectory() && !newFile.mkdirs()) {
                        throw new IOException("Failed to create directory " + newFile);
                    }
                } else {
                    // fix for Windows-created archives
                    File parent = newFile.getParentFile();
                    if (!parent.isDirectory() && !parent.mkdirs()) {
                        throw new IOException("Failed to create directory " + parent);
                    }

                    // write file content
                    try (FileOutputStream fos = new FileOutputStream(newFile);
                         BufferedOutputStream bos = new BufferedOutputStream(fos, buffer.length))
                    {
                        int len;
                        while ((len = stream.read(buffer)) > 0) {
                            bos.write(buffer, 0, len);
                        }
                    }
                }
            }
        }
        return files;
    }

    public static void extractSingleFileOrThrow(byte[] bytes, String fileName, OutputStream out, @NonNull Runnable runnable) {
        try( ByteArrayInputStream inputStream = new ByteArrayInputStream(bytes)) {
            readZipInputStream(
                    inputStream,
                    (entry, outputStream) -> {
                        log.debug( "fileName: {} ", fileName );
                        log.debug( "entryName: {} ", entry.getName() );
                        if ( fileName.equalsIgnoreCase( entry.getName()) ) {
                            try {
                                if ( outputStream.size() > 0 )
                                    outputStream.writeTo(out);
                                else {
                                    log.warn( "The {} file is empty.", fileName );
                                    runnable.run();
                                }
                            } catch (IOException e) {
                                log.error( e.getMessage(), e );
                                runnable.run();
                            }
                        }
                    });
        } catch ( IOException | IllegalArgumentException e ) {
            log.error( e.getMessage(), e );
            runnable.run();
        }
    }

    public static void extractSingleFile(byte[] bytes, String fileName, OutputStream out) {
        extractSingleFileOrThrow( bytes, fileName, out, () -> { /* empty */ });
    }

    public static File newFile(Path destinationDir, ZipEntry zipEntry) throws IOException {
        return newFile( destinationDir, zipEntry.getName());
    }

    public static File newFile(Path destinationDir, String zipEntry) throws IOException {
        File destFile = destinationDir.resolve(zipEntry).toFile();

        String destDirPath = destinationDir.toFile().getCanonicalPath();
        String destFilePath = destFile.getCanonicalPath();

        if (!destFilePath.startsWith(destDirPath + File.separator)) {
            throw new IOException("Entry is outside of the target dir: " + zipEntry);
        }

        return destFile;
    }


    public static void readZipInputStream(
            InputStream inputStream, BiConsumer<ZipEntry, ByteArrayOutputStream> consumerFunction ) throws IOException {
        readZipInputStream( inputStream, consumerFunction, false );
    }

    public static void readZipInputStream(
            InputStream inputStream, BiConsumer<ZipEntry, ByteArrayOutputStream> consumerFunction, boolean recursive) throws IOException {

        try (ZipInputStream zipInput = new ZipInputStream(inputStream, Charset.forName( "Windows-1251" ))) {
            ZipEntry entry;
            while ((entry = zipInput.getNextEntry()) != null) {
                ByteArrayOutputStream outStream = new ByteArrayOutputStream();
                byte[] buffer = new byte[BUFFER_SIZE];
                int length;
                while ((length = zipInput.read(buffer)) > 0 ) {
                    outStream.write(buffer, 0, length);
                }

                if ( recursive && entry.getName().endsWith(".zip")) {
                    // need to go deeper...
                    ByteArrayInputStream inStream = new ByteArrayInputStream(outStream.toByteArray());
                    readZipInputStream(inStream, consumerFunction, recursive);
                } else {
                    // do something...
                    consumerFunction.accept(entry, outStream);
                }
            }
        }
    }
}

