package smk.systems.svev.mqlib.models;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class MessageFile {
    private String id;

    private String fileName;

    private String mimeType;

    private byte [] file;
}
