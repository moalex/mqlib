package ru.smk_systems.svev.mqlib.models;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;
import java.util.UUID;

/**
 * File business data
 * @code new MessageFile();
 * @see ru.smk_systems.svev.mqlib.models.Message#setFiles(List)
 * @see ru.smk_systems.svev.mqlib.common.StorageConnection
 */
@Getter
@Setter
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class MessageFile {
    String id;
    String name;
    String mimeType;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    String storageType;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    String storageUrl;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    String storagePath;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    String storageFilename;

    /**
     * File business data
     * @param id id файла (связка с файлом в бизнес-данных сообщения)
     * @param name Имя файла (связка с файлом в бизнес-данных сообщения)
     * @param mimeType Тип файла
     * @code    new MessageFile("fileid1", "filename1.txt", "text/plain");
     * @see ru.smk_systems.svev.mqlib.models.Message#setFiles(List)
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
     * @param storageType Тип хранилища S3, FTP, NFS,...
     * @param storageUrl Строка соединения с ФХ
     *                   Пример: "http://localhost:9000" "ftp://user:password@localhost"
     * @param storagePath Имя bucket в S3 ФХ, либо путь к папке хранения файла
     * @param storageFilename Имя файла в S3 - путь с именем файла от бакета)
     * @code    new MessageFile("fileid1", "filename1.txt", "text/plain",
                                "ftp", "ftp://user:password@localhost",
                                "/upload",
                                "filename2.txt")
     * @see ru.smk_systems.svev.mqlib.models.Message#setFiles(List)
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
