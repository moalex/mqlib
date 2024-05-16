package smk.systems.svev.mqlib.config;

import com.rabbitmq.client.Channel;
import com.rabbitmq.client.ConnectionFactory;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.Properties;
import java.util.concurrent.TimeoutException;

import io.micrometer.common.util.StringUtils;
import org.checkerframework.checker.units.qual.C;

public class Connection {
	Properties env;
	/*public RabbitConnection(){
		env = System.getProperties();
	}*/
	protected Configuration configuration = null;
	protected com.rabbitmq.client.Connection connection = null;
	private ConnectionFactory factory = null;

	public Channel channel = null;

	void Connection(){
		this.configuration = new Configuration();
	}

	protected ConnectionFactory connectionFactory(String url_)
	{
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

		return connectionFactory;
	}

	public Channel connect(String url_) throws IOException, TimeoutException {
		this.factory = connectionFactory(url_);
		this.connection = factory.newConnection();
		this.channel = connection.createChannel();

		return this.channel;
	}
}
