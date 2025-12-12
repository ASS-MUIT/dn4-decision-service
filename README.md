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
- **Kogito 999-SNAPSHOT**: Business automation framework for DMN (Decision Model and Notation) execution
- **Spring Boot 3.2.5**: Application framework
- **Java 17**: Programming language
- **HAPI FHIR R5 (7.6.0)**: Open-source FHIR implementation library for Java, easing the healthcare data exchange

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
- Questionnaire: http://hapi.fhir.org/baseR5/Questionnaire/814324
- QuestionnaireResponse: http://hapi.fhir.org/baseR5/QuestionnaireResponse/824566
- Patient: http://hapi.fhir.org/baseR5/Patient/814238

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
        │   ├── 📂 us/dit/hsa/kogito/dn4ds/
        │   │   └── ☕ Dn4DecisionIntegrationTest.java        # 🧪 Integration tests
        │   └── 📂 us/dit/muit/hsa/neurologicalassessment/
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
        "responseDN4": "responseDN4", "QuestionnaireResponse?subject={{context.patientId}}&questionnaire=http://hapi.fhir.org/baseR5/Questionnaire/814324&status=completed&_sort=-authored&_count=1"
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
    "patientId": "Patient/814238"
  },
   "prefetch": {
    "patientData": {
      "resourceType": "Patient",
      "id": "814238",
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
            "id": "824566",
            "status": "completed",
            "questionnaire": "http://hapi.fhir.org/baseR5/Questionnaire/814324",
            "subject": {
              "reference": "Patient/814238"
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
- `kogito.decisions.validation=IGNORE` is required for Kogito 999-SNAPSHOT to bypass DMN validation issues
- The service uses DMN 1.2 format (required by Kogito 999-SNAPSHOT)

## 📦 Dependencies

Main dependencies:

- **Spring Boot 3.2.5**: Application framework
- **Kogito 999-SNAPSHOT**: DMN decision engine
- **HAPI FHIR 7.6.0**: FHIR R5 structures and client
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

- Kogito 999-SNAPSHOT is a development version and may have stability issues
- DMN 1.3 features are not fully supported (must use DMN 1.2)
- `.scesim` test scenario files are not executable in Kogito 999-SNAPSHOT
- HAPI FHIR client is only included in test scope (not available at runtime)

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
