# `aws-deploy-changes` — pending monorepo sync

Commits originally on **Pavitra’s fork**:

| Item | Value |
|------|--------|
| Remote | `obs` → `https://github.com/nedungadipavitra/online-bidding-system.git` |
| Branch | `aws-deploy-changes` |
| Monorepo | `origin` → `ayush4u-cpu/online-bidding-system-monorepo` |

Use this file to track fork-only work that still needs (or already had) a monorepo sync.

---

## 2026-08-09 — Product image S3 upload wiring

**Status:** Synced to monorepo

### Problem
Add Product never uploaded to S3. The UI base64-encoded the image into `imageUrl` on create. Backend already exposed `POST /products/{id}/image` (multipart → S3), but the form never called it. `apiFetch` also set `Content-Type: application/json` for any body, which breaks `FormData`.

### Files
- `frontend/src/sections/AddProductForm.jsx` — keep `File` + preview; create product, then multipart upload to `/products/{productId}/image`
- `frontend/src/api/client.js` — do not default JSON Content-Type when body is `FormData`
- `backend/product-service/src/main/java/com/onlinebidding/product_service/service/S3Service.java` — sanitize filename, normalize base path, clearer S3 errors

### Commits
| Date | Fork SHA (`obs/aws-deploy-changes`) | Monorepo SHA (`feature/cors-docs-architecture`) | Message |
|------|-------------------------------------|--------------------------------------------------|---------|
| 2026-08-09 | `7a496b0` | _(this commit)_ | Upload product images via multipart S3 endpoint |

### Ops note (already verified on AWS)
- Upload works; `imageUrl` is an S3 HTTPS URL.
- Buyer UI images need public `GetObject` on `obs-product-images/products/*` (bucket policy) or they 403 in the browser.
