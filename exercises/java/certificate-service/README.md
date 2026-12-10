# Certificate Service

A Spring Boot application that generates personalized certificates of ownership for books, complete with digital signatures and QR code verification.

## Live Demo

A deployed version of this service is available at:
**https://certificate-service.kousenit.com**

You can try the certificate generation feature directly on the web interface.

## Overview

This service generates professionally designed certificates of ownership for book purchases. Each certificate:

- Is personalized with the purchaser's name
- Includes the book title
- Features an elegant background design
- Is digitally signed with a 4096-bit RSA key
- Includes a QR code for online verification

## Features

- **PDF Generation**: Creates certificates with PDFBox (background image, custom fonts, QR code)
- **Digital Signatures**: Each PDF is cryptographically signed for authenticity
- **Certificate Verification**: QR codes link to a verification page with signature details
- **Certificate Storage**: Maintains copies of all generated certificates
- **Analytics Dashboard**: Comprehensive analytics with charts, metrics, and usage tracking
- **RESTful API**: Simple API for certificate generation and retrieval

## Technologies

- Java 21 (with virtual threads)
- Spring Boot 3.4.4
- Spring Data JPA with Hibernate
- H2 Database (development) / PostgreSQL (production)
- PDFBox 3.0 for PDF manipulation and signing
- BouncyCastle for cryptography
- ZXing for QR code generation
- Thymeleaf templating for the verification page and analytics dashboard
- Bean Validation (`spring-boot-starter-validation`) for request validation
- Testcontainers (PostgreSQL) for the analytics integration test
- Chart.js for analytics visualizations
- jqwik for property-based testing

## Architecture

### High-Level System Architecture

```mermaid
flowchart TB
    subgraph Client["Client Layer"]
        WebUI["Web Browser"]
        API["API Client (curl, etc.)"]
    end

    subgraph Controllers["Controller Layer"]
        HC["HomeController"]
        CC["CertificateController"]
        VC["VerificationController"]
        ADC["AnalyticsDashboardController"]
        AC["AnalyticsController"]
    end

    subgraph Services["Service Layer"]
        PS["PdfService"]
        PBG["PdfBoxGenerator"]
        PSig["PdfSigner"]
        QRG["QrCodeGenerator"]
        CSS["CertificateStorageService"]
        KSP["KeyStoreProvider"]
        AS["AnalyticsService"]
        MAS["MetricsAggregationService"]
        CMS["CertificateMetadataService"]
    end

    subgraph Data["Data Layer"]
        CER["CertificateEventRepository"]
        CMR["CertificateMetadataRepository"]
        AMR["AggregatedMetricsRepository"]
        DB[(Database)]
    end

    subgraph Storage["File Storage"]
        FS["Certificate Files"]
        KS["KeyStore (PKCS#12)"]
    end

    WebUI --> HC & CC & VC & ADC
    API --> CC & AC

    CC --> PS & CSS & AS & CMS
    VC --> AS
    ADC --> AS
    AC --> AS

    PS --> PBG & QRG & PSig
    PSig --> KSP
    KSP --> KS

    CSS --> FS
    AS --> CER & MAS
    CMS --> CMR
    MAS --> AMR

    CER & CMR & AMR --> DB
```

### Certificate Generation Flow

```mermaid
sequenceDiagram
    autonumber
    participant C as Client
    participant CC as CertificateController
    participant PS as PdfService
    participant QRG as QrCodeGenerator
    participant PBG as PdfBoxGenerator
    participant PSig as PdfSigner
    participant KSP as KeyStoreProvider
    participant CSS as CertificateStorageService
    participant AS as AnalyticsService
    participant CMS as CertificateMetadataService
    participant DB as Database

    C->>CC: POST /api/certificates
    Note over CC: @Valid CertificateRequest<br/>(400 problem+json on failure)

    CC->>PS: createPdf(request)
    PS->>QRG: generateQrCodeData(name, book, date)
    QRG-->>PS: QR Code PNG bytes

    PS->>PBG: createCertificatePdfWithQrData()
    Note over PBG: Load fonts & background<br/>Draw text & QR code
    PBG-->>PS: Unsigned PDF Path

    PS->>PSig: sign(unsignedPdf)
    PSig->>KSP: keyStore()
    Note over KSP: Load or create<br/>PKCS#12 keystore
    KSP-->>PSig: KeyStore
    Note over PSig: Extract private key<br/>Create CMS signature
    PSig-->>PS: Signed PDF Path
    PS-->>CC: Signed PDF Path

    CC->>CSS: storeCertificate(pdf, request)
    Note over CSS: Generate filename<br/>Copy to storage
    CSS-->>CC: Stored Path

    par Async Operations
        CC--)AS: trackCertificateGenerated()
        AS--)DB: Save CertificateEvent
    and
        CC--)CMS: saveCertificateMetadata()
        CMS--)DB: Save CertificateMetadata
    end

    CC-->>C: 200 OK + PDF binary
```

