# YUM Clothing — Full Project Spec (for handoff to another AI)

This document describes the **YUM clothing store** project end-to-end so another AI can build an alternative frontend (mobile app, second site, etc.) against the **same existing backend database**. Do NOT recreate the database — connect to it as-is.

---

## 1. Product / Business overview

- E-commerce site selling women's clothing (kaftans, farshi salwar kameez, party wear, dresses, kurta sets).
- Currency: **QAR** (Qatari Riyal). All prices stored as QAR.
- Catalog was migrated from Shopify + Silayipret.com (PKR converted at 78 PKR / 1 QAR).
- Checkout is manual (Cash on Delivery / WhatsApp confirmation) — no online payment gateway wired.
- Current live URLs:
  - Preview: `https://id-preview--69f67947-a0ef-4f18-8109-b4310fee1c67.lovable.app`
  - Production: `https://yum-clothing-store.lovable.app`

---

## 2. Backend / Database

**Backend platform:** Supabase (Postgres 14 + PostgREST Data API + Supabase Auth + Supabase Storage). Managed via Lovable Cloud, but from the client side it is a **standard Supabase project** — any Supabase SDK works.

### 2.1 Connection credentials (public, safe to embed in client apps)

```
SUPABASE_URL           = https://c--69f67947-a0ef-4f18-8109-b4310fee1c67-prod.lovable.cloud
SUPABASE_PROJECT_ID    = gqthazqkzhgcmupjihqo
SUPABASE_ANON_KEY (aka PUBLISHABLE_KEY) =
eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6ImdxdGhhenFremhnY211cGppaHFvIiwicm9sZSI6ImFub24iLCJpYXQiOjE3ODMxMTA1MDksImV4cCI6MjA5ODY4NjUwOX0.Cpf2b39YmdLsniAKYmEpKyFp0lLhMHg_FjttUF-eFrU
```

The anon/publishable key is **public** and RLS protects the data. Never ship a service-role key in a client app.

### 2.2 SDK example (JS / React Native)

```ts
import { createClient } from "@supabase/supabase-js";

export const supabase = createClient(SUPABASE_URL, SUPABASE_ANON_KEY, {
  auth: { persistSession: true, autoRefreshToken: true },
});
```

Flutter: `supabase_flutter`. Swift: `supabase-swift`. Kotlin: `supabase-kt`. Any HTTP client can call the PostgREST REST API directly at `${SUPABASE_URL}/rest/v1/<table>` with headers `apikey: <ANON_KEY>` and `Authorization: Bearer <ANON_KEY or user JWT>`.

---

## 3. Database schema (public schema)

All tables live in the `public` schema. RLS is ENABLED on every table. Standard timestamps: `created_at timestamptz default now()`, some have `updated_at` maintained by a trigger.

### 3.1 `brands`
| column      | type        | notes                    |
|-------------|-------------|--------------------------|
| id          | uuid PK     | default gen_random_uuid()|
| slug        | text UNIQUE |                          |
| name        | text        |                          |
| description | text        | nullable                 |
| image_url   | text        | nullable                 |
| sort_order  | int         | default 0                |
| created_at  | timestamptz |                          |

Current rows: `yum` (single brand).

### 3.2 `collections`
| column      | type                     | notes                                    |
|-------------|--------------------------|------------------------------------------|
| id          | uuid PK                  |                                          |
| brand_id    | uuid → brands.id         | nullable                                 |
| slug        | text UNIQUE              |                                          |
| title       | text                     |                                          |
| description | text                     | nullable                                 |
| image_url   | text                     | nullable                                 |
| sort_order  | int                      |                                          |
| created_at  | timestamptz              |                                          |

Current collections (slug — title):
- `kaftans` — Kaftans
- `farshi-salwar-kameez` — Farshi
- `party-wears` — Party Wear
- `dresses` — Dresses
- `kurta-sets` — Kurta Sets

### 3.3 `products` (150 rows)
| column           | type                  | notes                                             |
|------------------|-----------------------|---------------------------------------------------|
| id               | uuid PK               |                                                   |
| collection_id    | uuid → collections.id | nullable, ON DELETE SET NULL                      |
| slug             | text UNIQUE           |                                                   |
| title            | text                  |                                                   |
| description      | text                  | nullable, may contain HTML                        |
| fabric           | text                  | nullable (e.g. "Lawn", "Silk", "Cotton")          |
| images           | jsonb (array of strings) | array of absolute image URLs; default `[]`     |
| price            | numeric               | in QAR                                            |
| compare_at_price | numeric               | nullable, original/strike-through price           |
| currency         | text                  | default `'QAR'`                                   |
| is_published     | boolean               | default true — **only `true` rows are public**    |
| created_at       | timestamptz           |                                                   |
| updated_at       | timestamptz           | auto-updated by trigger `set_updated_at`          |

