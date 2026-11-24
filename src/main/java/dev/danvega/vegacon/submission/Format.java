package dev.danvega.vegacon.submission;

public enum Format {

	TALK("Talk", "45 minutes, one speaker or two"),
	WORKSHOP("Workshop", "Full day on the workshop day, 30 seats"),
	LIGHTNING("Lightning", "10 minutes, no Q&A"),
	KEYNOTE("Keynote", "Invited, on the main stage");

	private final String label;

	private final String blurb;

	Format(String label, String blurb) {
		this.label = label;
		this.blurb = blurb;
	}

	public String label() {
		return label;
	}

	public String blurb() {
		return blurb;
	}

}
