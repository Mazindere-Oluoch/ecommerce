# Product Images with Neon Object Storage (Spring Boot + Angular)

Reference notes for how product images are stored in this project: a **private Neon bucket**, **presigned URLs**, and **only the object key in Postgres**.

Stack: Spring Boot 3.2.2, Java 17, AWS SDK for Java v2 (`s3` 2.56.0), Angular + Angular Material, Neon Postgres + Neon Object Storage.

> Sections marked **(hardening)** were added after the first working version (server-side size and type enforcement). Test them yourself with the checklist in section 8 before relying on them.

---

## 1. How it works

```
Angular                         Spring Boot API                  Neon bucket (private)
  |  1. POST /products/image-upload-url  |                               |
  |     { contentType, size } ---------->| validate type + size          |
  |                                      | generate key products/<uuid>.ext
  |                                      | presign PUT (valid 5 min)     |
  |<---- { objectKey, uploadUrl } -------|                               |
  |                                                                      |
  |  2. PUT file to uploadUrl  (straight to Neon, API not involved) ---->|
  |                                                                      |
  |  3. POST/PUT /products { ..., productImgKey }                        |
  |                                      | HEAD key: exists? size? type? |
  |                                      | save ONLY the key in DB       |
  |                                                                      |
  |  4. GET /products                    | key -> presigned GET URL (15 min)
  |<---- { productImgKey, productImgUrl }|                               |
  |  <img [src]="productImgUrl"> ----------------------------------------->
```

Rules this design follows:

1. The bucket is **private**. Nobody can read a file without a signed URL.
2. The DB stores the **object key** (`products/abc.jpg`), never a full URL. URLs expire; keys don't.
3. The **server generates the key**. The client never chooses a path.
4. Signed URLs are **temporary** (5 min to upload, 15 min to read). Presigning is a local calculation (no network call), so signing 10 products in a list costs nothing extra.
5. The file goes **browser -> Neon directly**. Your API never handles the bytes.

---

## 2. Neon setup

### 2.1 Region check

Object Storage only works on projects in these regions:

| Region id | Location |
|---|---|
| `aws-us-east-2` | Ohio |
| `aws-us-east-1` | N. Virginia |
| `aws-eu-central-1` | Frankfurt (this project uses this one) |
| `aws-ap-southeast-1` | Singapore |

Check in the Neon console (project dashboard) or with `neon status`. If the project is in another region you must create a new project in a supported one.

### 2.2 Install, login, link

Run in the Spring Boot project folder (where `pom.xml` is). Needs Node.js.

```bash
node -v
npm install -g neon@latest
neon --version
neon login                                # opens browser, sign in
neon init --services object-storage       # pick the project + branch to link
```

`neon init` creates:
- `.neon`: which project and branch this folder is linked to
- `neon.ts`: the config file (it does not touch your Java code)

Agent setup can be skipped when asked.

### 2.3 `neon.ts`

```ts
import { defineConfig } from "@neon/config/v1";

export default defineConfig({
  auth: false,
  buckets: {
    // "private" is the default; "public_read" allows anonymous reads
    "product-images": { access: "private" },
  },
  branch: (branch) => {
    if (branch.isDefault) return {};
    if (!branch.exists) return { ttl: "7d" };
    return {};
  },
});
```

- Use a **hyphen** in the bucket name, not an underscore (S3-style names usually reject underscores).
- Set the name **before the first deploy**. Renaming later would probably create a second bucket.

### 2.4 Deploy and pull env

```bash
neon config plan     # dry run: shows what will change, changes nothing
neon deploy          # creates the bucket
neon status          # confirm: product-images, private
neon env pull        # writes .env.local with endpoint + keys
```

The bucket is created on the **linked branch** (dev here). Production does not get it until you deploy there.

### 2.5 What `.env.local` contains

| Variable | Used for |
|---|---|
| `AWS_ENDPOINT_URL_S3` | Storage endpoint (S3-compatible) |
| `AWS_REGION` | e.g. `eu-central-1` |
| `AWS_ACCESS_KEY_ID` | Storage credential |
| `AWS_SECRET_ACCESS_KEY` | Storage credential |
| `DATABASE_URL`, `DATABASE_URL_UNPOOLED` | Postgres. Not in JDBC format, so Spring doesn't use them directly. |