### Package Structure

```mermaid
classDiagram
    namespace controller {
        class CertificateController {
            +create(CertificateRequest) ResponseEntity
            +getAvailableBooks() Map
            +listStoredCertificates() Map
            +downloadStoredCertificate(filename) ResponseEntity
            +getSignatureInfo() Map
        }
        class VerificationController {
            +verify(name, book, date, id) String
        }
        class HomeController {
            +home() String
        }
    }

    namespace service {
        class PdfService {
            +createPdf(CertificateRequest) Path
        }
        class PdfBoxGenerator {
            +createCertificatePdfWithQrData() Path
        }
        class PdfSigner {
            +sign(Path) Path
        }
        class QrCodeGenerator {
            +generateQrCodeData() byte[]
        }
        class CertificateStorageService {
            +storeCertificate(Path, Request) Path
            +listCertificates() List
        }
        class KeyStoreProvider {
            +keyStore() KeyStore
        }
    }

    namespace model {
        class CertificateRequest {
            <<record>>
            +purchaserName: String
            +bookTitle: String
            +purchaserEmail: Optional~String~
        }
    }

    CertificateController --> PdfService
    CertificateController --> CertificateStorageService
    PdfService --> PdfBoxGenerator
    PdfService --> QrCodeGenerator
    PdfService --> PdfSigner
    PdfSigner --> KeyStoreProvider
    CertificateController ..> CertificateRequest
```

### Analytics Subsystem

```mermaid
flowchart LR
    subgraph Events["Event Sources"]
        GEN["Certificate Generated"]
        DL["Certificate Downloaded"]
        VER["Certificate Verified"]
        FAIL["Operation Failed"]
    end

    subgraph Tracking["Async Event Tracking"]
        AS["AnalyticsService"]
        ATI["ApiTrackingInterceptor"]
    end

    subgraph Storage["Persistence"]
        CER["CertificateEventRepository"]
        CMR["CertificateMetadataRepository"]
        AMR["AggregatedMetricsRepository"]
    end

    subgraph Aggregation["Scheduled Aggregation"]
        MAS["MetricsAggregationService"]
        DAILY["Daily (1 AM)"]
        WEEKLY["Weekly (Mon 2 AM)"]
        MONTHLY["Monthly (1st 3 AM)"]
    end

    subgraph Output["Analytics Output"]
        DASH["Web Dashboard<br/>/admin/dashboard"]
        AAPI["REST API<br/>/api/analytics/*"]
    end

    GEN & DL & VER & FAIL --> AS
    ATI --> AS
    AS --> CER & CMR

    MAS --> DAILY & WEEKLY & MONTHLY
    DAILY & WEEKLY & MONTHLY --> AMR

    CER & CMR & AMR --> AS
    AS --> DASH & AAPI
```

### Database Schema

```mermaid
erDiagram
    CERTIFICATE_EVENTS {
        bigint id PK
        varchar event_type "GENERATED|DOWNLOADED|VERIFIED|FAILED"
        varchar certificate_id
        varchar purchaser_name
        varchar purchaser_email
        varchar book_title
        timestamp timestamp
        bigint duration_ms
        varchar ip_address
        varchar user_agent
        text error_message
        varchar endpoint
    }

    CERTIFICATE_METADATA {
        varchar certificate_id PK
        varchar filename
        varchar file_hash "SHA-256"
        bigint file_size
        timestamp created_at
        integer verification_count
        timestamp last_verified_at
    }

    AGGREGATED_METRICS {
        bigint id PK
        varchar metric_name
        varchar metric_key
        varchar time_frame "daily|weekly|monthly"
        double metric_value
        timestamp timestamp
        timestamp calculated_at
    }

    CERTIFICATE_EVENTS ||--o| CERTIFICATE_METADATA : "certificate_id"
```

