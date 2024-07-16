package smk.systems.svev.mqlib.common;

import java.io.*;
import java.net.URI;
import java.net.URISyntaxException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.UUID;
import java.util.concurrent.TimeoutException;

import com.google.common.io.ByteSource;
import io.minio.*;
import io.minio.errors.*;
import lombok.Getter;
import smk.systems.svev.mqlib.utils.ColorDump;

@Getter
public class StorageConnection {
	final static private String bucket = "mqlib";
    private MinioClient client;
    private String endpoint;
	private UUID path;

	public StorageConnection(String url) throws IOException, TimeoutException, ServerException, InsufficientDataException, ErrorResponseException, NoSuchAlgorithmException, InvalidKeyException, InvalidResponseException, XmlParserException, InternalException {
		this.client = clientFactory(url);
		createBucket(bucket, false);
		this.path = UUID.randomUUID();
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
			}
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


	public void setPath(UUID path) throws ServerException, InsufficientDataException, ErrorResponseException, IOException, NoSuchAlgorithmException, InvalidKeyException, InvalidResponseException, XmlParserException, InternalException {
		this.path = path;
	}


	public void upload(File file) throws IOException, ServerException, InsufficientDataException, ErrorResponseException, NoSuchAlgorithmException, InvalidKeyException, InvalidResponseException, XmlParserException, InternalException {
		InputStream stream = new FileInputStream(file);
		upload(file.getName(), stream);
	}
	public void upload(String name, byte[] data) throws IOException, ServerException, InsufficientDataException, ErrorResponseException, NoSuchAlgorithmException, InvalidKeyException, InvalidResponseException, XmlParserException, InternalException {
		InputStream stream = ByteSource.wrap(data).openStream();
		upload(name, stream);
	}
	public void upload(String name, InputStream stream) throws IOException, ServerException, InsufficientDataException, ErrorResponseException, NoSuchAlgorithmException, InvalidKeyException, InvalidResponseException, XmlParserException, InternalException {
		client.removeObject(
				RemoveObjectArgs.builder()
						.bucket(bucket)
						.object(name)
						.build());
		client.putObject(
                PutObjectArgs.builder()
                        .bucket(bucket)
                        .object(path + "/" + name).stream(stream, stream.available(), -1)
                        .build());
	}

	public void cleanPath(){

	}
}
