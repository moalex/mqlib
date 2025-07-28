package ru.smk_systems.svev.mqlib.common;

import java.io.*;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import org.apache.commons.io.IOUtils;
import com.google.common.base.Charsets;
import com.google.common.io.ByteSource;
import io.minio.*;
import io.minio.errors.*;
import io.minio.http.Method;
import io.minio.messages.Item;
import lombok.Getter;
import ru.smk_systems.svev.mqlib.models.Message;

/**
 * Storage operations
 * @code new StorageConnection(UUID.fromString("63ffd87a-daf0-4571-b288-403063e581b5");
 * @see ru.smk_systems.svev.mqlib.models.Message#setFiles(List)
 * @see ru.smk_systems.svev.mqlib.models.MessageFile
 */
@Getter
public class StorageConnection implements AutoCloseable {
	private String bucket;
    private MinioClient client;
    private String endpoint;
	private UUID path;

	/**
	 * Create new connection. Can be used in try-with-resources
	 * @param url minio connection url
	 * @code StorageConnection storage = new StorageConnection("http://minioadmin:minioadmin@hp-trofimov-ubuntu.smk-systems.ru:9000");
	 * 		 storage.setPath(message.getId);
	 * @see ru.smk_systems.svev.mqlib.models.Message#setFiles(List)
	 * @see ru.smk_systems.svev.mqlib.models.MessageFile
	 * @see #setPath(UUID)
	 * @throws IOException
	 * @throws TimeoutException
	 * @throws ServerException
	 * @throws InsufficientDataException
	 * @throws ErrorResponseException
	 * @throws NoSuchAlgorithmException
	 * @throws InvalidKeyException
	 * @throws InvalidResponseException
	 * @throws XmlParserException
	 * @throws InternalException
	 */
	public StorageConnection(String url) throws IOException, TimeoutException, ServerException, InsufficientDataException, ErrorResponseException, NoSuchAlgorithmException, InvalidKeyException, InvalidResponseException, XmlParserException, InternalException {
		this.client = clientFactory(url);
		this.bucket = "mqlib";
		createBucket(bucket, false);
		this.path = UUID.randomUUID();
	}

