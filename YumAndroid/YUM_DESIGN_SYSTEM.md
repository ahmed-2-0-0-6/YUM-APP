# YUM — Design System & Visual Vibe Spec

Companion to `YUM_PROJECT_SPEC.md`. This document tells another AI **exactly how the site looks and feels** so it can rebuild the same aesthetic on any platform (web, iOS, Android, Flutter, etc.).

---

## 1. Brand vibe in one paragraph

YUM is a **quiet luxury Eastern-wear boutique**. The mood is **editorial, minimal, feminine, and calm** — think a high-end print catalog: crisp pure-white paper, black serif headlines, tiny uppercase labels, and a single deep **cherry red** accent used sparingly (price tags, sale badges, hover states). Nothing is flashy. Product photography does 90% of the work; the UI just frames it. No gradients on the brand itself (only subtle black gradient overlays on category images to make white text readable). No shadows-as-decoration. No neon. No dark mode.

Reference feel: **Zara / COS / Mango editorial pages + Pakistani couture lookbook** (Sana Safinaz, Élan, Silayipret).

---

## 2. Color palette (exact tokens)

All colors are OKLCH. The site is **light-mode only** — `:root` and `.dark` are defined identically on purpose (dark mode is disabled by design).

| Role | Token | OKLCH | Approx HEX | Usage |
|---|---|---|---|---|
| Background | `--background` | `oklch(1 0 0)` | `#FFFFFF` | Page canvas, header, footer, cards |
| Foreground (text) | `--foreground` | `oklch(0.15 0.01 20)` | `~#211B1A` | All primary text, headlines |
| Primary (dark) | `--primary` | `oklch(0.18 0.01 20)` | `~#2A2320` | "Shop Kaftans" solid CTA, dark buttons |
| Primary FG | `--primary-foreground` | `oklch(1 0 0)` | `#FFFFFF` | Text on dark buttons |
| Secondary / Muted BG | `--secondary` / `--muted` | `oklch(0.97 0.005 20)` | `~#F7F5F4` | Hero bg, image placeholders, hover chips |
| Muted foreground | `--muted-foreground` | `oklch(0.45 0.01 20)` | `~#736C69` | Descriptions, footer links, sublabels |
| **Accent (cherry red)** | `--accent` | `oklch(0.55 0.20 20)` | `~#C1272D` | Prices, "-35 QAR" badge, hover text, cart count, "Festive Edit" eyebrow |
| Accent FG | `--accent-foreground` | `oklch(1 0 0)` | `#FFFFFF` | Text on red badges |
| Border | `--border` | `oklch(0.92 0.003 20)` | `~#EAE7E5` | Hairline dividers, ring around logo, input borders |
| Destructive | same as accent | `oklch(0.55 0.20 20)` | `~#C1272D` | Errors (same cherry red) |
| Ring (focus) | `--ring` | `oklch(0.55 0.20 20)` | `~#C1272D` | Focus outlines |

**Rules:**
- Never use pure black `#000` for text — use `--foreground` (`~#211B1A`, warm near-black).
- The red is **the only chromatic color**. If you introduce another color, you're off-brand.
- Sale badge in `ProductCard`: solid `bg-red-600` box, `-35 QAR` in bold white, top-left of image. Hardcoded as `bg-red-600` because it's a fixed marketing element (same visual as sale stickers in retail).
- Image overlays: `bg-gradient-to-t from-black/70 via-black/20 to-transparent` — used ONLY over category thumbnails so white text is legible.

---

## 3. Typography

Two Google Fonts, loaded via `<link>` in `__root.tsx`:

```
Cormorant Garamond (400/500/600/700)  — headings, "font-serif"
Inter              (400/500/600)      — body / UI, "font-sans" (default)
```

**Type scale & rules:**

| Use | Class | Font | Notes |
|---|---|---|---|
| H1 (hero) | `font-serif text-4xl sm:text-5xl lg:text-6xl leading-tight` | Cormorant | e.g. "Timeless silhouettes, crafted with care." |
| H2 (section) | `font-serif text-3xl` | Cormorant | e.g. "Shop by Category", "All Products" |
| Category card overlay | `font-serif text-lg text-white` | Cormorant | Sits on gradient |
| Eyebrow / kicker | `text-xs uppercase tracking-[0.4em] text-accent` | Inter | Above hero H1, "Festive Edit" |
| Nav links | `text-sm font-medium tracking-wide` | Inter | "Home / Shop / Inspiration / Cart" |
| Section labels (footer, badges) | `text-xs font-medium uppercase tracking-wide` | Inter | Wide tracking |
| Body copy | `text-sm text-muted-foreground` | Inter | Descriptions, help text |
| Price (sale) | `text-base md:text-lg font-bold text-red-600` | Inter | Cherry red, bold |
| Price (original / strike) | `text-xs md:text-sm text-muted-foreground line-through` | Inter | Sits above sale price |
| Product title on card | Centered under image, small | Inter | Minimal |
| "Add to Cart" hover strip | `text-xs font-medium uppercase tracking-widest text-background` | Inter | On dark strip that slides up |

