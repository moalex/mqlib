package smk.systems.svev.mqlib.common;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeoutException;
import io.micrometer.common.util.StringUtils;
import io.minio.*;
import io.minio.errors.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import smk.systems.svev.mqlib.utils.ColorDump;

@Getter
public class StorageConnection {
	final static private String bucket = "mqlib";
    private MinioClient client;
    private String endpoint;
	private UUID dir;

	public StorageConnection(String url) throws IOException, TimeoutException, ServerException, InsufficientDataException, ErrorResponseException, NoSuchAlgorithmException, InvalidKeyException, InvalidResponseException, XmlParserException, InternalException {
		this.client = clientFactory(url);
		createBucket(bucket, false);
		this.dir = UUID.randomUUID();
	}

    private MinioClient clientFactory(String url_) throws IOException, TimeoutException {
		URI url = null;
		try {
			url = new URI(url_);
		} catch (URISyntaxException e) {
			e.printStackTrace();
		}

        this.endpoint = url.getScheme() + "://" + url.getHost();

        if (url.getPort() > 0)
            this.endpoint += ":" + url.getPort();

        MinioClient newClient  = MinioClient.builder()
            .endpoint(this.endpoint)
            .credentials(url.getUserInfo().split(":")[0], url.getUserInfo().split(":")[1])
			 .region("minioadmin")
            .build();

		return newClient;
	}


	private void createBucket(String bucket_, Boolean force) throws ServerException, InsufficientDataException, ErrorResponseException, IOException, NoSuchAlgorithmException, InvalidKeyException, InvalidResponseException, XmlParserException, InternalException {
		Boolean exist = client.bucketExists(BucketExistsArgs.builder().bucket(bucket_).build());

		if (!force) {
			if (!exist) {
				client.makeBucket(
						MakeBucketArgs
								.builder()
								.region("minioadmin")
								.bucket(bucket_)
								.build());
			} else ColorDump.println(", already existed ", ColorDump.ANSI_RED);
		} else {
			if (exist) dropBucket(bucket_);
			client.makeBucket(
					MakeBucketArgs
							.builder()
							.region("minioadmin")
							.bucket(bucket_)
							.build());
		}
	}

	private void dropBucket(String bucket_) throws ServerException, InsufficientDataException, ErrorResponseException, IOException, NoSuchAlgorithmException, InvalidKeyException, InvalidResponseException, XmlParserException, InternalException {
		client.removeBucket(RemoveBucketArgs.builder().region("minioadmin").bucket(bucket_).build());
	}


	public void setDir(UUID dir) throws ServerException, InsufficientDataException, ErrorResponseException, IOException, NoSuchAlgorithmException, InvalidKeyException, InvalidResponseException, XmlParserException, InternalException {
		this.dir = dir;
	}
}
