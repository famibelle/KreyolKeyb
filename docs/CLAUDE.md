# Brand Assets

`docs/charte-graphique.html` is the brand reference page: logo rules, the three palettes and what each is for, typography, reusable components, editorial rules. It *describes* the values that live in `docs/assets/theme.css`, `res/values/colors.xml` and `docs/publicites.html` rather than redefining them, so those files stay the single source and the page follows when they change.

Note the three palettes are deliberately distinct and must not be mixed inside one support: communication (theme.css, muted, made for long text), product (colors.xml, vivid, a keyboard is read in a tenth of a second), advertising (publicites.html, hardcoded gradients that survive network compression).

`scripts/tag_assets.py` writes the Potomitan™ authorship and copyright into every visual's metadata (PNG iTXt + XMP, JPEG Exif/XMP/COM, SVG tags, PDF docinfo + XMP). It works at the chunk/segment level, so **nothing is re-encoded** and repeated runs never degrade a JPEG; it is idempotent, and `--check` reports files that lost their metadata. `docs/assets/ads/generate.py` calls it after every export, because Chrome writes bare PNGs. Third-party visuals (Google Play badge, stock imagery) are skipped by name: stamping our copyright on them would be false. PDF support needs `pikepdf`; without it the PDFs are skipped and the run says so. Note it takes no `--help`: an unknown flag just runs the full stamping pass (and, on the tracked PDFs, rewrites their XMP even with no visible change, so `git checkout` those back if you triggered it by accident).

## Page Nouveautés (`nouveautes.html` + `stats/exclusive_features.json`)

**Every nouveauté in `exclusive_features.json` carries a screenshot of the feature** (`image` + `image_alt`), on the model of the « Un onglet Dictionnaire » entry. The rule holds for any new entry: the capture goes in with the text, not later.

- **Write the entry in `CURATED` in `scripts/generate_exclusive_features.py`, never only in the JSON.** A daily workflow regenerates the JSON from the CHANGELOG plus `CURATED`: an entry written only in the JSON is replaced the next morning by a truncated CHANGELOG extract titled « Ajouté », with no image (it happened to 23.2.0 on 2026-10-20). Then run the script to write the JSON.
- The file lives in `docs/Screenshots/`, named `nouveaute_<version>_<sujet>.png`.
- Frame on the useful content: no status bar, no navigation bar, no phone chrome. The page's `.feature .shot` rule adds the border and rounded corners itself, and paints a white ground behind the image.
- Run `scripts/tag_assets.py` over the new file (Potomitan™ metadata) before committing.
- A nouveauté that does not photograph (a speed gain, a haptic return, a system setting) stays with no `image`: do not force a capture that shows nothing. A genuine before/after needs the old version rebuilt, as for `nouveaute_10.14.2_graisse_touches.png`; leave it unillustrated rather than faking the "before".
- `image_alt` describes what is on screen in French, factually, and names the kréyòl words visible so the entry still reads without the image.

## Newsletter (`newsletter/`)

`newsletter/index.html` is the archive, newest edition first; each edition is `newsletter/AAAA-MM.html`, in French only, with its share image `newsletter/AAAA-MM/partage.png` rendered from the `partage.html` next to it. Editions reference the existing captures through `../Screenshots/` rather than copying them. The `substack` skill (`.claude/skills/substack/`) writes both the Substack post and the site edition; the footer links the archive as « Newsletters ».

## Press releases (`presse/`)

`presse/index.html` is the archive, newest first, on the newsletter template. Each release is `presse/AAAA-MM-<sujet>.html` plus `presse/AAAA-MM-<sujet>-mail.html`, the version the owner copies into a mail (inline styles, absolute URLs, `noindex`, subject and body copy buttons, sharing `newsletter/copier-mail.js`). Images and `partage.html`/`partage.png` go in the folder of the same name. To add one, copy the previous release's two pages, prepend a `<li class="edition">` to the archive and update the « Dernier communiqué » link in `presskit.md`. Releases carry no contact block (owner, 2026-12-29), only the link to the press kit. Never leave a placeholder in the mail version: it is sent as is. The releases dated July to November 2026 were written in December 2026 and say so on the page (`.retro`): never backdate one silently, and never invent a quote. They have no mail version. TV and press coverage sits in the same timeline, at its date, as `<li class="edition media">`. No release about the occupational-therapy sheet (owner, 2026-12-29). Each media entry needs an `id`. After any change to the list, run `python3 scripts/generate_press_feed.py`: it rebuilds the RSS feed `presse/flux.xml` from `index.html` (`--verifier` checks it); copy the `rel="alternate"` link into each new release page.