**Tracking**: heavy use of `tracking-wide`, `tracking-widest`, and `tracking-[0.4em]` on uppercase micro-copy. This is a signature move — do not skip it.

---

## 4. Layout & spacing

- Container: `max-w-7xl mx-auto px-4 lg:px-8` — every full-width section.
- Vertical rhythm: sections use `py-14` (mobile) → `py-20` (lg). Grids: `gap-4 md:gap-6/8`.
- Border radius: **very subtle** — global `--radius: 0.25rem` (`rounded` / `rounded-md`). Nothing looks like a pill. Product images use `rounded` (4px). The logo is `rounded-full`.
- Dividers: hairline `border-border` (`~#EAE7E5`). Sections separated by `border-y border-border`, never by shadows.
- No drop shadows on cards. The only shadow is `shadow-xl` on the desktop mega-menu dropdown and `shadow-2xl` on the mobile drawer.
- Header: `sticky top-0 z-40 border-b border-border bg-background/95 backdrop-blur`.
- Grid convention: header uses `grid-cols-[auto_1fr_auto]` → menu button / centered logo / right actions.

**Product image aspect ratio: `aspect-[3/4]` everywhere.** Hero uses `aspect-[4/5]`. Do not deviate — the whole page rhythm depends on portrait 3:4 tiles.

---

## 5. Signature components / patterns

### 5.1 ProductCard
- Portrait 3:4 image with `bg-secondary` placeholder.
- Image scales `1.10` on hover over 700ms (`transition-transform duration-700 group-hover:scale-110`).
- **"-35 QAR" red badge** absolute top-left: `bg-red-600 text-white text-[10px] md:text-xs font-bold uppercase tracking-wide px-2 py-0.5 rounded`.
- **Hidden "Add to Cart" bar** slides up from bottom on hover: `bg-foreground/95 text-background uppercase tracking-widest text-xs`, with `ShoppingBag` icon.
- Title-less card — the price block does the work: strike-through original above, bold cherry-red sale price below, both centered.
- Price formula on display: original = `sale + 35` (marketing illusion — not stored in DB).

### 5.2 Header
- Round logo (44px) with 1px border ring: `h-11 w-11 rounded-full ring-1 ring-border`.
- Logo is absolutely centered on mobile, left-aligned on desktop.
- Desktop nav: centered horizontal, 32px gap, `hover:text-accent` (red).
- **Mega-menu on "Shop"**: full-width bar under header, 220px sidebar of collection names + 4-column preview grid. First tile is the category hero image with black gradient overlay; other 3 tiles are product previews.
- Cart icon shows a **red circular count badge**: `bg-accent text-accent-foreground rounded-full text-[11px]`.
- Search: icon in header → expands to full-width inline strip under header.
- Mobile drawer: 85% width, slides from left, black 50% backdrop.

### 5.3 Hero (homepage)
- Two columns on lg, stacked on mobile. Background: `bg-secondary` (warm off-white).
- Left: red uppercase eyebrow → serif H1 (2 lines with `<br />`) → muted paragraph → two CTAs.
  - Primary CTA: `bg-foreground text-background rounded px-6 py-3 text-sm font-medium tracking-wide hover:opacity-90` — solid near-black.
  - Secondary CTA: `border border-foreground` outline, inverts on hover.
- Right: `aspect-[4/5]` product photo.

### 5.4 USP strip
- 4 cells (2×2 on mobile, 1×4 on desktop) between hero and grid. Centered, tiny text. Wrapped in `border-y border-border`.
- Content: "Curated Edit / WhatsApp Support / Bank Transfer / Qatar & Beyond".

### 5.5 Category grid
- 2 columns mobile / 4 columns desktop. Each tile: `aspect-[3/4]` image + black gradient bottom + serif category name in white.

### 5.6 Footer
- 4 columns: logo + tagline / Shop links / Help / Payment note.
- Tagline: **"Timeless silhouettes, crafted with care."** — reuse verbatim.
- Payment blurb: "Bank transfer via WhatsApp. We'll message you to confirm and share bank details."
- Bottom bar: `© YEAR YUM. All rights reserved.` centered, `text-xs text-muted-foreground`.

### 5.7 Floating Instagram button
- Fixed bottom-right circular button, opens Instagram DM. Style: subtle, not disruptive.

### 5.8 Toasts
- `sonner` at `top-center` with `richColors`. Success = green, error = red — the only place non-brand colors are allowed.

---

## 6. Motion & interaction

Keep it **subtle**. No parallax, no page-transition libraries.

- Image hover zoom: `scale-110` over `700ms`.
- Category hover zoom: `scale-105` over `500ms`.
- Hover text color change: `hover:text-accent` (200ms default).
- Add-to-cart bar: `translate-y-full` → `translate-y-0` on hover (300ms).
- Mega-menu: instant open, 120ms delayed close via `setTimeout` so cursor can travel.
- Skeletons: `animate-pulse` on `bg-secondary` boxes with the same 3:4 aspect as real cards.

---

## 7. Voice / copy

