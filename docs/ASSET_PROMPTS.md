# Generated asset prompts

## App icon source

Tool: built-in image generation

> Use case: logo-brand  
> Asset type: 1024×1024 Android app icon source illustration for Kemistri Everyday  
> Input image: the supplied Kemistri Everyday design board is a style and character reference only  
> Primary request: create a polished, text-free square app icon featuring the cheerful round blue chemistry mascot from the reference, with a small white letter K on its body, surrounded by four glossy atom spheres in orange, pink, green and purple and two fresh green leaves  
> Scene/backdrop: bright cyan-to-sky-blue rounded-square-friendly background with soft clouds and subtle leafy chemistry-garden cues near the bottom  
> Style/medium: premium friendly 3D cartoon game illustration, clean mobile app icon, crisp silhouette, joyful educational tone  
> Composition/framing: centered close-up mascot, large readable face, generous safe margins for Android adaptive icon crop, no border  
> Lighting/mood: bright soft daylight, glossy highlights, energetic and welcoming  
> Color palette: cyan, deep blue, lime green, orange and warm pink  
> Constraints: no words, no title, no extra letters besides the single white K on the mascot, no chemical formulas, no watermark, no device mockup; scientifically neutral decorative atom spheres; readable at small sizes

## Intro comic: Mendeleev and Agent M

The intro comic (`ui/IntroComic.kt`) uses eight Mendeleev poses copied from Kemistri
(`hotel_mendeleev_*`, converted to 640 px WebP in `drawable-nodpi/mendeleev_*.webp`).
Two storyboard poses are missing; until they exist the comic reuses the closest pose with an
emoji prop (🔍). Agent M is drawn in code (`AgentM` in `IntroComic.kt`), so it needs no image,
but a painted version can replace it later.

Shared style for every pose: match the existing Kemistri Mendeleev exactly: same face, long white
hair and beard, brown frock coat, mustard waistcoat, red bow tie, dark trousers, flat 2D cartoon
with clean dark outlines and soft cel shading, full body, standing, soft oval floor shadow,
**transparent background**, 560 × 820 px, no text, no watermark.

### mendeleev_detective.webp

> Primary request: Mendeleev wearing a brown checked deerstalker hat, holding a large brass
> magnifying glass up to one eye, which looks hugely magnified through the lens; the other hand on
> his hip; a playful, determined expression.
> Constraints: shared style above; the hat must not hide his hair silhouette; no pipe.

### mendeleev_point_viewer.webp

> Primary request: Mendeleev leaning forward and pointing straight at the viewer with his right
> index finger (foreshortened towards the camera), eyebrows raised, delighted grin, as if saying
> "You again! Excellent timing!"
> Constraints: shared style above.

### agent_m.webp (optional, replaces the drawn Agent M)

> Primary request: the round blue Kemistri Everyday molecule mascot (white letter K on its body,
> four glossy atom spheres in orange, pink, green and purple on short grey bonds) wearing sleek
> black sunglasses and a tiny curly earpiece wire, smiling confidently like a cartoon secret agent.
> Style/medium: the same glossy 3D cartoon as the app icon, full figure, transparent background,
> 512 × 512 px, no text, no watermark.
