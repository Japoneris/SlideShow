# Publishing the website

The static site lives in `docs/`. GitHub Pages can serve that directory directly from the default branch, so no build step and no external dependency is required.

## Files

| Path | Purpose |
|---|---|
| `docs/index.html` | Landing page, features and screenshot gallery |
| `docs/features.html` | Benefits and configuration pointers for photos, agenda, weather, shortcuts and tags |
| `docs/install.html` | Published releases, install and first-run instructions |
| `docs/changelog.html` | Summary of published releases |
| `docs/privacy.html` | Network endpoints, permissions and data handling |
| `docs/assets/site.css` | Shared stylesheet and responsive rules |
| `docs/.nojekyll` | Disables Jekyll processing for the static files |
| `docs/logo.png`, `docs/screenshots/` | Existing tracked artwork and web-sized device captures |
| `Screenshots/v17/`, `Screenshots/v19/` | Full-resolution device captures, grouped by release; the source material for `docs/screenshots/` |

All links inside the pages are relative (`install.html`, `assets/site.css`, `screenshots/…`), so the site works under a project path such as `/SlideShow/` as well as at a domain root. Links to repository documents use absolute HTTPS URLs with `/HEAD`.

## Local preview

From the repository root:

```bash
cd docs
python3 -m http.server 8000
```

Open `http://localhost:8000/`. Stop the server with Ctrl-C. Opening `docs/index.html` directly in a browser also works, but a local HTTP server matches the way GitHub Pages serves the files.

## Publish as a project page

1. Commit and push the site files to the default branch:

   ```bash
   git add docs/
   git commit -m "Add GitHub Pages site for SlideShow"
   git push origin HEAD
   ```

2. On GitHub, open the repository → **Settings** → **Pages**.
3. Under **Build and deployment**, set **Source** to **Deploy from a branch**.
4. Select branch `main` (or the actual default branch) and folder `/docs`, then click **Save**.
5. Wait for the deployment to finish. The site will be available at `https://japoneris.github.io/SlideShow/`.

No tag or release is required for the site; it updates when the default branch is pushed.

## Publish at the domain root

A project page keeps the `/SlideShow/` path. To use `https://japoneris.github.io/` instead:

1. Create a public repository named `japoneris.github.io`.
2. Copy the contents of `docs/` into the root of that repository and push.
3. In that repository's **Settings** → **Pages**, select **Deploy from a branch** → `main` → `/ (root)`.

The two sites are independent; updates must be copied to the user-site repository separately.

## Checks after deployment

- Load the home page and each navigation link; verify no 404s.
- Confirm every image in the galleries loads and the layout holds at a narrow viewport.
- If the page looks unstyled, confirm `docs/assets/site.css` and `docs/.nojekyll` were committed.
- Browser caches can retain an older version; hard-refresh after a new deployment.

## Screenshots

Full-resolution captures are kept in `Screenshots/<release>/` (`Land_` for landscape, `Port_` for portrait, `Settings_` for settings screens). `docs/screenshots/` holds the web-sized copies: landscape images are resized to 1024 px wide, portrait and settings images to 500 px wide, saved as progressive JPEG at quality 78.

To refresh the web copies after new captures, add the new file to `JOBS` in `scripts/make_docs_screenshots.py` and run it:

```bash
python3 scripts/make_docs_screenshots.py
```

The same mapping (source → `docs/screenshots/` name) is what the pages reference. Update `docs/index.html`, `docs/features.html` and the screenshot block in `readme.md` when a file name changes.

## Content sources

Feature and privacy statements are grounded in `readme.md`, `docs/network-disclosure.md` and the release notes in `changelog/`. The product is presented as a home dashboard; the slideshow is described as one of its features. Installation points users to published user releases, with a source-build fallback; repository-internal publication work is not described on the site.