### 3.4 `product_variants` (562 rows)
| column      | type                 | notes                                          |
|-------------|----------------------|------------------------------------------------|
| id          | uuid PK              |                                                |
| product_id  | uuid → products.id   | ON DELETE CASCADE                              |
| name        | text                 | e.g. "Lawn", "M", "Small / Red"                |
| size        | text                 | nullable                                       |
| color       | text                 | nullable                                       |
| price       | numeric              | nullable → falls back to `products.price`      |
| stock       | int                  | default 0                                      |
| sort_order  | int                  |                                                |
| created_at  | timestamptz          |                                                |

### 3.5 `product_videos`
| column            | type               | notes                            |
|-------------------|--------------------|----------------------------------|
| id                | uuid PK            |                                  |
| product_id        | uuid → products.id | CASCADE                          |
| video_url         | text               | desktop / default                |
| video_url_mobile  | text               | nullable                         |
| thumbnail_url     | text               | nullable                         |
| sort_order        | int                |                                  |
| created_at        | timestamptz        |                                  |

### 3.6 `orders`
| column          | type        | notes                                       |
|-----------------|-------------|---------------------------------------------|
| id              | uuid PK     |                                             |
| user_id         | uuid        | nullable (guests allowed), references auth.users |
| customer_name   | text        |                                             |
| email           | text        | nullable                                    |
| phone           | text        |                                             |
| whatsapp        | text        | nullable                                    |
| address         | text        |                                             |
| city            | text        |                                             |
| notes           | text        | nullable                                    |
| items           | jsonb       | array of line items — see shape below       |
| subtotal        | numeric     |                                             |
| currency        | text        | default `'QAR'`                             |
| payment_method  | text        | default `'cod'`                             |
| status          | text        | default `'pending'` (pending/confirmed/shipped/delivered/cancelled) |
| created_at      | timestamptz |                                             |

`items` JSON shape used by the site:
```json
[
  {
    "product_id": "uuid",
    "variant_id": "uuid|null",
    "title": "Product title",
    "variant": "M / Red",
    "image": "https://...",
    "price": 180,
    "quantity": 2
  }
]
```

### 3.7 `profiles`
Extends `auth.users`. Row is auto-created by trigger `handle_new_user` on signup.
| column     | type        |
|------------|-------------|
| id         | uuid PK (== auth.users.id) |
| full_name  | text        |
| phone      | text        |
| whatsapp   | text        |
| address    | text        |
| city       | text        |
| created_at | timestamptz |
| updated_at | timestamptz |

### 3.8 `user_roles`
Roles are **NEVER** stored on `profiles` — always here.
| column   | type                     |
|----------|--------------------------|
| id       | uuid PK                  |
| user_id  | uuid → auth.users.id     |
| role     | enum `app_role` (`admin` \| `user`) |
| created_at | timestamptz            |
UNIQUE(user_id, role).

Admin email `yuml.business44@gmail.com` is auto-granted `admin` on signup via trigger `auto_grant_admin`.

### 3.9 Database functions
- `has_role(_user_id uuid, _role app_role) returns boolean` — SECURITY DEFINER, used inside RLS. Call via RPC: `supabase.rpc('has_role', { _user_id, _role: 'admin' })`.
- `handle_new_user()` trigger fn — inserts into `profiles` on new auth user.
- `auto_grant_admin()` trigger fn — grants admin role for hardcoded email.
- `set_updated_at()` trigger fn — maintains `updated_at`.

---

## 4. Row-Level Security (what a client can actually do)

Anon (no login) + authenticated users can:

| table            | SELECT                                | INSERT              | UPDATE / DELETE                 |
|------------------|---------------------------------------|---------------------|---------------------------------|
| brands           | ✅ all rows                            | admins only         | admins only                     |
| collections      | ✅ all rows                            | admins only         | admins only                     |
| products         | ✅ only `is_published = true`          | admins only         | admins only                     |
| product_variants | ✅ all rows                            | admins only         | admins only                     |
| product_videos   | ✅ all rows                            | admins only         | admins only                     |
| orders           | own rows (auth) / admins see all       | **anyone** (guest checkout allowed) | admins only |
| profiles         | own row (auth) / admins see all        | own (via trigger)   | own row only                    |
| user_roles       | own rows / admins see all              | admins only         | admins only                     |

