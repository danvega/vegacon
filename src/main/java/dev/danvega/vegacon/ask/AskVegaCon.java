package dev.danvega.vegacon.ask;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

/**
 * The assistant. One {@link ChatClient} with a system prompt and the {@link ConferenceGuide}
 * tools, so it answers from the real schedule.
 */
@Service
class AskVegaCon {

	static final String NO_KEY = "missing";

	private static final Logger log = LoggerFactory.getLogger(AskVegaCon.class);

	private final ChatClient chat;

	private final boolean hasKey;

	AskVegaCon(ChatClient.Builder builder, ConferenceGuide guide,
			@Value("classpath:prompts/ask-vegacon.md") Resource systemPrompt,
			@Value("${spring.ai.openai.api-key}") String apiKey) {
		this.chat = builder.defaultSystem(systemPrompt).defaultTools(guide).build();
		this.hasKey = !NO_KEY.equals(apiKey);
	}

	Answer ask(String question) {
		if (!hasKey) {
			return new Answer("Ask VegaCon isn't set up yet. Set OPENAI_API_KEY and restart the app.", false);
		}
		try {
			String answer = chat.prompt().user(question).call().content();
			return answer == null || answer.isBlank()
					? new Answer("I don't have an answer for that. Try asking another way.", true)
					: new Answer(answer.strip(), true);
		}
		catch (RuntimeException ex) {
			log.warn("Ask VegaCon couldn't answer: {}", ex.getMessage());
			return new Answer("I can't answer right now. Please try again in a minute.", false);
		}
	}

	/**
	 * @param text what to show the visitor
	 * @param answered false when the assistant is down or not set up
	 */
	record Answer(String text, boolean answered) {
	}

}
