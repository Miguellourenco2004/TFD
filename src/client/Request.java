package client;

import java.io.Serializable;
import java.util.Optional;

public class Request implements Serializable {
	public enum RequestType {
		Get,
		Put,
	}

	public final RequestType type;
	public final Optional<String> payload;

	private Request(RequestType type, Optional<String> payload) {
		this.type = type;
		this.payload = payload;
	}

	public static Request get() {
		return new Request(RequestType.Get, Optional.empty());
	}

	public static Request put(String ammount) {
		return new Request(RequestType.Put, Optional.of(ammount));
	}
}
