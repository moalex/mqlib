package smk.systems.svev.mqlib.models;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class SmevRequest {
    private UUID clientSystemId;
    private List<SmevFile> files;

    private UUID clientId;

    private String replyToClientSystem;

    private String xml;

    private String messageType;

    private String originalClientId;

    private String routingInformation;


    private Boolean push;

    private OffsetDateTime eol;

    private boolean testMessage;


}
