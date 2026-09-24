<%-- Ask VegaCon, the chat in the lower right. /js/ask-vegacon.js makes it work. --%>
<div class="ask" data-ask>
    <section class="ask-panel" id="ask-panel" aria-labelledby="ask-title" hidden>
        <header class="ask-head">
            <div>
                <strong id="ask-title">Ask VegaCon</strong>
                <span>Answers from the schedule and speaker list</span>
            </div>
            <div class="ask-actions">
                <button class="ask-new" type="button">New chat</button>
                <button class="ask-close" type="button" aria-label="Close Ask VegaCon">&times;</button>
            </div>
        </header>
        <ol class="ask-log" aria-live="polite">
            <li class="ask-msg ask-bot"><p>Hi! Ask me about the schedule, the speakers, or the call for papers.</p></li>
        </ol>
        <div class="ask-suggest">
            <button type="button">When is the opening keynote?</button>
            <button type="button">Any talks on virtual threads?</button>
            <button type="button">When does the CFP close?</button>
        </div>
        <form class="ask-form">
            <label class="visually-hidden" for="ask-input">Your question</label>
            <input id="ask-input" name="question" maxlength="500" autocomplete="off" required placeholder="Ask about talks, speakers, rooms">
            <button class="btn btn-dark btn-small" type="submit">Send</button>
        </form>
        <p class="ask-note">AI answers can be wrong. Check the schedule to be sure.</p>
    </section>
    <button class="ask-toggle" type="button" aria-expanded="false" aria-controls="ask-panel">
        <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M21 12a8 8 0 0 1-11.6 7.1L4 20l1-4.6A8 8 0 1 1 21 12z"/></svg>
        <span>Ask VegaCon</span>
    </button>
</div>
