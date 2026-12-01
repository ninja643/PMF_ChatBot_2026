package ni.ac.rs.pmf.oop2.chatbot.core.config;

import lombok.Getter;
import lombok.Setter;
import ni.ac.rs.pmf.oop2.chatbot.core.client.ClientType;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties("chatbot")
public class ChatbotProperties
{
	private ClientType clientType = ClientType.GEMINI;
	private String clientApiKey;
	private String model;
	private Gemini gemini = new Gemini();

	@Getter
	@Setter
	public static class Gemini
	{
		private String fileSearchStoreId;
	}
}