### Request/Response Flow

```mermaid
flowchart LR
    subgraph Request
        REQ["POST /api/certificates"]
        BODY["{\n  purchaserName: 'Ada Lovelace',\n  bookTitle: 'Modern Java Recipes',\n  purchaserEmail: 'ada@example.com'\n}"]
    end

    subgraph Validation
        V1["purchaserName: required, max 100, no control chars"]
        V2["bookTitle: required, must be an allowed title"]
        V3["purchaserEmail (optional): valid email, max 254"]
    end

    subgraph Processing
        PDF["Generate PDF"]
        SIGN["Sign PDF"]
        STORE["Store Certificate"]
        TRACK["Track Event (async)"]
    end

    subgraph Response
        RES["200 OK"]
        HEADERS["Content-Type: application/pdf\nContent-Disposition: inline; filename=certificate.pdf\nX-Certificate-Id, X-Certificate-Status"]
        BINARY["PDF Binary"]
    end

    REQ --> BODY
    BODY --> V1 & V2 & V3
    V1 & V2 & V3 --> PDF --> SIGN --> STORE
    STORE --> TRACK
    STORE --> RES --> HEADERS --> BINARY
```

## API Endpoints

### Create a Certificate

```
POST /api/certificates
```

Request body:
```json
{
  "purchaserName": "Ada Lovelace",
  "bookTitle": "Modern Java Recipes",
  "purchaserEmail": "ada@example.com"
}
```

Fields:

| Field | Required | Rules |
|-------|----------|-------|
| `purchaserName` | yes | not blank, at most 100 characters, no control characters |
| `bookTitle` | yes | not blank, must be one of the titles returned by `GET /api/certificates/books` |
| `purchaserEmail` | no | valid email format, at most 254 characters |

Allowed book titles (`BookTitleValidator`): Gradle Recipes for Android, Help Your Boss Help You, Kotlin Cookbook, Making Java Groovy, Mockito Made Clear, Modern Java Recipes.

Response (200): the signed PDF (`application/pdf`, `Content-Disposition: inline; filename="certificate.pdf"`) with `X-Certificate-Id` and `X-Certificate-Status` headers.

Invalid input returns `400` with `Content-Type: application/problem+json`, a `title` of "Validation Error", and an `errors` map of field name to message:

```json
{
  "type": "https://api.certificate-service.com/errors/validation",
  "title": "Validation Error",
  "status": 400,
  "detail": "Validation failed",
  "errors": {
    "bookTitle": "Invalid book title",
    "purchaserName": "Purchaser name is required"
  }
}
```

See `requests.http` for example invalid requests.

### Available Book Titles

```
GET /api/certificates/books
```

Returns `{"availableBooks": [...]}` with the book titles accepted by certificate generation.

### List Stored Certificates

```
GET /api/certificates/stored
```

Returns the storage path, a count, and each stored certificate's filename, size and last-modified time.

### Retrieve a Stored Certificate

```
GET /api/certificates/stored/{filename}
```

Returns a specific stored certificate by filename (404 if not found).

### Signature Information

```
GET /api/certificates/signature-info
```

Returns a JSON description of the signing certificate (self-signed X.509, SHA512withRSA, 4096 bits).

### Certificate Verification

```
GET /verify-certificate?name=...&book=...&date=...&id=...
```

Displays certificate verification information and instructions for validating the digital signature. All query parameters are optional; the QR code links here. If `id` is supplied, a verification event is recorded.

### Analytics Dashboard

```
GET /admin/dashboard
```

Web interface showing comprehensive analytics including:
- Certificate generation metrics and trends
- Book popularity statistics
- Performance metrics and response times
- Recent activity logs

### Analytics API

```
GET /api/analytics/dashboard    # Complete dashboard data
GET /api/analytics/summary      # Summary statistics
GET /api/analytics/trends       # Daily trend data
GET /api/analytics/books        # Book popularity data
GET /api/analytics/performance  # Performance metrics
```

Returns JSON data for programmatic access to analytics.

## Running Locally

### Prerequisites

- Java 21 or higher
- Gradle is provided by the included wrapper (`./gradlew`, currently Gradle 9.2.0)

### Database Configuration

The application uses H2 in-memory database for local development and PostgreSQL for production:

