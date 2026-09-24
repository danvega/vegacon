# Real speaker headshot edits

Created September 24, 2026 with the built-in imagegen tool. Each edit used the named source photograph as image 1 and `src/main/resources/static/images/speakers/tomas-ferreira.jpg` as image 2 for style only. Generated outputs were exported as 640 × 640 JPEGs for the website.

## Shared prompt

Use case: identity-preserve. Asset type: square 1:1 conference speaker headshot, 1024x1024. Image 1 is the photograph to edit; image 2 is ONLY a style/framing/background reference, NOT a person to imitate. Edit image 1 into a black-and-white editorial portrait matching the reference lineup: neutral light-gray seamless background, soft natural studio contrast, shoulders visible, centered head with comfortable margin above full hair, face approximately 55 percent of image height. Preserve the exact photographed person's identity, facial proportions, natural skin texture, age, hair, facial hair, clothing design, smile and expression. Change only framing, background, monochrome tonality and gentle light balancing. Do not reshape, beautify, invent a different face, imitate image 2's face or outfit, or remove distinctive facial features. No text, logos, border, watermark or additional people.

## Dan Vega — additional instruction

Subject in image 1: Dan Vega. Retain his receding hairline, exact eyes, toothy smile, and black polo. Output only the finished portrait.

Input: `sources/dan-vega.jpg`. Output: `src/main/resources/static/images/speakers/danvega-portrait.jpg`.

## Nate Schutta — additional instruction

Subject in image 1: Nate Schutta. Preserve his glasses, beard, smile and especially the distinctive birthmark around the eye and cheek on the RIGHT side of the image; retain its shape and relative darkness in monochrome. Keep the polo shirt design, rendered gray. Output only the finished portrait.

Input: `sources/nate-schutta.jpg`. Output: `src/main/resources/static/images/speakers/ntschutta-portrait.jpg`.
