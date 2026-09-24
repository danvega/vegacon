@import dev.danvega.vegacon.security.CurrentRequest
@import dev.danvega.vegacon.speaker.Speaker
@import gg.jte.Content
@param String title
@param String active = ""
@param Speaker me = null
@param Content content
!{var username = CurrentRequest.username();}
!{var account = @`
    @if(username == null)
        <a href="/login" aria-current="${active.equals("login") ? "page" : null}">Log in</a>
    @else
        <form class="logout" method="post" action="/logout">
            @template.tags.csrf()
            <button class="btn btn-small" type="submit">Log out</button>
        </form>
    @endif
`;}
!{var links = @`
    <a href="/schedule" aria-current="${active.equals("schedule") ? "page" : null}">Schedule</a>
    <a href="/speakers" aria-current="${active.equals("speakers") ? "page" : null}">Speakers</a>
    <a href="/cfp" aria-current="${active.equals("cfp") ? "page" : null}">Call for papers</a>
    @if(CurrentRequest.hasRole("ORGANIZER"))
        <a href="/organizer" aria-current="${active.equals("organizer") ? "page" : null}">Dashboard</a>
    @endif
    @if(me == null)
        <a href="/#tickets">Tickets</a>
    @else
        <a href="/my/submissions" aria-current="${active.equals("mine") ? "page" : null}">My submissions</a>
    @endif
`;}
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>${title}</title>
    <link rel="icon" type="image/svg+xml" href="/favicon.svg">
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link rel="stylesheet" href="https://fonts.googleapis.com/css2?family=Atkinson+Hyperlegible+Next:wght@400;700;800&family=JetBrains+Mono:wght@400;500;700&display=swap">
    <link rel="stylesheet" href="/css/vegacon.css">
</head>
<body>
<header class="nav">
    <div class="wrap">
        <a class="brand" href="/" aria-label="VegaCon home">
            <img class="brand-mark" src="/images/brand/vegacon-mark.svg" width="36" height="36" alt="">
            <span>VegaCon</span>
        </a>
        <nav class="nav-links" aria-label="Main">
            ${links}
            @if(me != null)
                <span class="me">@template.tags.avatar(speaker = me)${me.githubUsername()}</span>
            @elseif(username != null)
                <span class="me">${username}</span>
            @endif
            ${account}
            @if(username == null)
                <a class="btn btn-dark btn-small" href="/tickets">Get a ticket</a>
            @endif
        </nav>
        <details class="menu">
            <summary>Menu</summary>
            <nav aria-label="Main">${links}${account}</nav>
        </details>
    </div>
</header>

${content}

<footer class="footer">
    <div class="wrap">
        <span>VegaCon 2027 · Lakeside Hall, Cleveland, OH</span>
        <nav aria-label="Footer">
            <a href="/code-of-conduct">Code of conduct</a>
            <a href="/contact">Contact</a>
            <a href="/sponsorship">Sponsorship</a>
        </nav>
    </div>
</footer>
</body>
</html>
