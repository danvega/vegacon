@import dev.danvega.vegacon.home.LandingPage
@param LandingPage page
!{var c = page.conference();}
@template.layout.page(title = c.name(), content = @`
<main class="wrap">
    <section class="hero">
        <div class="hero-copy">
            <h1 class="display">${c.name()}</h1>
            <p>The conference for Spring and Java developers.<br>${page.dates()}, ${c.venue()}, ${c.city()}.</p>
            <p class="hero-intro">Two days of talks on Spring, Java, and AI, plus a day of hands-on workshops.
                Learn from the people who build the tools you use every day, and leave with ideas you can ship on Monday.</p>
            <div class="hero-actions">
                <a class="btn btn-primary" href="/tickets">Get a ticket · from $490</a>
                <a class="btn" href="/cfp">Submit a talk</a>
            </div>
            <span class="pill pill-${page.cfp().style()}" id="cfp-badge">${page.cfp().text()}</span>
        </div>
        <%-- The animated card types this record out. The plain <pre> inside is what shows
             until the script loads, or if it never does. --%>
        <vegacon-code-card class="hero-card" city="${c.city()}" from="${c.startsOn().toString()}" to="${c.endsOn().toString()}"
                           cfp="${page.cfp().cfp().name()}">
        <pre class="code"><span class="record"><span class="c">// vegacon.dev</span>
<span class="k">public record</span> <span class="t">VegaCon</span>(
  String city,
  LocalDate from,
  LocalDate to,
  Cfp cfp
) {}

</span><span class="k">var</span> event = <span class="k">new</span> VegaCon(
  <span class="s">"${c.city()}"</span>,
  <span class="s">${c.startsOn().toString()}</span>, <span class="s">${c.endsOn().toString()}</span>,
  <span class="ok">Cfp.${page.cfp().cfp().name()}</span>
);</pre>
        </vegacon-code-card>
    </section>
    <script src="/js/vegacon-code-card.js" defer></script>
    <script>
        // The card fires cfp-open when jshell prints OPEN. Glow the CFP badge while it shows.
        document.addEventListener('cfp-open', e =>
            document.getElementById('cfp-badge')?.classList.toggle('on', e.detail.open));
    </script>

    <section class="section" aria-labelledby="speakers">
        <div class="section-head">
            <h2 id="speakers">Featured speakers</h2>
            <a class="more featured-more" href="/speakers">All ${page.speakerCount()} speakers →</a>
        </div>
        <div class="speakers featured">
            @for(var card : page.featured())
                @template.tags.speakerCard(card = card)
            @endfor
        </div>
        <a class="btn btn-small show-all-speakers" href="/speakers">All ${page.speakerCount()} speakers</a>
    </section>

    <section class="section" aria-labelledby="tracks">
        <div class="section-head"><h2 id="tracks">${page.tracks().size()} tracks</h2></div>
        <div class="tracks">
            @for(var summary : page.tracks())
                <div class="track-card track-${summary.track().css()}">
                    <h3><span class="dot"></span>${summary.track().label()}</h3>
                    <p>${summary.track().blurb()}</p>
                    <a href="/schedule?track=${summary.track().name()}">${summary.sessions()} ${summary.sessions() == 1 ? "session" : "sessions"} →</a>
                </div>
            @endfor
        </div>
    </section>

    <section class="section" id="tickets" aria-labelledby="tickets-title">
        <div class="section-head"><h2 id="tickets-title">Tickets</h2></div>
        <div class="tickets">
            <div class="ticket featured">
                <span class="tag">On sale until Jan 31</span>
                <h3>Early bird</h3>
                <span class="price">$490</span>
                <p>Both conference days, lunch, and the Wednesday evening party.</p>
                <a class="btn btn-primary" href="/tickets">Buy early bird</a>
            </div>
            <div class="ticket">
                <span class="tag">From Feb 1</span>
                <h3>Regular</h3>
                <span class="price">$690</span>
                <p>Everything in early bird, at the full price.</p>
            </div>
            <div class="ticket">
                <span class="tag">Add-on · Tue, June 8</span>
                <h3>Workshop day</h3>
                <span class="price">$290</span>
                <p>One full-day, hands-on workshop. 30 seats per room.</p>
            </div>
        </div>
    </section>

    <section class="section" aria-labelledby="sponsors">
        <div class="section-head">
            <h2 id="sponsors">Sponsors</h2>
            <a class="more" href="/sponsorship">Become a sponsor →</a>
        </div>
        <p class="sponsor-intro">The teams helping bring the Java community together.</p>
        <%-- Fictional sponsors and original marks for the conference demo. --%>
        <h3 class="sponsor-tier sponsor-tier-gold" id="gold-sponsors">Gold sponsor</h3>
        <div class="sponsors sponsors-gold" aria-labelledby="gold-sponsors">
            <div class="sponsor"><img src="/images/sponsors/kestrel-cloud.svg" alt="Kestrel Cloud" width="220" height="56" loading="lazy"></div>
        </div>
        <h3 class="sponsor-tier sponsor-tier-silver" id="silver-sponsors">Silver sponsors</h3>
        <div class="sponsors sponsors-silver" aria-labelledby="silver-sponsors">
            <div class="sponsor"><img src="/images/sponsors/quarkline.svg" alt="Quarkline" width="220" height="56" loading="lazy"></div>
            <div class="sponsor"><img src="/images/sponsors/tidebase.svg" alt="Tidebase" width="220" height="56" loading="lazy"></div>
        </div>
        <h3 class="sponsor-tier sponsor-tier-bronze" id="bronze-sponsors">Bronze sponsors</h3>
        <div class="sponsors sponsors-bronze" aria-labelledby="bronze-sponsors">
            <div class="sponsor"><img src="/images/sponsors/relayforge.svg" alt="Relayforge" width="220" height="56" loading="lazy"></div>
            <div class="sponsor"><img src="/images/sponsors/tracefield.svg" alt="Tracefield" width="220" height="56" loading="lazy"></div>
            <div class="sponsor"><img src="/images/sponsors/buildgrove.svg" alt="Buildgrove" width="220" height="56" loading="lazy"></div>
        </div>
    </section>
</main>
`)