### 2.6 Keep secrets out of git

Add to `.gitignore` **before** your first `git add`:

```
.env.local
.env
application-local.properties
```

- Git only ignores files it is not already tracking. If a secret was committed, `git rm --cached <file>` stops tracking it, but it stays in history, so **rotate the keys**.
- Do **not** ignore `application.properties`. Keep it tracked, with `${PLACEHOLDERS}` only, never real secrets.
- Run `git status` before every push.

---

## 3. Backend (Spring Boot)

### 3.1 `pom.xml`

```xml
<dependency>
    <groupId>software.amazon.awssdk</groupId>
    <artifactId>s3</artifactId>
    <version>2.56.0</version>
    <exclusions>
        <exclusion>
            <groupId>software.amazon.awssdk</groupId>
            <artifactId>apache5-client</artifactId>
        </exclusion>
    </exclusions>
</dependency>
<dependency>
    <groupId>software.amazon.awssdk</groupId>
    <artifactId>url-connection-client</artifactId>
    <version>2.56.0</version>
</dependency>
```

**Why the exclusion?** By default the SDK uses `apache5-client`, which needs `httpclient5` 5.4+. Spring Boot 3.2.2 pins `httpclient5` to 5.2.3 in its dependency management, so the SDK crashes with `NoClassDefFoundError: org/apache/hc/client5/http/ssl/TlsSocketStrategy`. We drop the Apache client and use the lightweight URL-connection client instead. (Overriding `<httpclient5.version>` is the other fix; it also needs a matching `httpcore5`.)

Check what is on the classpath:

```bash
mvn dependency:tree "-Dincludes=org.apache.httpcomponents.client5,org.apache.httpcomponents.core5,software.amazon.awssdk"
```

### 3.2 `application.properties`

```properties
storage.endpoint=${AWS_ENDPOINT_URL_S3}
storage.region=${AWS_REGION}
storage.bucket=product-images
storage.access-key=${AWS_ACCESS_KEY_ID}
storage.secret-key=${AWS_SECRET_ACCESS_KEY}
storage.upload-url-ttl=PT5M
storage.read-url-ttl=PT15M
storage.max-image-bytes=2097152
```

`storage.max-image-bytes` is the 2 MB server-side limit **(hardening)**.

The real values come from environment variables. In IntelliJ: Run -> Edit Configurations -> your Spring Boot app -> Environment variables:

```
AWS_ACCESS_KEY_ID=...;AWS_SECRET_ACCESS_KEY=...;AWS_ENDPOINT_URL_S3=...;AWS_REGION=eu-central-1
```

Spring Boot does **not** read `.env.local` by itself.

### 3.3 `StorageProperties`

```java
@ConfigurationProperties(prefix = "storage")
public record StorageProperties(String endpoint,
                                String region,
                                String bucket,
                                String accessKey,
                                String secretKey,
                                Duration uploadUrlTtl,
                                Duration readUrlTtl,
                                long maxImageBytes) {
}
```

### 3.4 `StorageConfig`

```java
@Configuration
@EnableConfigurationProperties(StorageProperties.class)
public class StorageConfig {

    private StaticCredentialsProvider creds(StorageProperties p) {
        return StaticCredentialsProvider.create(
                AwsBasicCredentials.create(p.accessKey(), p.secretKey()));
    }

    @Bean
    S3Presigner s3Presigner(StorageProperties p) {
        return S3Presigner.builder()
                .endpointOverride(URI.create(p.endpoint()))
                .region(Region.of(p.region()))
                .credentialsProvider(creds(p))
                .serviceConfiguration(S3Configuration.builder().pathStyleAccessEnabled(true).build())
                .build();
    }

    @Bean
    S3Client s3Client(StorageProperties p) {
        return S3Client.builder()
                .endpointOverride(URI.create(p.endpoint()))
                .region(Region.of(p.region()))
                .credentialsProvider(creds(p))
                .forcePathStyle(true)
                .httpClientBuilder(UrlConnectionHttpClient.builder())   // see 3.1
                .build();
    }
}
```