- Warm, understated, never salesy.
- Short sentences. Sentence case for descriptions, Title Case for headings, UPPERCASE for micro-labels ("SHOP", "ACCOUNT", "FESTIVE EDIT").
- Currency shown as `180 QAR` (no decimals for whole numbers). Never `QAR 180` or `$180`.
- Category names: **Kaftans, Farshi, Party Wear, Dresses, Kurta Sets**.
- CTA verbs: "Shop", "Add to Cart", "Sign in", "My orders". Not "Buy now", "Get yours".

---

## 8. Assets

- Logo: circular photograph avatar (`src/assets/logo.jpg`) — always shown in a `rounded-full ring-1 ring-border` frame, never on a colored plate.
- Favicon: `/favicon.ico`.
- OG image: hosted on `storage.googleapis.com` — replace with your own hero for a new client.
- Product imagery originates from Shopify CDN + Silayipret CDN (absolute URLs stored in `products.images` jsonb). Portrait, model-worn, natural light, neutral backgrounds.

---

## 9. Anti-patterns (do NOT do)

- ❌ Dark mode UI. The site is intentionally light-only.
- ❌ Purple/indigo/blue accents. Only cherry red.
- ❌ Rounded-2xl / pill buttons / neumorphism / glassmorphism (backdrop-blur on header is the only glass).
- ❌ Big drop shadows on product cards. Cards float on white with hairline borders only.
- ❌ Sans-serif headlines. Every H1/H2 must be **Cormorant Garamond serif**.
- ❌ Multiple font weights on one line. Keep it clean.
- ❌ Gradients as brand color (only as image overlays for legibility).
- ❌ Emoji in UI copy.
- ❌ Icons other than lucide-react outline style.

---

## 10. Quick "copy-paste" starter tokens for another framework

### CSS variables
```css
:root {
  --background: #ffffff;
  --foreground: #211b1a;
  --primary: #2a2320;
  --primary-foreground: #ffffff;
  --secondary: #f7f5f4;
  --muted: #f7f5f4;
  --muted-foreground: #736c69;
  --accent: #c1272d;     /* cherry red — the ONLY chromatic color */
  --accent-foreground: #ffffff;
  --border: #eae7e5;
  --radius: 0.25rem;

  --font-serif: "Cormorant Garamond", Georgia, serif;
  --font-sans:  "Inter", system-ui, sans-serif;
}
```

### iOS / SwiftUI equivalents
```swift
extension Color {
  static let yumBackground = Color(hex: 0xFFFFFF)
  static let yumForeground = Color(hex: 0x211B1A)
  static let yumMuted      = Color(hex: 0xF7F5F4)
  static let yumMutedFg    = Color(hex: 0x736C69)
  static let yumAccent     = Color(hex: 0xC1272D)   // cherry red
  static let yumBorder     = Color(hex: 0xEAE7E5)
}
// Fonts: register "Cormorant Garamond" & "Inter" .ttf in Info.plist.
```

### Flutter
```dart
class YumColors {
  static const bg        = Color(0xFFFFFFFF);
  static const fg        = Color(0xFF211B1A);
  static const muted     = Color(0xFFF7F5F4);
  static const mutedFg   = Color(0xFF736C69);
  static const accent    = Color(0xFFC1272D); // cherry red
  static const border    = Color(0xFFEAE7E5);
}
// Use GoogleFonts.cormorantGaramond() for headings, GoogleFonts.inter() for body.
```

---

## 11. Screen-by-screen cheat sheet

- **Home**: Hero (secondary bg + serif H1 + 2 CTAs + 4:5 image) → USP strip → Category 4-tile grid → All Products 2/3/4-col grid of ProductCards.
- **Collection page** (`/collections/[slug]`): Title (serif H2) + description + same product grid.
- **Product page** (`/products/[slug]`): Image gallery left, details right (serif title, muted description, sale price in red, variant selector, big dark "Add to cart" button, fabric line, WhatsApp help link).
- **Cart**: Line-item list with thumbnail + qty stepper + red price, subtotal in red, dark "Checkout" button.
- **Checkout**: Form (name, phone, whatsapp, address, city, notes), COD default, single "Place order" dark button → `/order-success`.
- **Order success**: Serif thank-you, order id, "Continue shopping" link.
- **Auth**: Centered card, email/password + Google button, minimal.
- **Account**: Profile fields + list of past orders (status pill in accent color).
- **Admin**: Only for admin role — manage products/collections/orders.

Follow the palette + type + spacing rules above on every screen and it will look like YUM.

---

## 12. Live screenshots (reference)

These are the actual rendered pages of the current site. Match this look pixel-close.

### Desktop
![Home — desktop](./yum-screenshots/home-desktop.png)
![Collection (Kaftans) — desktop](./yum-screenshots/collection-desktop.png)
![Cart — desktop](./yum-screenshots/cart-desktop.png)
![Auth — desktop](./yum-screenshots/auth-desktop.png)
![Inspiration — desktop](./yum-screenshots/inspiration-desktop.png)

### Mobile
![Home — mobile](./yum-screenshots/home-mobile.png)
![Collection — mobile](./yum-screenshots/collection-mobile.png)

Raw PNG files also live in `/yum-screenshots/` next to this document.
