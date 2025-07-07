package ru.smk_systems.svev.mqlib.common;

import com.rabbitmq.client.Channel;
import com.rabbitmq.client.ConnectionFactory;
import com.rabbitmq.client.Connection;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.security.KeyManagementException;
import java.security.NoSuchAlgorithmException;
import java.util.concurrent.TimeoutException;
import io.micrometer.common.util.StringUtils;

public class RabbitConnection {
	private Connection connection = null;
	private ConnectionFactory factory = null;

	private Channel channel = null;

	private Connection connectionFactory(String url_, Boolean automaticRecoveryEnabled, Integer maxInboundMessageBodySize) throws IOException, TimeoutException {
		URI url = null;
		try {
			url = new URI(url_);
		} catch (URISyntaxException e) {
			e.printStackTrace();
		}

		ConnectionFactory connectionFactory = new ConnectionFactory();
        try {
            connectionFactory.setUri(url_);
        } catch (URISyntaxException | NoSuchAlgorithmException | KeyManagementException e) {
            throw new RuntimeException(e);
        }
		connectionFactory.setAutomaticRecoveryEnabled(automaticRecoveryEnabled);
		connectionFactory.setConnectionTimeout(3000);
//		connectionFactory.setRequestedHeartBeat(30);
		if (maxInboundMessageBodySize != null) {
			connectionFactory.setMaxInboundMessageBodySize(maxInboundMessageBodySize);
		}
		this.factory = connectionFactory;
		return factory.newConnection();
	}


	public Channel connectChannel(String url_, Boolean automaticRecoveryEnabled, Integer maxInboundMessageBodySize) throws IOException, TimeoutException {
		if (this.connection == null)
			this.connection = connectionFactory(url_, automaticRecoveryEnabled, maxInboundMessageBodySize);

		this.channel = connection.createChannel();

		return this.channel;
	}

	public Connection getConnection() {
		return this.connection;
	}


	public Channel getChannel(){
		return this.channel;
	}
}
