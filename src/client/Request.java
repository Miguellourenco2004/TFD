package client;

import java.io.Serializable;

public class Request implements Serializable {

	public enum RequestType {
		Get,
		Put,
	}

	public final RequestType type;
	public final String payload;

	private Request(RequestType type, String payload) {
		this.type = type;
		this.payload = payload;
	}

	public static Request get() {
		return new Request(RequestType.Get, null);
	}

	public static Request put(String amount) {
		return new Request(RequestType.Put, amount);
	}
}
