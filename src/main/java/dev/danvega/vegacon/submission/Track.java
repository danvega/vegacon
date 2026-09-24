package dev.danvega.vegacon.submission;

public enum Track {

	SPRING("Spring", "Spring Boot 4, Framework 7, data, security, and running it in production."),
	JAVA("Java", "The language and the JVM: virtual threads, records, pattern matching, performance."),
	AI("AI", "Spring AI, agents, retrieval, and how to test code that calls a model.");

	private final String label;

	private final String blurb;

	Track(String label, String blurb) {
		this.label = label;
		this.blurb = blurb;
	}

	public String label() {
		return label;
	}

	public String blurb() {
		return blurb;
	}

	/** The CSS name for this track's colors: spring, java, or ai. */
	public String css() {
		return name().toLowerCase();
	}

}