- `endpointOverride` points the AWS SDK at Neon instead of AWS.
- `forcePathStyle(true)`: bucket in the URL path instead of the hostname. If you ever get signature or host errors, this is the first thing to review.
- `S3Presigner` only signs locally. `S3Client` makes real HTTP calls (HEAD/DELETE).

### 3.5 `ImageStorageService` (final version, with hardening)

```java
@Service
@RequiredArgsConstructor
public class ImageStorageService {

    // Map.of is immutable and limited to 10 pairs (use Map.ofEntries for more)
    private static final Map<String, String> TYPES = Map.of(
            "image/jpeg", "jpg",
            "image/png", "png",
            "image/webp", "webp");

    private final S3Presigner presigner;
    private final S3Client s3;
    private final StorageProperties props;

    /** Step 1: signed PUT URL. The server picks the key, type and size are checked here. */
    public UploadUrlResponse createUploadUrl(String contentType, long size) {
        String ext = TYPES.get(contentType);
        if (ext == null) throw new IllegalArgumentException("Unsupported image type");
        if (size <= 0 || size > props.maxImageBytes())
            throw new IllegalArgumentException("Image too large");           // (hardening)

        String key = "products/" + UUID.randomUUID() + "." + ext;

        PutObjectRequest put = PutObjectRequest.builder()
                .bucket(props.bucket())
                .key(key)
                .contentType(contentType)
                .contentLength(size)               // signed: upload must be exactly this size (hardening)
                .build();

        String url = presigner.presignPutObject(r -> r
                .signatureDuration(props.uploadUrlTtl())
                .putObjectRequest(put)).url().toString();

        return new UploadUrlResponse(key, url);
    }

    /** Temporary read link for a stored key. Null-safe. */
    public String readUrl(String key) {
        if (key == null) return null;
        GetObjectRequest get = GetObjectRequest.builder().bucket(props.bucket()).key(key).build();
        return presigner.presignGetObject(r -> r
                .signatureDuration(props.readUrlTtl())
                .getObjectRequest(get)).url().toString();
    }

    /**
     * Backstop before saving a key to the DB: the object must exist, be an allowed
     * type and within the size limit. Bad objects are deleted. (hardening)
     */
    public boolean isValidUpload(String key) {
        try {
            HeadObjectResponse head = s3.headObject(b -> b.bucket(props.bucket()).key(key));
            if (head.contentLength() > props.maxImageBytes() || !TYPES.containsKey(head.contentType())) {
                delete(key);
                return false;
            }
            return true;
        } catch (NoSuchKeyException e) {
            return false;
        }
    }

    public void delete(String key) {
        if (key != null) s3.deleteObject(b -> b.bucket(props.bucket()).key(key));
    }
}
```

### 3.6 DTOs and endpoint

```java
public record UploadUrlRequest(@NotBlank String contentType,
                               @Positive long size) {}        // size added (hardening)

public record UploadUrlResponse(String objectKey, String uploadUrl) {}
```

In `ProductController`:

```java
private final ImageStorageService imageStorage;

@PostMapping("/image-upload-url")
public ResponseEntity<UploadUrlResponse> uploadUrl(@Valid @RequestBody UploadUrlRequest req) {
    return ResponseEntity.ok(imageStorage.createUploadUrl(req.contentType(), req.size()));
}
```

Also in the same controller, `@Valid` belongs on the **request body** for edit. On the `@PathVariable` it does nothing:

```java
@PutMapping("/{id}")
public ResponseEntity<ProductDTO> editProduct(
        @PathVariable Long id,
        @Valid @RequestBody ProductDTO productDTO) { ... }
```

`IllegalArgumentException` becomes a 500 unless your global exception handler maps it. Map it to 400 (or use your own exception type).

### 3.7 Entity, DTO and migration

```java
@Column(name = "image_key", length = 255)
private String imageKey;
```

```sql
ALTER TABLE products RENAME COLUMN product_img_url TO image_key;
-- Old rows hold full URLs, which are not keys. Null them or migrate the files:
-- UPDATE products SET image_key = NULL;
```

`ProductDTO` gets two fields:
- `productImgKey`: input and output (the raw key)
- `productImgUrl`: output only (the temporary signed link, `null` if no image)

### 3.8 `ProductServiceImpl`

Inject `ImageStorageService imageStorageService`.