So an app can, with just the anon key: browse catalog, view variants/videos, and POST an order. Everything else needs a logged-in user token.

---

## 5. Storage

Bucket: **`product-images`** — private bucket. Product images referenced from `products.images` are typically **already absolute public URLs** (originating from Shopify / Silayipret CDNs), so no signed URL is required to display them. If new uploads go to this bucket, they must be uploaded server-side or made public.

---

## 6. Auth

Standard Supabase Auth. Providers enabled:
- **Email + password** (no email confirmation required in current config — check before enabling in prod).
- **Google OAuth** (used via Lovable's broker on web; on mobile use native Google Sign-In → exchange with `supabase.auth.signInWithIdToken({ provider: 'google', token })`).

Sign-up flow: on new user, `handle_new_user()` creates a `profiles` row; `auto_grant_admin()` may grant admin.

---

## 7. Typical queries the app needs

### List collections
```ts
supabase.from('collections').select('id, slug, title, image_url').order('sort_order');
```

### Products in a collection (with cheapest variant)
```ts
supabase
  .from('products')
  .select('id, slug, title, price, compare_at_price, currency, images, fabric, collection_id, product_variants(id, name, size, color, price, stock)')
  .eq('is_published', true)
  .eq('collection_id', collectionId)
  .order('created_at', { ascending: false });
```

### Single product by slug (with variants + videos)
```ts
supabase
  .from('products')
  .select('*, product_variants(*), product_videos(*)')
  .eq('slug', slug)
  .eq('is_published', true)
  .maybeSingle();
```

### Search
```ts
supabase.from('products').select('*').ilike('title', `%${q}%`).eq('is_published', true);
```

### Place order (guest or logged-in)
```ts
supabase.from('orders').insert({
  customer_name, email, phone, whatsapp, address, city, notes,
  items,               // JSON array (see shape above)
  subtotal,            // number
  currency: 'QAR',
  payment_method: 'cod',
  user_id: session?.user?.id ?? null,
});
```

### Own orders (auth)
```ts
supabase.from('orders').select('*').order('created_at', { ascending: false });
```
(RLS restricts to `user_id = auth.uid()` automatically.)

### Am I admin?
```ts
const { data } = await supabase.rpc('has_role', { _user_id: userId, _role: 'admin' });
```

---

## 8. Cart / checkout conventions (from web app)

- Cart is stored **client-side** (localStorage) — no `carts` table exists. Persist your own on mobile.
- Line item shape mirrors `orders.items` (see §3.6).
- On checkout, single `INSERT INTO orders`. Merchant is notified through WhatsApp / dashboard — no additional webhook.
- Discount label "-35 QAR" on the web is purely presentational (rendered as `price + 35` strike-through). It is **not** stored in DB. Use `compare_at_price` if you want real discounts.
- Formatting: `${amount} QAR` (no decimals for whole numbers is fine).

---

## 9. Web app tech stack (for reference — do NOT replicate if building mobile)

- TanStack Start (React 19 + Vite 7) on Cloudflare Workers.
- Tailwind v4 + shadcn/ui.
- Routes under `src/routes/`: `/`, `/collections/$handle`, `/products/$handle`, `/search`, `/cart`, `/checkout`, `/order-success`, `/auth`, `/account`, `/admin`, `/inspiration`.
- Client at `src/integrations/supabase/client.ts` (publishable key).

For a mobile / other-frontend build, ignore the web code — just talk to the Supabase project directly using the credentials in §2.

---

## 10. Constraints for the other AI

- **Do not run migrations.** The schema is authoritative — read/write via the tables above.
- **Do not use the service-role key** anywhere in client code. Use anon key + user sessions.
- **Prices are numeric in QAR.** No currency conversion needed unless you display another currency.
- **Only `is_published = true` products are visible** without admin login.
- Guest checkout is supported (`orders.user_id` nullable).
- Admin-only writes (products, collections, variants, videos, brands) must be done from an admin-authenticated session, or from a trusted server using the service-role key held on your own backend — never in the client bundle.

---

That's the complete surface area needed to build any client against this backend.
