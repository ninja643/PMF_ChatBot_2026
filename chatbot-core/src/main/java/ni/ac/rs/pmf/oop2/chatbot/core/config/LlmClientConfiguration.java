package ni.ac.rs.pmf.oop2.chatbot.core.config;

import com.google.genai.Client;
import ni.ac.rs.pmf.oop2.chatbot.core.application.ChatService;
import ni.ac.rs.pmf.oop2.chatbot.core.client.ClientType;
import ni.ac.rs.pmf.oop2.chatbot.core.client.LlmClient;
import ni.ac.rs.pmf.oop2.chatbot.core.client.gemini.GeminiClient;
import org.springframework.ai.google.genai.GoogleGenAiChatModel;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(ChatbotProperties.class)
public class LlmClientConfiguration
{
	@Bean
	LlmClient llmClient(
			final ChatbotProperties properties,
			final ObjectProvider<GoogleGenAiChatModel> chatModel,
			final ObjectProvider<Client> genAiClient
	) throws IOException
	{
		if (properties.getClientType() != ClientType.GEMINI)
		{
			throw new IllegalStateException("Unsupported chatbot.client-type: " + properties.getClientType());
		}
		requireText("chatbot.client-api-key", properties.getClientApiKey());
		requireText("chatbot.model", properties.getModel());
		final String store = properties.getGemini().getFileSearchStoreId();
		if (StringUtils.hasText(store) && !store.strip().matches("fileSearchStores/[^/\\s]+"))
		{
			throw new IllegalStateException(
					"chatbot.gemini.file-search-store-id must have the form fileSearchStores/<id>.");
		}
		return new GeminiClient(
				chatModel.getObject(),
				genAiClient.getObject(),
				properties.getModel().strip(),
				StringUtils.hasText(store) ? store.strip() : "",
				readPrompt("general-answer"),
				readPrompt("document-answer")
		);
	}

	@Bean
	ChatService chatService(final LlmClient client)
	{
		return new ChatService(client);
	}

	private void requireText(final String property, final String value)
	{
		if (!StringUtils.hasText(value))
		{
			throw new IllegalStateException("Required property: " + property);
		}
	}

	private String readPrompt(final String name) throws IOException
	{
		return new ClassPathResource("prompts/" + name + ".txt").getContentAsString(StandardCharsets.UTF_8);
	}
}