**toEntity (create)**:

```java
String key = dto.productImgKey();
if (key != null && (!key.startsWith("products/") || !imageStorageService.isValidUpload(key)))
    throw new ResourceNotFoundException("Image not uploaded");
product.setImageKey(key);
```

**toDTO**:

```java
.productImgKey(product.getImageKey())
.productImgUrl(imageStorageService.readUrl(product.getImageKey()))
```

**editProduct** (`@Override @Transactional`). `null` key means "keep the current image":

```java
String oldKey = product.getImageKey();
String newKey = productDto.productImgKey();

if (newKey != null && !newKey.equals(oldKey)) {
    if (!newKey.startsWith("products/") || !imageStorageService.isValidUpload(newKey))
        throw new ResourceNotFoundException("Image not uploaded");
    product.setImageKey(newKey);
    deleteAfterCommit(oldKey);          // remove the replaced image
}
```

> Common bug: reading `product.getImageKey()` instead of `productDto.productImgKey()`. The new key is then never saved.

**deleteProduct**:

```java
Product product = productRepository.findById(productId)
        .orElseThrow(() -> new ResourceNotFoundException("Product does not exist"));
String key = product.getImageKey();
productRepository.delete(product);
deleteAfterCommit(key);
```

**Why `afterCommit`?** If you delete the file immediately and the DB transaction then rolls back, the row still points to a file that no longer exists. `afterCommit` runs the delete only once the DB change is permanent. Only works inside a `@Transactional` method.

```java
private void deleteAfterCommit(String key) {
    if (key == null) return;
    TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
        @Override
        public void afterCommit() {
            try {
                imageStorageService.delete(key);
            } catch (Exception e) {
                log.warn("Failed to delete image {}", key, e);   // DB already committed: don't fail the request
            }
        }
    });
}
```

Imports: `org.springframework.transaction.support.TransactionSynchronization`, `org.springframework.transaction.support.TransactionSynchronizationManager`.

---

## 4. Frontend (Angular)

### 4.1 Models (`admin.model.ts`)

```typescript
export interface Product {
  id: number;
  productName: string;
  price: number;
  description: string;
  productImgKey: string | null;   // raw key
  productImgUrl: string | null;   // signed link, for display only
  category: number;
  quantity: number;
}

export interface ProductRequest {
  productName: string;
  price: number;
  description: string;
  productImgKey: string | null;   // replaces productImgUrl
  category: number;
  quantity: number;
}

export interface UploadUrlResponse {
  objectKey: string;
  uploadUrl: string;
}
```

### 4.2 `ProductService`

```typescript
import { map, switchMap } from 'rxjs/operators';

uploadImage(file: File): Observable<string> {
  return this.http
    .post<UploadUrlResponse>(`${this.PRODUCT_URL}/image-upload-url`, {
      contentType: file.type,
      size: file.size,                       // (hardening) server signs this exact size
    })
    .pipe(
      switchMap((res) =>
        this.http
          .put(res.uploadUrl, file, { headers: { 'Content-Type': file.type } })
          .pipe(map(() => res.objectKey)),
      ),
    );
}
```

The browser sets `Content-Length` itself on the PUT, from the file size.

### 4.3 Auth interceptor

Every HttpClient request passes through the interceptor, including the PUT to Neon. A JWT `Authorization` header sent to the bucket breaks the signature. Attach the token **only for your own API**:

```typescript
const API_URL = 'http://localhost:8083';

export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const token = localStorage.getItem('ecom-token');

  if (token && req.url.startsWith(API_URL)) {
    req = req.clone({ setHeaders: { Authorization: `Bearer ${token}` } });
  }
  return next(req);
};
```

### 4.4 Component

Fields:

```typescript
selectedFile: File | null = null;
previewUrl: string | null = null;
```

- Remove `productImgUrl` from the `fb.group`, `reset` and `patchValue`. The image is no longer a text field, and a native file input can't bind to `formControlName`.
- Reset in `openAddDialog()`: `this.selectedFile = null; this.previewUrl = null;`
- In `openEditDialog(product)`: `this.selectedFile = null; this.previewUrl = product.productImgUrl;`
  (If you skip these resets, the previous file is uploaded again on the next dialog.)

