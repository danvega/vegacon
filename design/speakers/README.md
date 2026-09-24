# Fictional speaker portraits

Generated with the built-in imagegen tool for the VegaCon demo. All subjects are fictional; these are not photographs of real speakers.

## Guest keynote speakers

Nate Schutta and Dan Vega are real speakers added to the demo at Dan's request. Dan’s current portrait is the original photo he supplied, displayed using the site’s shared grayscale filter and square crop. Nate’s portrait uses a headshot from his website, edited with the built-in imagegen tool to match the monochrome lineup. Original downloaded source photographs are retained in `sources/`.

- `danvega-photo.png`: original uploaded photo supplied by Dan on September 24, 2026; copied unchanged. The previous `danvega-portrait.jpg` imagegen edit is retained but no longer used.
- `ntschutta-portrait.jpg`: [Nate's website](https://ntschutta.io/), [source photograph](https://ntschutta.io/img/portrait-large.jpg).

The earlier imagegen edits use a soft gray background, black-and-white tonality and consistent head-and-shoulders framing. Faces, expressions, glasses and distinctive features were instructed to remain intact. Final web assets are 640 × 640 JPEGs. The exact edit prompts are recorded in `headshot-prompts.md`.

The earlier GitHub avatars remain available as originals:

- `ntschutta.png`: [Nate Schutta's GitHub profile](https://github.com/ntschutta), [original avatar](https://avatars.githubusercontent.com/u/66812?v=4).
- `danvega.png`: [Dan Vega's GitHub profile](https://github.com/danvega), [original avatar](https://avatars.githubusercontent.com/u/349507?v=4).

Retrieved September 24, 2026. Bios reference their public profiles and [Fundamentals of Software Engineering](https://www.danvega.dev/books/fundamentals-of-software-engineering). The keynote abstract is original demo copy.

Their joint keynote opens Wednesday. Maren's keynote closes it, at 4:15 PM. `coSpeakers` in the JSON lists additional presenters by GitHub username; the primary `speaker` continues to own the submission.

## Generated portraits

The app serves the optimized square JPEGs from `src/main/resources/static/images/speakers/`. Image paths are recorded in `data/vegacon-2027.json` and its generated SQL equivalent, `db/seed/R__seed_vegacon_2027.sql`.

Six additional fictional portraits for Olu Adeyemi, Marta Nowak, Diego Alvarez, Freya Nilsen, Samir Haddad, and Grace Liu are documented in [additional-portraits.md](additional-portraits.md), including the complete prompts and saved asset paths.

## Final prompt set

### maren-albrecht

```text
Use case: photorealistic-natural
Asset type: square headshot for a fictional software conference speaker in the VegaCon demo app.
Primary request: Generate one fictional person, not a real individual or celebrity.
Style: natural professional editorial portrait photograph, authentic skin texture, approachable, tasteful casual clothing without logos.
Composition: square 1:1 image, chest-up centered portrait, full hair visible with comfortable space above head, looking at camera, face large enough to read as a small avatar.
Scene: plain light warm-gray seamless studio backdrop.
Lighting: soft diffused daylight, restrained contrast, subtle shadows; consistent conference portrait series, monochrome black and white.
Constraints: one person only, no text, no watermark, no border, no props.
Subject: Maren Albrecht, a fictional woman in her early 40s, short softly waved dark bob, small round glasses, relaxed smile, dark crewneck and light textured blazer.
```

### tomas-ferreira

```text
Use case: photorealistic-natural
Asset type: square headshot for a fictional software conference speaker in the VegaCon demo app.
Primary request: Generate one fictional person, not a real individual or celebrity.
Style: natural professional editorial portrait photograph, authentic skin texture, approachable, tasteful casual clothing without logos.
Composition: square 1:1 image, chest-up centered portrait, full hair visible with comfortable space above head, looking at camera, face large enough to read as a small avatar.
Scene: plain light warm-gray seamless studio backdrop.
Lighting: soft diffused daylight, restrained contrast, subtle shadows; consistent conference portrait series, monochrome black and white.
Constraints: one person only, no text, no watermark, no border, no props.
Subject: Tomás Ferreira, a fictional man in his late 30s, olive skin, dark curly hair, neatly trimmed beard, friendly open smile, dark casual overshirt.
```

### priya-raman

```text
Use case: photorealistic-natural
Asset type: square headshot for a fictional software conference speaker in the VegaCon demo app.
Primary request: Generate one fictional person, not a real individual or celebrity.
Style: natural professional editorial portrait photograph, authentic skin texture, approachable, tasteful casual clothing without logos.
Composition: square 1:1 image, chest-up centered portrait, full hair visible with comfortable space above head, looking at camera, face large enough to read as a small avatar.
Scene: plain light warm-gray seamless studio backdrop.
Lighting: soft diffused daylight, restrained contrast, subtle shadows; consistent conference portrait series, monochrome black and white.
Constraints: one person only, no text, no watermark, no border, no props.
Subject: Priya Raman, a fictional South Asian woman in her late 30s, shoulder-length wavy dark hair, confident warm smile, simple dark blouse.
```

### jonas-devries

```text
Use case: photorealistic-natural
Asset type: square headshot for a fictional software conference speaker in the VegaCon demo app.
Primary request: Generate one fictional person, not a real individual or celebrity.
Style: natural professional editorial portrait photograph, authentic skin texture, approachable, tasteful casual clothing without logos.
Composition: square 1:1 image, chest-up centered portrait, full hair visible with comfortable space above head, looking at camera, face large enough to read as a small avatar.
Scene: plain light warm-gray seamless studio backdrop.
Lighting: soft diffused daylight, restrained contrast, subtle shadows; consistent conference portrait series, monochrome black and white.
Constraints: one person only, no text, no watermark, no border, no props.
Subject: Jonas de Vries, a fictional man in his early 50s, short silver hair, light stubble, rectangular glasses, kind smile, casual dark button-down shirt.
```

### aiko-tanaka

```text
Use case: photorealistic-natural
Asset type: square headshot for a fictional software conference speaker in the VegaCon demo app.
Primary request: Generate one fictional person, not a real individual or celebrity.
Style: natural professional editorial portrait photograph, authentic skin texture, approachable, tasteful casual clothing without logos.
Composition: square 1:1 image, chest-up centered portrait, full hair visible with comfortable space above head, looking at camera, face large enough to read as a small avatar.
Scene: plain light warm-gray seamless studio backdrop.
Lighting: soft diffused daylight, restrained contrast, subtle shadows; consistent conference portrait series, monochrome black and white.
Constraints: one person only, no text, no watermark, no border, no props.
Subject: Aiko Tanaka, a fictional East Asian woman in her early 30s, chin-length straight dark bob with bangs, cheerful smile, simple knit crewneck.
```

### sofia-marin

```text
Use case: photorealistic-natural
Asset type: square headshot for a fictional software conference speaker in the VegaCon demo app.
Primary request: Generate one fictional person, not a real individual or celebrity.
Style: natural professional editorial portrait photograph, authentic skin texture, approachable, tasteful casual clothing without logos.
Composition: square 1:1 image, chest-up centered portrait, full hair visible with comfortable space above head, looking at camera, face large enough to read as a small avatar.
Scene: plain light warm-gray seamless studio backdrop.
Lighting: soft diffused daylight, restrained contrast, subtle shadows; consistent conference portrait series, monochrome black and white.
Constraints: one person only, no text, no watermark, no border, no props.
Subject: Sofia Marin, a fictional woman in her mid 30s, olive skin, long dark curly hair, relaxed bright smile, simple dark turtleneck.
```

### kwame-mensah

```text
Use case: photorealistic-natural
Asset type: square headshot for a fictional software conference speaker in the VegaCon demo app.
Primary request: Generate one fictional person, not a real individual or celebrity.
Style: natural professional editorial portrait photograph, authentic skin texture, approachable, tasteful casual clothing without logos.
Composition: square 1:1 image, chest-up centered portrait, full hair visible with comfortable space above head, looking at camera, face large enough to read as a small avatar.
Scene: plain light warm-gray seamless studio backdrop.
Lighting: soft diffused daylight, restrained contrast, subtle shadows; consistent conference portrait series, monochrome black and white.
Constraints: one person only, no text, no watermark, no border, no props.
Subject: Kwame Mensah, a fictional Black man in his early 40s, close-cropped hair and short beard, round glasses, friendly broad smile, textured casual jacket over plain shirt.
```

### lena-kowalski

```text
Use case: photorealistic-natural
Asset type: square headshot for a fictional software conference speaker in the VegaCon demo app.
Primary request: Generate one fictional person, not a real individual or celebrity.
Style: natural professional editorial portrait photograph, authentic skin texture, approachable, tasteful casual clothing without logos.
Composition: square 1:1 image, chest-up centered portrait, full hair visible with comfortable space above head, looking at camera, face large enough to read as a small avatar.
Scene: plain light warm-gray seamless studio backdrop.
Lighting: soft diffused daylight, restrained contrast, subtle shadows; consistent conference portrait series, monochrome black and white.
Constraints: one person only, no text, no watermark, no border, no props.
Subject: Lena Kowalski, a fictional woman in her early 30s, fair skin, shoulder-length straight light hair tucked behind one ear, subtle smile, simple collared shirt.
```

### daniel-okafor

```text
Use case: photorealistic-natural
Asset type: square headshot for a fictional software conference speaker in the VegaCon demo app.
Primary request: Generate one fictional person, not a real individual or celebrity.
Style: natural professional editorial portrait photograph, authentic skin texture, approachable, tasteful casual clothing without logos.
Composition: square 1:1 image, chest-up centered portrait, full hair visible with comfortable space above head, looking at camera, face large enough to read as a small avatar.
Scene: plain light warm-gray seamless studio backdrop.
Lighting: soft diffused daylight, restrained contrast, subtle shadows; consistent conference portrait series, monochrome black and white.
Constraints: one person only, no text, no watermark, no border, no props.
Subject: Daniel Okafor, a fictional Black man in his mid 30s, short natural twists, clean-shaven face, easy confident smile, dark crewneck sweater.
```

### ines-carvalho

```text
Use case: photorealistic-natural
Asset type: square headshot for a fictional software conference speaker in the VegaCon demo app.
Primary request: Generate one fictional person, not a real individual or celebrity.
Style: natural professional editorial portrait photograph, authentic skin texture, approachable, tasteful casual clothing without logos.
Composition: square 1:1 image, chest-up centered portrait, full hair visible with comfortable space above head, looking at camera, face large enough to read as a small avatar.
Scene: plain light warm-gray seamless studio backdrop.
Lighting: soft diffused daylight, restrained contrast, subtle shadows; consistent conference portrait series, monochrome black and white.
Constraints: one person only, no text, no watermark, no border, no props.
Subject: Inês Carvalho, a fictional woman in her early 40s, olive skin, shoulder-length dark wavy hair with a side part, small earrings, gentle smile, linen collared blouse.
```

### ravi-iyer

```text
Use case: photorealistic-natural
Asset type: square headshot for a fictional software conference speaker in the VegaCon demo app.
Primary request: Generate one fictional person, not a real individual or celebrity.
Style: natural professional editorial portrait photograph, authentic skin texture, approachable, tasteful casual clothing without logos.
Composition: square 1:1 image, chest-up centered portrait, full hair visible with comfortable space above head, looking at camera, face large enough to read as a small avatar.
Scene: plain light warm-gray seamless studio backdrop.
Lighting: soft diffused daylight, restrained contrast, subtle shadows; consistent conference portrait series, monochrome black and white.
Constraints: one person only, no text, no watermark, no border, no props.
Subject: Ravi Iyer, a fictional South Asian man in his early 40s, short wavy dark hair, light stubble, rectangular dark glasses, warm smile, casual knit polo.
```

### hannah-berg

```text
Use case: photorealistic-natural
Asset type: square headshot for a fictional software conference speaker in the VegaCon demo app.
Primary request: Generate one fictional person, not a real individual or celebrity.
Style: natural professional editorial portrait photograph, authentic skin texture, approachable, tasteful casual clothing without logos.
Composition: square 1:1 image, chest-up centered portrait, full hair visible with comfortable space above head, looking at camera, face large enough to read as a small avatar.
Scene: plain light warm-gray seamless studio backdrop.
Lighting: soft diffused daylight, restrained contrast, subtle shadows; consistent conference portrait series, monochrome black and white.
Constraints: one person only, no text, no watermark, no border, no props.
Subject: Hannah Berg, a fictional woman in her late 40s, fair skin with natural freckles, short light pixie haircut, welcoming smile, dark cardigan over simple shirt.
```

### mateo-rossi

```text
Use case: photorealistic-natural
Asset type: square headshot for a fictional software conference speaker in the VegaCon demo app.
Primary request: Generate one fictional person, not a real individual or celebrity.
Style: natural professional editorial portrait photograph, authentic skin texture, approachable, tasteful casual clothing without logos.
Composition: square 1:1 image, chest-up centered portrait, full hair visible with comfortable space above head, looking at camera, face large enough to read as a small avatar.
Scene: plain light warm-gray seamless studio backdrop.
Lighting: soft diffused daylight, restrained contrast, subtle shadows; consistent conference portrait series, monochrome black and white.
Constraints: one person only, no text, no watermark, no border, no props.
Subject: Mateo Rossi, a fictional man in his late 40s, olive skin, medium-length swept-back salt-and-pepper hair, short beard, relaxed smile, open-collar linen shirt.
```

### yuki-sato

```text
Use case: photorealistic-natural
Asset type: square headshot for a fictional software conference speaker in the VegaCon demo app.
Primary request: Generate one fictional person, not a real individual or celebrity.
Style: natural professional editorial portrait photograph, authentic skin texture, approachable, tasteful casual clothing without logos.
Composition: square 1:1 image, chest-up centered portrait, full hair visible with comfortable space above head, looking at camera, face large enough to read as a small avatar.
Scene: plain light warm-gray seamless studio backdrop.
Lighting: soft diffused daylight, restrained contrast, subtle shadows; consistent conference portrait series, monochrome black and white.
Constraints: one person only, no text, no watermark, no border, no props.
Subject: Yuki Sato, a fictional East Asian man in his mid 40s, short dark hair with a little gray at temples, clean-shaven, thin round glasses, warm smile, dark casual jacket.
```

### emma-lindqvist

```text
Use case: photorealistic-natural
Asset type: square headshot for a fictional software conference speaker in the VegaCon demo app.
Primary request: Generate one fictional person, not a real individual or celebrity.
Style: natural professional editorial portrait photograph, authentic skin texture, approachable, tasteful casual clothing without logos.
Composition: square 1:1 image, chest-up centered portrait, full hair visible with comfortable space above head, looking at camera, face large enough to read as a small avatar.
Scene: plain light warm-gray seamless studio backdrop.
Lighting: soft diffused daylight, restrained contrast, subtle shadows; consistent conference portrait series, monochrome black and white.
Constraints: one person only, no text, no watermark, no border, no props.
Subject: Emma Lindqvist, a fictional woman in her early 30s, light skin, light wavy hair loosely tied back, small round glasses, friendly smile, simple textured sweater.
```

### noah-becker

```text
Use case: photorealistic-natural
Asset type: square headshot for a fictional software conference speaker in the VegaCon demo app.
Primary request: Generate one fictional person, not a real individual or celebrity.
Style: natural professional editorial portrait photograph, authentic skin texture, approachable, tasteful casual clothing without logos.
Composition: square 1:1 image, chest-up centered portrait, full hair visible with comfortable space above head, looking at camera, face large enough to read as a small avatar.
Scene: plain light warm-gray seamless studio backdrop.
Lighting: soft diffused daylight, restrained contrast, subtle shadows; consistent conference portrait series, monochrome black and white.
Constraints: one person only, no text, no watermark, no border, no props.
Subject: Noah Becker, a fictional man in his late 20s, light skin, tousled short dark hair, clean-shaven, easy smile, simple casual crewneck.
```