	/**
	 * Create new connection. Can be used in try-with-resources
	*/
	 public StorageConnection(String url, String bucket)  throws IOException, TimeoutException, ServerException, InsufficientDataException, ErrorResponseException, NoSuchAlgorithmException, InvalidKeyException, InvalidResponseException, XmlParserException, InternalException {
		this.client = clientFactory(url);
		this.bucket = bucket;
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


	/**
	 * Set current path
	 * @param path Message id or any UUID
	 * @code storage.setPath(message.getId);
	 * @code storage.setPath(UUID.fromString("63ffd87a-daf0-4571-b288-403063e581b5"));
	 * @see	Message#getId()
	 * @throws ServerException
	 * @throws InsufficientDataException
	 * @throws ErrorResponseException
	 * @throws IOException
	 * @throws NoSuchAlgorithmException
	 * @throws InvalidKeyException
	 * @throws InvalidResponseException
	 * @throws XmlParserException
	 * @throws InternalException
	 */
	public void setPath(UUID path) {
		this.path = path;
	}

	/**
	 * Save file to minio, filename in minio storage getting from original file name
	 * @param file content
	 */
	public void upload(File file) throws IOException, ServerException, InsufficientDataException, ErrorResponseException, NoSuchAlgorithmException, InvalidKeyException, InvalidResponseException, XmlParserException, InternalException {
		upload(file.getName(), file);
	}

	/**
	 * Save file to minio
	 * @param name Filename in mimio storage, with extension (txt - recommend for text/* files)
	 * @param file content
	 */
	public void upload(String name, File file) throws IOException, ServerException, InsufficientDataException, ErrorResponseException, NoSuchAlgorithmException, InvalidKeyException, InvalidResponseException, XmlParserException, InternalException {
		try (InputStream stream = new FileInputStream(file)) {
			upload(name, stream);
		}
	}


	/**
	 * Save string to minio
	 * @param name Filename in mimio storage, with extension (txt - recommend for text/* files)
	 * @param content String content in UTF-8
	 */
	public void upload(String name, String content){
		byte[] data = content.getBytes(StandardCharsets.UTF_8);
        try {
            upload(name, data);
        } catch (IOException | ServerException | InsufficientDataException | ErrorResponseException |
                 NoSuchAlgorithmException | InvalidKeyException | InvalidResponseException | XmlParserException |
                 InternalException e) {
            throw new RuntimeException(e);
        }
    }

	/**
	 * Save to minio
	 * @param name Filename in mimio storage, with extension (txt - recommend for text/* files)
	 * @param data content
	 */
	public void upload(String name, byte[] data) throws IOException, ServerException, InsufficientDataException, ErrorResponseException, NoSuchAlgorithmException, InvalidKeyException, InvalidResponseException, XmlParserException, InternalException {
		try (InputStream stream = ByteSource.wrap(data).openStream()) {
			upload(name, stream);
		}
	}

	/**
	 * Save to minio
	 * @param name Filename in mimio storage, with extension (txt - recommend for text/* files)
	 * @param stream content
	 */
	public void upload(String name, InputStream stream) throws IOException, ServerException, InsufficientDataException, ErrorResponseException, NoSuchAlgorithmException, InvalidKeyException, InvalidResponseException, XmlParserException, InternalException {
		delete(name);
		client.putObject(
                PutObjectArgs.builder()
                        .bucket(bucket)
                        .object(path + "/" + name).stream(stream, stream.available(), -1)
                        .build());
	}

	public void delete(String name) throws ServerException, InsufficientDataException, ErrorResponseException, IOException, NoSuchAlgorithmException, InvalidKeyException, InvalidResponseException, XmlParserException, InternalException {
		client.removeObject(
				RemoveObjectArgs.builder()
						.bucket(bucket)
						.object(path + "/" + name)
						.build());
	}

	/**
	 * Get list of filenames in current path
	 * @see #setPath(UUID)
	 * @return
	 * @throws ServerException
	 * @throws InsufficientDataException
	 * @throws ErrorResponseException
	 * @throws IOException
	 * @throws NoSuchAlgorithmException
	 * @throws InvalidKeyException
	 * @throws InvalidResponseException
	 * @throws XmlParserException
	 * @throws InternalException
	 */
	public List<String> list() throws ServerException, InsufficientDataException, ErrorResponseException, IOException, NoSuchAlgorithmException, InvalidKeyException, InvalidResponseException, XmlParserException, InternalException {
		return list(path);
	}

	protected List<String> list(UUID path_) throws ServerException, InsufficientDataException, ErrorResponseException, IOException, NoSuchAlgorithmException, InvalidKeyException, InvalidResponseException, XmlParserException, InternalException {


		List<String> fileList = new ArrayList<>();
		Integer pathLength = path_.toString().length() + 1;

		Iterable<Result<Item>> results =  client.listObjects(
                ListObjectsArgs.builder()
					.prefix(path_ + "/")
                    .bucket(bucket)
                    .build());
		for(Result<Item> r : results) {
			Item item = r.get();
			String fileName = item.objectName().substring(pathLength);
			fileList.add(fileName);
		}

		return fileList;
	}

	/**
	 * Delete all files in path
	 * @see #setPath(UUID)
	 * @throws ServerException
	 * @throws InsufficientDataException
	 * @throws ErrorResponseException
	 * @throws IOException
	 * @throws NoSuchAlgorithmException
	 * @throws InvalidKeyException
	 * @throws InvalidResponseException
	 * @throws XmlParserException
	 * @throws InternalException
	 */
	public void deletePath() throws ServerException, InsufficientDataException, ErrorResponseException, IOException, NoSuchAlgorithmException, InvalidKeyException, InvalidResponseException, XmlParserException, InternalException {
		deletePath(path);
	}

	protected void deletePath(UUID path_) throws ServerException, InsufficientDataException, ErrorResponseException, IOException, NoSuchAlgorithmException, InvalidKeyException, InvalidResponseException, XmlParserException, InternalException {
		List<String> files = list(path_);
		for(String entry : files){
			delete(entry);
		}
	}



	/**
	 * Get file as UTF-8 String, by filename in current path
	 * @param name name
	 * @return File text content in UTF-8
	 * @see #setPath(UUID)
	 * @see	Charsets#UTF_8#name()
	 * @throws ServerException
	 * @throws InsufficientDataException
	 * @throws ErrorResponseException
	 * @throws IOException
	 * @throws NoSuchAlgorithmException
	 * @throws InvalidKeyException
	 * @throws InvalidResponseException
	 * @throws XmlParserException
	 * @throws InternalException
	 */
	public String getAsText(String name) throws ServerException, InsufficientDataException, ErrorResponseException, IOException, NoSuchAlgorithmException, InvalidKeyException, InvalidResponseException, XmlParserException, InternalException {
		return getAsText(name, Charsets.UTF_8.name());
	}

	/**
	 * Get file as String, by filename in current path
	 * @param name name
	 * @param charset Charset encoding
	 * @return File text content
	 * @see #setPath(UUID)
	 * @throws ServerException
	 * @throws InsufficientDataException
	 * @throws ErrorResponseException
	 * @throws IOException
	 * @throws NoSuchAlgorithmException
	 * @throws InvalidKeyException
	 * @throws InvalidResponseException
	 * @throws XmlParserException
	 * @throws InternalException
	 */
	public String getAsText(String name, String charset) throws ServerException, InsufficientDataException, ErrorResponseException, IOException, NoSuchAlgorithmException, InvalidKeyException, InvalidResponseException, XmlParserException, InternalException {
		StringWriter writer = new StringWriter();
		IOUtils.copy(get(path, name), writer, charset);

		return writer.toString();
	}

	/**
	 * Get file as InputStream, by filename in current path
	 * @param name filename
	 * @return
	 * @see #setPath(UUID)
	 * @throws ServerException
	 * @throws InsufficientDataException
	 * @throws ErrorResponseException
	 * @throws IOException
	 * @throws NoSuchAlgorithmException
	 * @throws InvalidKeyException
	 * @throws InvalidResponseException
	 * @throws XmlParserException
	 * @throws InternalException
	 */
	public InputStream get(String name) throws ServerException, InsufficientDataException, ErrorResponseException, IOException, NoSuchAlgorithmException, InvalidKeyException, InvalidResponseException, XmlParserException, InternalException {
		return get(path, name);
	}
	protected InputStream get(UUID path_, String name) throws ServerException, InsufficientDataException, ErrorResponseException, IOException, NoSuchAlgorithmException, InvalidKeyException, InvalidResponseException, XmlParserException, InternalException {
		InputStream inputStream = client.getObject(
              GetObjectArgs.builder().bucket(bucket).object(path_ + "/" + name).build());

		return inputStream;
	}


	/**
	 * Get direct link to file, in current path (day expiry)
	 * @see #setPath(UUID)
	 * @see	#getLink(UUID, String, Integer)
	 * @param name filename
	 * @return Direct url
	 * @throws ServerException
	 * @throws InsufficientDataException
	 * @throws ErrorResponseException
	 * @throws IOException
	 * @throws NoSuchAlgorithmException
	 * @throws InvalidKeyException
	 * @throws InvalidResponseException
	 * @throws XmlParserException
	 * @throws InternalException
	 */
	public URL getLink(String name) throws ServerException, InsufficientDataException, ErrorResponseException, IOException, NoSuchAlgorithmException, InvalidKeyException, InvalidResponseException, XmlParserException, InternalException {
		return getLink(path, name, 24);
	}

	/**
	 * Get direct link to file
	 * @param path_  Message id or any UUID
	 * @see Message#getId()
	 * @param name filename
	 * @param expire lifetime in hours
	 * @return Direct url
	 * @throws ServerException
	 * @throws InsufficientDataException
	 * @throws ErrorResponseException
	 * @throws IOException
	 * @throws NoSuchAlgorithmException
	 * @throws InvalidKeyException
	 * @throws InvalidResponseException
	 * @throws XmlParserException
	 * @throws InternalException
	 */
	public URL getLink(UUID path_, String name, Integer expire) throws ServerException, InsufficientDataException, ErrorResponseException, IOException, NoSuchAlgorithmException, InvalidKeyException, InvalidResponseException, XmlParserException, InternalException {
		Map<String, String> reqParams = new HashMap<>();
//		reqParams.put("response-content-type", "application/json");

		String response = client.getPresignedObjectUrl(
			   GetPresignedObjectUrlArgs.builder()
				   .method(Method.GET)
				   .bucket(bucket)
				   .object(path_ + "/" + name)
				   .expiry(expire, TimeUnit.HOURS)
				   .extraQueryParams(reqParams)
				   .build());

		return new URL(response);
	}

	public MinioClient getClient(){
		return this.client;
	}

	@Override
	public void close() throws Exception {
		this.client.close();
	}
}
