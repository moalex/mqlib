package smk.systems.svev.mqlib.common;

import com.rabbitmq.client.Channel;
import com.rabbitmq.client.ConnectionFactory;
import com.rabbitmq.client.Connection;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.concurrent.TimeoutException;
import io.micrometer.common.util.StringUtils;

public class RabbitConnection {
	private Connection connection = null;
	private ConnectionFactory factory = null;

	private Channel channel = null;

	private Connection connectionFactory(String url_) throws IOException, TimeoutException {
		URI url = null;
		try {
			url = new URI(url_);
		} catch (URISyntaxException e) {
			e.printStackTrace();
		}

		ConnectionFactory connectionFactory = new ConnectionFactory();
		connectionFactory.setHost(url.getHost());
		connectionFactory.setUsername(url.getUserInfo().split(":")[0]);
		connectionFactory.setPassword(url.getUserInfo().split(":")[1]);
		if (StringUtils.isNotBlank(url.getPath()))
			connectionFactory.setVirtualHost(url.getPath().replace("/", ""));
		connectionFactory.setConnectionTimeout(3000);
//		connectionFactory.setRequestedHeartBeat(30);
		if (url.getPort() > 0)
			connectionFactory.setPort(url.getPort());

		this.factory = connectionFactory;
		return factory.newConnection();
	}

	public Channel connectChannel(String url_) throws IOException, TimeoutException {
		if (this.connection == null)
			this.connection = connectionFactory(url_);

		this.channel = connection.createChannel();

		return this.channel;
	}

	protected Connection getConnection() {
		return this.connection;
	}

	protected Channel getChannel(){
		return this.channel;
	}
}
