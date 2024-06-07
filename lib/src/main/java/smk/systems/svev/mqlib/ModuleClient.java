package smk.systems.svev.mqlib;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collection;


import smk.systems.svev.mqlib.utils.ProjectPaths;
import smk.systems.svev.mqlib.utils.FilesUtil;
import smk.systems.svev.mqlib.utils.ZipUtil;

import java.util.concurrent.TimeoutException;

public class ModuleClient extends Client {

    public ModuleClient(String moduleName, String prefix, String url) throws IOException, TimeoutException {
        super(moduleName, prefix, url);
    }

    public static byte[] testBinaryData() throws IOException {
        Path templatesDir = ProjectPaths.getTmpDir().resolve("report-templates");
        Files.createDirectories( templatesDir );

        File tmpFile = new File( new File(templatesDir.toFile().getPath()) + "/tmp.xml" );
        PrintWriter out = new PrintWriter( tmpFile );
        String tmp = "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>" +
                "<data><\\data>";
        out.print(tmp);
        out.close();

        File tmpZip = new File(new File(templatesDir.toFile().getPath()) + "/zip.zip");

        Collection<File> filesToZip = new ArrayList<File>();
        filesToZip.add(tmpFile);

        ZipUtil.zipMultipleFiles(tmpZip, filesToZip, true );

        Path path = Paths.get(tmpZip.getAbsolutePath());
        byte[] byteArr = Files.readAllBytes(path);
        FilesUtil.deleteDirectoryWithFiles( templatesDir );

        return byteArr;
    }
}
