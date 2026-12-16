<p align="center">
  <img src="src/main/resources/docs/img/frameworks.jpg" alt="Technology Stack" width="60%">
</p>

# 🏥 DN4 Decision Service

## 📋 Overview

This is the base code for the activity covering the CDSS Topic in HSA, within the MUIT-US (Master's Degree in Telecommunication Engineering, University of Seville). This project implements a **Clinical Decision Support service (CDSS)** that provides recommendations to neurologists based on DN4 (Douleur Neuropathique 4 Questions) questionnaire results. The DN4 is a validated screening tool used to identify neuropathic pain in patients.

Students should focus on technical rather than clinical aspects, specifically regarding: **DMN** as a knowledge representation language, **Kogito** as the DMN engine implementation technology, and **CDS Hooks** as service interface that facilitates integration into healthcare workflows.

The sample analyzes the answers to a DN4 questionnaire and some patient data to generate evidence-based clinical recommendations, including:
- Neuropathic pain diagnosis assessment
- Pain severity classification
- Follow-up guidance

**The service has not been validated by a clinical domain expert, as it is intended solely for technical educational purposes**.

## 🏗️ Architecture

The service is built using:
- **DMN**: Decision modeling standard for clinical rules, for the decision logic (following a knowledge driven or expert system pattern)
- **Kogito 10.2.0 (Apache KIE)**: Business automation framework for DMN (Decision Model and Notation) execution
- **Spring Boot 3.5.16**: Application framework
- **Java 17**: Programming language
- **HAPI FHIR R5 (9.0.1)**: Open-source FHIR implementation library for Java, easing the healthcare data exchange

## 🔗 Standards and Interoperability

The service is designed to comply with healthcare interoperability standards:

- **CDS Hooks**: Specification describing a "hook"-based pattern for the integration of clinical decision support services into healthcare workflows
- **FHIR R5**: Fast Healthcare Interoperability Resources (Release 5) for information representation and semantic interoperability

## 🔄 FHIR Integration

The service includes support for FHIR QuestionnaireResponse resources:

### 🔀 QuestionnaireResponse to DN4 Conversion

The `QuestionnaireResponse2Dn4` class converts FHIR R5 QuestionnaireResponse resources into DN4 data structures for DMN processing.

**Supported linkId mappings:**
- `1.1.1` → burningPain
- `1.1.2` → painfulCold
- `1.1.3` → electricShock
- `1.2.1` → tingling
- `1.2.2` → pinsAndNeedles
- `1.2.3` → numbness
- `1.2.4` → itching
- `2.1.1` → touchHypoesthesia
- `2.1.2` → prickHypoesthesia
- `2.2` → brushingPain

**Example usage:**
```java
QuestionnaireResponse response = // ... fetch from FHIR server
DN4 dn4 = QuestionnaireResponse2Dn4.fromHapi(response);
```

### 🧪 FHIR Test Data

The project includes test data available in the public HAPI FHIR test server:
- Questionnaire: http://hapi.fhir.org/baseR5/Questionnaire/neuropathic-pain-dn4
- QuestionnaireResponse: http://hapi.fhir.org/baseR5/QuestionnaireResponse/response-example-score-7
- Patient: http://hapi.fhir.org/baseR5/Patient/dn4-test-patient

> **Note:** The public HAPI FHIR test server is periodically purged, so these resources may no longer be available. If you cannot find them on the server, you can recreate all three at once with the FHIR transaction Bundle in the [`resources/`](resources/) folder of this repository, [`DN4TransactionBundle.json`](resources/DN4TransactionBundle.json):
>
> ```bash
> curl -X POST -H "Content-Type: application/fhir+json" \
>   --data @resources/DN4TransactionBundle.json \
>   http://hapi.fhir.org/baseR5
> ```
>
> The Bundle creates the resources with `PUT` and fixed ids, so they always get the same ids listed above, and sending it again updates them instead of creating duplicates. The QuestionnaireResponse is linked to the Questionnaire through its canonical URL (`http://hapi.fhir.org/baseR5/Questionnaire/neuropathic-pain-dn4`), which is the same URL the CDS Hooks service looks for, so no code changes are needed after recreating the data.
>
> The same resources are also available as standalone files: [`DN4Questionnaire.json`](resources/DN4Questionnaire.json) and [`DN4QuestionnaireResponseSample.json`](resources/DN4QuestionnaireResponseSample.json).
>
> **Note:** The public HAPI FHIR server does not match the `questionnaire` search parameter against the canonical URL, so the `responseDN4` prefetch query returns no results there. When the service has to fetch the data itself, it searches by `subject` and `status` and checks the `questionnaire` URL in code.

## 📁 Project Structure

```text
📦 dn4-decision-service/
├── 📄 pom.xml                                         # Maven configuration
├── 📄 README.md                                       # Project documentation
├── 📂 .vscode/                                        # VS Code settings
└── 📂 src/
    ├── 📂 main/
    │   ├── 📂 java/
    │   │   └── 📂 us/dit/muit/hsa/neurologicalassessment/  # Main application package
    │   │       ├── ☕ KogitoApplication.java         # Spring Boot main application
    │   │       ├── 📂 conf/
    │   │       │   └── ☕ CorsConfig.java            # CORS configuration
    │   │       ├── 📂 controllers/
    │   │       │   └── ☕ CdsHooksController.java    # 🪝 CDS Hooks API endpoints
    │   │       ├── 📂 entities/
    │   │       │   ├── ☕ DN4.java                    # 📋 DN4 data model
    │   │       │   ├── ☕ NeuropathicAdvice.java     # 💡 Decision output model
    │   │       │   ├── ☕ PatientContext.java        # 👤 Patient context data
    │   │       │   ├── ☕ Dn4DecisionRequest.java    # 📥 Kogito request model
    │   │       │   ├── ☕ Dn4DecisionResponse.java   # 📤 Kogito response model
    │   │       │   ├── ☕ CdsRequest.java             # 🪝 CDS Hooks request
    │   │       │   ├── ☕ CdsResponse.java            # 🪝 CDS Hooks response
    │   │       │   ├── ☕ Card.java                   # 🎴 CDS Hooks card
    │   │       │   ├── ☕ Link.java                   # 🔗 Card link
    │   │       │   └── ☕ Source.java                 # 🏷️ Card source
    │   │       └── 📂 services/
    │   │           ├── ☕ QuestionnaireResponse2Dn4.java     # 🔄 FHIR to DN4 converter
    │   │           ├── ☕ Dn42QuestionnnaireResponse.java    # 🔄 DN4 to FHIR converter
    │   │           ├── ☕ QuestionnaireResponseFactory.java  # 🏭 Test data factory
    │   │           └── ☕ FhirTestUtils.java                 # 🧪 FHIR test utilities
    │   └── 📂 resources/
    │       ├── 📄 application.properties              # ⚙️ Application configuration
    │       ├── 📄 Dn4Decision.dmn                     # 🧠 Main decision model
    │       ├── 📄 datatypes.dmn                       # 📊 Data type definitions
    │       ├── 📄 test.scesim                         # 🧪 Test scenarios (visual)
    │       ├── 📂 docs/
    │       │   └── 📂 img/
    │       │       └── 🖼️ frameworks.jpg              # Technology stack image
    │       └── 📂 META-INF/
    │           ├── 📂 decisionSVG/
    │           │   └── 🖼️ Dn4Decision.svg            # DMN decision diagram
    │           └── 📂 resources/
    │               └── 📄 index.html                  # Web UI (if available)
    └── 📂 test/
        ├── 📂 java/
        │   ├── 📂 testscenario/
        │   │   └── ☕ KogitoScenarioJunitActivatorTest.java  # Scenario test activator
        │   └── 📂 us/dit/muit/hsa/neurologicalassessment/
        │       ├── ☕ Dn4DecisionIntegrationTest.java        # 🧪 Integration tests
        │       └── 📂 services/
        │           ├── ☕ QuestionnaireResponse2Dn4Test.java      # 🧪 FHIR conversion tests
        │           └── ☕ Dn42QuestionnnaireResponseTest.java     # 🧪 Reverse conversion tests
        └── 📂 resources/
            ├── 📄 serviceTest.http   # 🌐 Requests for REST API test (4 HttpBook extension in VS Code)
            └── 📄 test.scesim        # 🧪 DMN test scenarios (Kogito)
```

**Package Organization:**
- 🎯 `us.dit.muit.hsa.neurologicalassessment` - Main application package containing all components
  - Application bootstrap (KogitoApplication)
  - Configuration (conf/)
  - REST controllers (controllers/)
  - Data models and entities (entities/)
  - Business services and utilities (services/)



## 🧠 DMN Decision Model

![DN4 Decision Model](src/main/resources/META-INF/decisionSVG/Dn4Decision.svg)

### 📥 Input Parameters

The service accepts the following input:

**DN4 Questionnaire** (10 binary questions):
- `burningPain`: Burning sensation
- `painfulCold`: Painful cold sensation
- `electricShock`: Electric shock-like pain
- `tingling`: Tingling sensation
- `pinsAndNeedles`: Pins and needles sensation
- `numbness`: Numbness
- `itching`: Itching
- `touchHypoesthesia`: Reduced sensitivity to touch
- `prickHypoesthesia`: Reduced sensitivity to pinprick
- `brushingPain`: Pain triggered by brushing

**Patient Context**:
- `age`: Patient age

### 📤 Output

The service provides:

1. **IsNeuropathic** (boolean): Whether neuropathic pain is likely (score ≥ 4)
2. **ScoreCalc** (number): Total DN4 score (0-10)
3. **NeuropathicAdvice** (object):
   - `isNeuropathic`: Diagnosis confirmation
   - `severity`: Pain severity level (LOW, MODERATE, HIGH)
   - `followUp`: Recommended follow-up action
   - `drugRecommendations`: Suggested medications (future work)
   - `warnings`: Clinical warnings (future work)
   - `consultFunctionalAssessment`: Whether functional assessment is needed (future work)

## 🔌 Kogito API Endpoints

### 🎯 Main Decision Endpoint

**POST** `/Dn4Decision`

**Request Body Example:**
```json
{
  "DN4": {
    "burningPain": true,
    "painfulCold": true,
    "electricShock": true,
    "tingling": true,
    "pinsAndNeedles": true,
    "numbness": true,
    "itching": true,
    "touchHypoesthesia": true,
    "prickHypoesthesia": true,
    "brushingPain": true
  },
  "PatientContext": {
    "age": 78
  }
}
```

**Response Example:**
```json
{
  "IsNeuropathic": true,
  "ScoreCalc": 10,
  "NeuropathicAdvice": {
    "isNeuropathic": true,
    "severity": "HIGH",
    "followUp": "STUDY GROUP",
    "drugRecommendations": [],
    "warnings": [],
    "consultFunctionalAssessment": false
  }
}
```

## 🪝 CDS Hooks API Endpoints

The service implements CDS Hooks specification endpoints for integration with EHR systems.

### 🔍 Discovery Endpoint

**GET** `/cds-services`

Returns the list of available CDS services that can be invoked.

**Response Example:**
```json
{
  "services": [
    {
      "hook": "patient-view",
      "id": "dn4-advice",
      "title": "Neuropathic pain assessment using (DN4)",
      "description": "Assess pain and analyze the risk of neuropathic pain based on symptoms.",
      "prefetch": {
        "patientData", "Patient/{{context.patientId}}",
        "responseDN4": "responseDN4", "QuestionnaireResponse?subject={{context.patientId}}&questionnaire=http://hapi.fhir.org/baseR5/Questionnaire/neuropathic-pain-dn4&status=completed&_sort=-authored&_count=1"
      }
    }
  ]
}
```

### ▶️ Service Execution Endpoint

**POST** `/cds-services/dn4-advice`

Executes the DN4 neuropathic pain assessment service when triggered by the `patient-view` hook.

**Request Body Example:**
```json
{
  "hookInstance": "d1577c69-dfbe-44ad-ba6d-3e05e953b2ea",
  "fhirServer": "http://fhir-server.example.org/baseR5",
  "hook": "patient-view",
  "context": {
    "userId": "Practitioner/example",
    "patientId": "Patient/dn4-test-patient"
  },
   "prefetch": {
    "patientData": {
      "resourceType": "Patient",
      "id": "dn4-test-patient",
      "birthDate": "1974-12-25T14:35:45-05:00" 
    },
    "responseDN4": {
      "resourceType": "Bundle",
      "type": "searchset",
      "total": 1,
      "entry": [
        {
          "resource": {
            "resourceType": "QuestionnaireResponse",
            "id": "response-example-score-7",
            "status": "completed",
            "questionnaire": "http://hapi.fhir.org/baseR5/Questionnaire/neuropathic-pain-dn4",
            "subject": {
              "reference": "Patient/dn4-test-patient"
            },
            "item": [
              {
                "linkId": "1",
                "item": [
                  {
                    "linkId": "1.1",
                    "item": [
                      { "linkId": "1.1.1", "answer": [{ "valueBoolean": true }] },
                      { "linkId": "1.1.2", "answer": [{ "valueBoolean": false }] },
                      { "linkId": "1.1.3", "answer": [{ "valueBoolean": true }] }
                    ]
                  },
                  {
                    "linkId": "1.2",
                    "item": [
                      { "linkId": "1.2.1", "answer": [{ "valueBoolean": true }] },
                      { "linkId": "1.2.2", "answer": [{ "valueBoolean": true }] },
                      { "linkId": "1.2.3", "answer": [{ "valueBoolean": true }] },
                      { "linkId": "1.2.4", "answer": [{ "valueBoolean": false }] }
                    ]
                  }
                ]
              },
              {
                "linkId": "2",
                "item": [
                  {
                    "linkId": "2.1",
                    "item": [
                      { "linkId": "2.1.1", "answer": [{ "valueBoolean": true }] },
                      { "linkId": "2.1.2", "answer": [{ "valueBoolean": false }] }
                    ]
                  },
                  { "linkId": "2.2", "answer": [{ "valueBoolean": true }] }
                ]
              }
            ]
          }
        }
      ]
    }
  }
}
```

**Response Example:**
```json
{
  "cards": [
    {
      "summary": "Neuropathic Pain Detected: true Severity: HIGH",
      "detail": "DN4 score for the patient is 8. Recommendation about follow-up: STUDY GROUP",
      "indicator": "info",
      "source": {
        "label": "Kogito DMN Engine",
        "url": "http://localhost:8080"
      },
      "links": [
        {
          "label": "More information about the dn4 questionnaire",
          "url": "https://www.physiotutors.com/es/questionnaires/dn4-questionnaire-neuropathic-pain/",
          "type": "absolute"
        }
      ]
    }
  ]
}
```

**Card Indicator Levels:**
- `info`: Informational card (current implementation uses this for all severities)

**Note:** The indicator field is currently set to "info" for all cases. Future enhancements will map DN4 severity to appropriate indicator levels (info/warning/critical).

**Note:** The CDS Hooks implementation is currently in development. The service converts FHIR QuestionnaireResponse from prefetch data into DN4 format, invokes the Kogito DMN engine, and returns clinical recommendations as CDS Hooks Cards.

## 🚀 Building and Running

### ✅ Prerequisites

- Java 17 or higher
- Maven 3.8+

### 🔨 Build

```bash
mvn clean install
```

### ▶️ Run

```bash
mvn spring-boot:run
```

The service will start on `http://localhost:8080`

### 🧪 Testing

Run all tests:

```bash
mvn test
```

Run specific test:

```bash
mvn test -Dtest=Dn4DecisionIntegrationTest
```

Run FHIR integration tests:

```bash
mvn test -Dtest=QuestionnaireResponse2Dn4Test
```

**Note:** The QuestionnaireResponse2Dn4Test fetches real data from the public HAPI FHIR test server at `http://hapi.fhir.org/baseR5`.

## ⚙️ Configuration

Key configuration properties in `application.properties`:

```properties
server.port=8080
kogito.decisions.validation=IGNORE
```

**Important notes:**
- `kogito.decisions.validation=IGNORE` disables DMN validation at build time, to bypass DMN validation issues
- The decision models use DMN 1.2 format

## 📦 Dependencies

Main dependencies:

- **Spring Boot 3.5.16**: Application framework (Kogito 10.2.0 is built on Spring Boot 3.5, so do not upgrade to Spring Boot 4.x)
- **Kogito 10.2.0**: DMN decision engine (`org.drools:drools-decisions-spring-boot-starter`), with versions aligned through `kogito-spring-boot-bom`
- **HAPI FHIR 9.0.1**: FHIR R5 structures and client (requires Jackson 2.21, which the `pom.xml` enforces over the older version pinned by the Kogito BOM)
- **springdoc-openapi 2.8**: OpenAPI documentation and Swagger UI (`/swagger-ui/index.html`)
- **JUnit Jupiter**: Testing framework
- **Jackson**: JSON serialization
- **SLF4J/Logback**: Logging

## 📊 Clinical Decision Rules

The service implements clinical guidelines for neuropathic pain assessment:

1. **Diagnosis Threshold**: DN4 score ≥ 4 indicates likely neuropathic pain
2. **Severity Classification**:
   - LOW: Score 0-3
   - MODERATE: Score 4-6
   - HIGH: Score 7-10
3. **Age-based Recommendations**

## 🚧 Future Enhancements

- [ ] Full CDS Hooks API implementation with prefetch support
- [ ] Complete FHIR resource mapping (Observation, Condition, MedicationRequest)
- [ ] SMART on FHIR authorization and OAuth2 integration
- [ ] Integration with real EHR systems
- [ ] Extended clinical recommendations database
- [ ] Multi-language support
- [ ] Real-time FHIR server communication in CDS Hooks controller
- [ ] Comprehensive FHIR validation and error handling
- [ ] Support for additional FHIR versions (R4, R4B)

## ⚠️ Known Limitations

- `.scesim` test scenario files are not executable (Kogito 10.2.0 fails to parse `test.scesim`)
- Tests that fetch data from the public HAPI FHIR test server fail if those resources have been purged from it (see [FHIR Test Data](#-fhir-test-data))

## 📚 References

- DN4 Questionnaire: Bouhassira D, et al. Pain 2005
- [CDS Hooks Specification](https://cds-hooks.org/)
- [SMART on FHIR](https://smarthealthit.org/)
- [Kogito Documentation](https://kogito.kie.org/)
- [HAPI FHIR](https://hapifhir.io/)
- [FHIR R5 Specification](https://hl7.org/fhir/R5/)


## Contributing

This project is intended for educational purposes. Please check with the project maintainer for licensing details.

---

**Built with ❤️ for students in HSA, MUIT-US, using Kogito, Spring Boot, DMN, FHIR and CDS-Hooks**