File picker handler. This 2 MB check is **UX only** (see section 5):

```typescript
onFileSelected(event: Event): void {
  const file = (event.target as HTMLInputElement).files?.[0];
  if (!file) return;

  const allowed = ['image/jpeg', 'image/png', 'image/webp'];
  if (!allowed.includes(file.type) || file.size > 2 * 1024 * 1024) {
    this.snackBar.open('Use a JPG, PNG or WEBP under 2MB', 'Close', { duration: 4000 });
    return;
  }
  this.selectedFile = file;
  this.previewUrl = URL.createObjectURL(file);
}
```

Save: upload first, then save the product. If the upload fails, no product is saved:

```typescript
saveProduct(): void {
  if (this.productForm.invalid) {
    this.productForm.markAllAsTouched();
    return;
  }

  const formValue = this.productForm.getRawValue();
  const base = {
    productName: formValue.productName.trim(),
    price: Number(formValue.price),
    description: formValue.description.trim(),
    category: Number(formValue.category),
    quantity: Number(formValue.quantity),
  };

  if (!this.selectedFile) {
    this.submit(base, null);     // no new image: backend keeps the old one on edit
    return;
  }

  this.saving = true;
  this.productService.uploadImage(this.selectedFile).subscribe({
    next: (key) => this.submit(base, key),
    error: () => {
      this.saving = false;
      this.snackBar.open('Image upload failed', 'Close', { duration: 4000 });
    },
  });
}

private submit(base: Omit<ProductRequest, 'productImgKey'>, key: string | null): void {
  const product: ProductRequest = { ...base, productImgKey: key };
  if (this.selectedProduct) this.updateProduct(this.selectedProduct.id, product);
  else this.addProduct(product);
}
```

`addProduct` / `updateProduct` stay unchanged.

### 4.5 Template

The file input **cannot** go inside a `<mat-form-field>`. A native `<input type="file">` is not a Material form-field control, and Angular throws `mat-form-field must contain a MatFormFieldControl`, which blanks the whole dialog. Keep `mat-form-field` for `matInput` / `mat-select` fields only.

```html
<div class="image-upload">
  <label>Product Image (optional)</label>
  <input type="file" accept="image/jpeg,image/png,image/webp" (change)="onFileSelected($event)" />
  <img *ngIf="previewUrl" [src]="previewUrl" alt="Product preview" class="preview-image" />
</div>
```

Table column uses the signed link:

```html
<img *ngIf="product.productImgUrl; else noProductImage"
     [src]="product.productImgUrl" [alt]="product.productName" class="product-thumbnail" />
```

---

## 5. Security: don't trust the client

Anything in the browser can be edited or bypassed (DevTools, Postman, curl). The Angular checks are for **user experience** only. Every rule is enforced again on the server.

| Rule | Angular (UX) | Spring Boot (the real check) |
|---|---|---|
| Allowed types | `accept=` + `allowed.includes()` | `TYPES` whitelist in `createUploadUrl` |
| Max size | `file.size > 2MB` | `size <= maxImageBytes` + **signed `Content-Length`**; `HEAD` check before save, deletes oversized objects |
| Object key | n/a | Server generates `products/<uuid>.<ext>`; saved keys must start with `products/` and exist |
| Who can upload | n/a | Endpoint sits behind your normal JWT auth |
| Who can read | n/a | Bucket is private; links expire in 15 min |

Why the size limit has to be enforced this way: the file goes **browser -> Neon**, so your API never sees the bytes and cannot check them in a controller. The only server-side tools are (a) signing the exact `Content-Length` into the upload URL so Neon rejects any other size, and (b) a `HEAD` check before saving the key.

**Known gaps (not covered):**
- `contentType` is what the client **declares**. It is not sniffed. A user could upload a non-image labelled `image/png`. Stricter option: read the first bytes (magic numbers) after upload.
- **Orphans:** if a user uploads and never saves the product, the file stays in the bucket. A cleanup job or a bucket lifecycle rule would handle this (check whether Neon supports lifecycle rules).
- If an `afterCommit` delete fails, the old file is orphaned (it is logged).

---

## 6. CORS in plain words

**Origin** = scheme + host + port. `http://localhost:4200` (Angular) and `http://localhost:8083` (API) are **different origins**.

