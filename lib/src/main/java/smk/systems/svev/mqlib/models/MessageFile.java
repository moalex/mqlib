package smk.systems.svev.mqlib.models;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
public class MessageFile {
    // id файла (связка с файлом в бизнес-данных сообщения)
    String id;
    // Имя файла (связка с файлом в бизнес-данных сообщения)
    String name;
    // Тип файла
    String mimeType;
    // Тип хранилища   S3, FTP, NFS,...
    String storageType;
    // Строка соединения с ФХ  Пример: "http://localhost:9000" "ftp://localhost:user:pwd"
    String storageUrl;
    // Имя bucket в S3 ФХ, либо путь к папке хранения файла
    String storagePath;
    // Имя файла (для S3 - путь с именем файла от бакета)
    String storageFilename;


    /**
     * File business data
     * @param id id файла (связка с файлом в бизнес-данных сообщения)
     * @param name Имя файла (связка с файлом в бизнес-данных сообщения)
     * @param mimeType Тип файла
     */
    public MessageFile(String id, String name, String mimeType) {
        this.id = id;
        this.name = name;
        this.mimeType = mimeType;
    }

    /**
     * File business data and remote storage data;
     * @param id id файла (связка с файлом в бизнес-данных сообщения)
     * @param name Имя файла (связка с файлом в бизнес-данных сообщения)
     * @param mimeType Тип файла
     * @param storageType Тип хранилища   S3, FTP, NFS,...
     * @param storageUrl Строка соединения с ФХ
     *                   Пример: "http://localhost:9000" "ftp://user:password@localhost"
     * @param storagePath Имя bucket в S3 ФХ, либо путь к папке хранения файла
     * @param storageFilename Имя файла в S3 - путь с именем файла от бакета)
     */
    public MessageFile(String id, String name, String mimeType, String storageType, String storageUrl, String storagePath, String storageFilename) {
        this.id = id;
        this.name = name;
        this.mimeType = mimeType;
        this.storageType = storageType;
        this.storageUrl = storageUrl;
        this.storagePath = storagePath;
        this.storageFilename = storageFilename;
    }
}