- **Development**: Automatic H2 in-memory setup with console at `/h2-console` (enabled in `application.yaml`, disabled in the `production` profile)
- **Production**: Set `DATABASE_URL` (a JDBC URL), `DATABASE_USERNAME` and `DATABASE_PASSWORD` for PostgreSQL; `HIBERNATE_DDL_AUTO` controls the Hibernate DDL mode (default `update`)

### Steps

1. Clone the repository
   ```bash
   git clone https://github.com/yourusername/certificate-service.git
   cd certificate-service
   ```

2. Build the application
   ```bash
   ./gradlew build
   ```

3. Run the application
   ```bash
   ./gradlew bootRun
   ```

### Configuration

Environment variables read by `application.yaml`:

| Variable | Purpose | Default |
|----------|---------|---------|
| `SERVER_URL` | `server.url`, base for verification links | a Heroku URL |
| `CERTIFICATE_VERIFICATION_BASE_URL` | QR code link base | `${server.url}` |
| `CERTIFICATE_KEYSTORE` | PKCS#12 signing keystore path | `~/.cert_keystore.p12` |
| `CERTIFICATE_STORAGE_PATH` | where certificates are stored | `~/certificate-service/certificates` |
| `DATABASE_URL`, `DATABASE_USERNAME`, `DATABASE_PASSWORD` | datasource | in-memory H2, `sa`, empty |
| `HIBERNATE_DDL_AUTO` | Hibernate DDL mode | `update` |

The service relies on the `certificate.verification.base-url` property to generate absolute QR code links. By default it inherits the `server.url` setting, but you can override it in one of two ways:
1. Set the environment variable (dots become underscores):
   ```bash
   export CERTIFICATE_VERIFICATION_BASE_URL=https://yourdomain.com
   ```
2. Override in `src/main/resources/application.yaml`:
   ```yaml
   certificate:
     verification:
       base-url: https://yourdomain.com
   ```

### Testing

This project uses both traditional unit tests and property-based testing:

1. Run all tests
   ```bash
   ./gradlew test
   ```

2. Run specific property-based tests
   ```bash
   ./gradlew test --tests "com.kousen.cert.service.QrCodeGeneratorPropertyTest"
   ```
3. Run integration (end-to-end) tests
   ```bash
   ./gradlew test --tests "*IntegrationTest"
   ```

**Note:** `AnalyticsIntegrationTest` uses Testcontainers (a `postgres:15-alpine` container), so Docker must be running to execute it. The `*IntegrationTest` filter above includes it.

Property-based testing systematically tests properties of the application with many random inputs, helping to discover edge cases that traditional unit tests might miss.

### Trying it out

4. Generate a certificate (example using curl)
   ```bash
   curl -X POST http://localhost:8080/api/certificates \
        -H "Content-Type: application/json" \
        -d '{"purchaserName":"Ada Lovelace","bookTitle":"Modern Java Recipes"}' \
        -o ada.pdf
   ```

5. Open the generated PDF
   ```bash
   open ada.pdf
   ```

6. View analytics dashboard
   ```
   http://localhost:8080/admin/dashboard
   ```

## Deployment

### Heroku Deployment

The application is configured for easy Heroku deployment with PostgreSQL:

1. **Add PostgreSQL**: `heroku addons:create heroku-postgresql:essential-0`
2. **Set Environment Variables**:
   ```bash
   heroku config:set SPRING_PROFILES_ACTIVE=production
   heroku config:set HIBERNATE_DDL_AUTO=validate
   ```
3. **Deploy**: Standard git push to Heroku

Heroku supplies `DATABASE_URL` as a `postgres://` URL, but the application expects a JDBC URL (`jdbc:postgresql://...`). Set `DATABASE_URL`, `DATABASE_USERNAME` and `DATABASE_PASSWORD` explicitly (for example with `heroku config:set`) to switch from H2 to persistent storage.

## Notes on Digital Signatures

The certificates are signed with a self-signed certificate, which means that Adobe Reader and other PDF readers may display warnings about the signature's validity. This is normal and doesn't affect the integrity of the signature itself. The verification page accessible via the QR code explains how to interpret these warnings.

## Font and Image Assets

Place your custom assets under `src/main/resources`:

```
fonts/CinzelDecorative-Regular.ttf
fonts/GreatVibes-Regular.ttf
images/certificate-bg.png
```

## License

This project is licensed under the MIT License - see the LICENSE file for details.

## Author

Ken Kousen - Tales from the Jar Side