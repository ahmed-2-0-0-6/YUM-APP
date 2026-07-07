# YUM — Native Android App

A native Kotlin + Jetpack Compose Android app for the YUM clothing store, built directly
against your **live Supabase backend** (same database the website uses — no separate
mobile backend, no re-entered data).

## What's inside

- **Home** — hero, USP strip, category grid, all-products grid
- **Collection** (`/collections/[slug]` equivalent) — title + description + product grid
- **Product detail** — gallery, variant picker, fabric, Add to Cart
- **Cart** — line items, qty stepper, subtotal
- **Checkout** — guest or signed-in, COD, single "Place order" → inserts into `orders`
- **Order success**
- **Auth** — email/password sign in & sign up
- **Account** — profile + past orders with status pill
- **Search** — `ilike` title search, debounced

All screens match `YUM_DESIGN_SYSTEM.md`: OKLCH-derived color tokens, Cormorant Garamond
serif headings / Inter body, 4dp (`0.25rem`) corner radius everywhere, hairline borders
instead of shadows, cherry-red (`#C1272D`) as the only chromatic accent, light-mode only.

## The "auto-updates when the database changes" part

`CatalogRepository` opens a **Supabase Realtime channel** on the `products` and
`collections` tables. Whenever a row is inserted/updated/deleted (e.g. an admin adds a new
product from the Supabase dashboard or the web app's `/admin` panel), Postgres pushes a
change event over that channel, the repository re-fetches, and every screen observing the
`StateFlow` recomposes with the new data — automatically, with **no app update or manual
refresh** required. This is standard Supabase Realtime (Postgres logical replication →
websocket), the same mechanism the spec's backend already supports.

## Before you open this in Android Studio

**Important — read this first.** This project was generated in a sandboxed environment
with no Android SDK and no network access to Google's/JCenter's Android package servers,
so **it has not been compiled or run**. I've written it carefully against the Supabase
Postgres schema and RLS rules in `YUM_PROJECT_SPEC.md`, but you should expect to spend a
little time getting it to build cleanly, specifically:

1. **Supabase Kotlin SDK API surface.** `supabase-kt` (`io.github.jan-tennert.supabase`)
   moves fast between versions and I couldn't verify the exact method/package names against
   its current docs. If something doesn't resolve, check
   https://github.com/supabase-community/supabase-kt against the version pinned in
   `app/build.gradle.kts` (`bom:2.5.4`) and adjust imports/calls — the *logic* (which
   tables, filters, and RLS-respecting calls to make) is correct per the spec; only exact
   method names might need small tweaks.
2. **Fonts.** Cormorant Garamond / Inter aren't bundled (I had no network access to fetch
   the actual font files). The app currently falls back to `FontFamily.Serif` /
   `FontFamily.SansSerif`, which is close but not pixel-exact. Download the two families
   from Google Fonts and drop the `.ttf` files into `app/src/main/res/font/` using the
   filenames noted in `ui/theme/Type.kt`, then swap the fallback functions there for real
   `Font(R.font....)` references.
3. **Logo asset.** The round header logo and launcher icon are placeholder shapes — drop
   your actual `logo.jpg` into `res/drawable` and wire it into `YumHeader.kt` and the
   launcher icon.
4. **Gradle/AGP versions** are current as of my knowledge (AGP 8.5, Kotlin 1.9.24, Compose
   BOM 2024.06) — Android Studio will prompt to upgrade if newer versions exist by the time
   you open it; accepting that prompt is fine.

None of this affects the underlying design: colors, typography scale, spacing, component
behavior, and Supabase queries/RLS handling are all built exactly to the two spec
documents. Once it builds, it talks straight to your real backend.

## Admin writes

Per the spec, `products` / `collections` / `variants` / `videos` / `brands` are
admin-write-only via RLS. This app is a **storefront**, not an admin panel — it never
attempts writes to those tables. Manage catalog data from the existing web app's `/admin`
or the Supabase dashboard, same as today; this app just reflects it live.

## Building the APK without Android Studio (free, in the cloud)

This project includes `.github/workflows/build.yml`, a GitHub Actions workflow that
compiles a debug APK on GitHub's own servers — you never install anything locally.

1. Go to https://github.com and create a free account if you don't have one.
2. Click **New repository** (top right → "+" → "New repository"). Name it anything, e.g.
   `yum-android`. Keep it Public (simpler; Private also works, just uses your monthly
   Actions minutes). Don't add a README/gitignore — leave it empty. Click **Create**.
3. On the next page, click **"uploading an existing file"**.
4. Unzip `YUM_Android_App.zip` on your computer, then drag the whole `YumAndroid` folder
   (all of it, including the hidden `.github` folder) into that GitHub upload box.
   - If your browser/file picker hides the `.github` folder: on Windows enable "Show
     hidden items" in File Explorer's View tab first, then drag again.
5. Scroll down, click **Commit changes**.
6. Click the **Actions** tab at the top of the repo. You should see a workflow run
   already in progress (or click **"I understand my workflows, go ahead and enable them"**
   if prompted, then push again / re-run).
7. Wait 3–5 minutes for it to finish (green check ✅).
8. Click into the finished run → scroll to **Artifacts** at the bottom → download
   **YUM-debug-apk**. That's a zip containing `app-debug.apk`.
9. Transfer that `.apk` to your Android phone (email it to yourself, Google Drive, USB,
   whatever's easiest) and tap it to install. You'll need to allow "install unknown apps"
   for whichever app you used to open it — Android will prompt you automatically.

This produces an unsigned **debug** build, which is completely fine for installing on
your own phone and testing against the real Supabase backend. It's just not the format
you'd submit to the Play Store (that needs a signed release build, a separate step).

If a step in the Actions log fails, it's almost always the `supabase-kt` version-drift
issue mentioned above — paste me the error from the Actions log and I'll fix the code
directly.

### Alternative: Codemagic
If GitHub feels like too much, https://codemagic.io has a free tier that builds Android
apps straight from a repo with a UI instead of a config file — same underlying idea, just
point it at the repo above once it exists.


```
1. Open the YumAndroid/ folder in Android Studio (Koala or newer).
2. Let it sync Gradle (needs internet the first time, for dependencies).
3. Run on an emulator or device — minSdk 26 (Android 8.0+).
```

No `.env` file needed — the Supabase URL and anon (public) key are already wired into
`app/build.gradle.kts` via `buildConfigField`, exactly as provided in the project spec.
The anon key is safe to ship in a client; Postgres RLS is what actually protects the data.