By default the **browser** blocks a page from reading responses from another origin, unless that server says it's allowed using headers like `Access-Control-Allow-Origin`.

- For "non-simple" requests (JSON body, `PUT`, `Authorization` header), the browser first sends an `OPTIONS` **preflight**. If the server doesn't approve it, the real request is never sent.
- CORS is enforced **only by browsers**. curl and Postman ignore it. That's why an API can work in Postman but fail in Angular.
- It is not authentication. It does not stop anyone calling your API from a script.

In this project the browser does two cross-origin calls: Angular -> your API, and Angular -> the Neon bucket (the PUT). The bucket upload worked without CORS errors here. Neon's CORS behaviour isn't something this document confirms, so if you ever see a CORS error on the PUT, that is the first thing to check.

`Access-Control-Allow-Origin: *` is fine for local dev but in production allow only your frontend origin. `*` cannot be combined with cookies/credentials. Prefer one global config (with Spring Security: `CorsConfigurationSource` + `http.cors(...)`) over `@CrossOrigin` on each controller.

---

## 7. Troubleshooting (errors hit while building this)

| Symptom | Cause | Fix |
|---|---|---|
| `NoClassDefFoundError: org/apache/hc/client5/http/ssl/TlsSocketStrategy` when creating `s3Client` | Spring Boot 3.2.2 pins `httpclient5` to 5.2.x; SDK 2.56 needs 5.4+ | Exclude `apache5-client`, add `url-connection-client`, set `.httpClientBuilder(UrlConnectionHttpClient.builder())` (3.1, 3.4) |
| Exclusion "did nothing" | Excluded `apache-client`, but module is `apache5-client` | Check `mvn dependency:tree`, exclude the name it shows |
| Add Product modal blank | `<input type="file">` inside `<mat-form-field>` | Move it outside (4.5) |
| New image never saved on edit | Used `product.getImageKey()` instead of `productDto.productImgKey()` | See 3.8 |
| Old image re-uploaded on next dialog | `selectedFile` not reset | Reset in `openAddDialog` / `openEditDialog` |
| PUT to bucket returns 403 / `SignatureDoesNotMatch` | JWT header added by interceptor, or `Content-Type`/size differs from what was signed | Interceptor only for `API_URL`; send same `Content-Type`; signed size must match file size |
| Validation not running on edit | `@Valid` on `@PathVariable` | Put `@Valid` on `@RequestBody` |
| CORS error on the PUT to the bucket | Bucket doesn't allow your origin | Check bucket CORS support; fallback: upload through the API |
| Secrets pushed to GitHub | `.env.local` committed | `.gitignore` first, `git rm --cached`, **rotate keys** |

---

## 8. Test checklist

```bash
# 1. Get a signed upload URL (add your auth header if the endpoint needs it)
curl -X POST http://localhost:8083/api/v1/products/image-upload-url \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <token>" \
  -d '{"contentType":"image/png","size":12345}'

# 2. Upload exactly that many bytes with the same Content-Type: expect 200
curl -X PUT -H "Content-Type: image/png" --data-binary @small.png "<uploadUrl>"
```

Hardening checks (all of these should **fail**):
- Request URL with `"size": 99999999` -> API returns an error (over limit).
- Request URL for `"size": 1000`, then PUT a much larger file to it -> rejected by the bucket (verifies the signed `Content-Length` really works on Neon).
- `"contentType":"application/pdf"` -> rejected by the whitelist.
- Save a product with `productImgKey = "products/does-not-exist.png"` -> "Image not uploaded".
- Save a product with `productImgKey = "../secret"` -> rejected (must start with `products/`).

Happy path:
- Add a product with an image -> thumbnail shows in the table.
- Edit and replace the image -> new thumbnail; old object is deleted from the bucket.
- Edit without picking a file -> image is unchanged.
- Delete the product -> the object is deleted from the bucket.

---

## 9. Before production

- Run `neon deploy` on the **production** branch (the bucket and credentials are per branch).
- Put production env vars in your hosting environment, never in the repo.
- Restrict CORS to your real frontend domain.
- Rotate any key that was ever committed or pasted somewhere public.
- Decide how to clean up orphaned uploads (section 5).