# DN4 Decision Service

## Overview

This project implements a **Clinical Decision Support (CDS) service** that provides recommendations to neurologists based on DN4 (Douleur Neuropathique 4 Questions) questionnaire results. The DN4 is a validated screening tool used to identify neuropathic pain in patients.

The service analyzes patient symptoms and context to generate evidence-based clinical recommendations, including:
- Neuropathic pain diagnosis assessment
- Pain severity classification
- Treatment recommendations
- Follow-up guidance

## Architecture

The service is built using:
- **Kogito**: Business automation framework for DMN (Decision Model and Notation) execution
- **Spring Boot**: Application framework
- **DMN 1.2**: Decision modeling standard for clinical rules
- **Java 17**: Programming language

## Standards and Interoperability

The service is designed to comply with healthcare interoperability standards:

- **CDS Hooks**: Provides a standardized API for integrating clinical decision support into healthcare workflows
- **SMART on FHIR**: Enables seamless integration with Electronic Health Record (EHR) systems using FHIR resources

## Project Structure

```
dn4-decision-service/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── us/dit/hsa/kogito/dn4ds/
│   │   │       ├── KogitoApplication.java      # Main application
│   │   │       └── CorsConfig.java             # CORS configuration
│   │   └── resources/
│   │       ├── application.properties           # Application configuration
│   │       ├── Dn4Decision.dmn                 # Main decision model
│   │       ├── datatypes.dmn                   # Data type definitions
│   │       └── test.scesim                     # Test scenarios (visual)
│   └── test/
│       └── java/
│           └── us/dit/hsa/kogito/dn4ds/
│               └── Dn4DecisionIntegrationTest.java  # Integration tests
├── pom.xml                                      # Maven configuration
└── README.md
```

## Decision Model

### Input Parameters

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

### Output

The service provides:

1. **IsNeuropathic** (boolean): Whether neuropathic pain is likely (score ≥ 4)
2. **ScoreCalc** (number): Total DN4 score (0-10)
3. **NeuropathicAdvice** (object):
   - `isNeuropathic`: Diagnosis confirmation
   - `severity`: Pain severity level (LOW, MODERATE, HIGH)
   - `followUp`: Recommended follow-up action
   - `drugRecommendations`: Suggested medications
   - `warnings`: Clinical warnings
   - `consultFunctionalAssessment`: Whether functional assessment is needed

## API Endpoints

### Main Decision Endpoint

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

## Building and Running

### Prerequisites

- Java 17 or higher
- Maven 3.8+

### Build

```bash
mvn clean install
```

### Run

```bash
mvn spring-boot:run
```

The service will start on `http://localhost:8080`

### Testing

Run all tests:
```bash
mvn test
```

Run specific test:
```bash
mvn test -Dtest=Dn4DecisionIntegrationTest
```

## Configuration

Key configuration properties in `application.properties`:

```properties
server.port=8080
kogito.decisions.validation=IGNORE
```

## Clinical Decision Rules

The service implements clinical guidelines for neuropathic pain assessment:

1. **Diagnosis Threshold**: DN4 score ≥ 4 indicates likely neuropathic pain
2. **Severity Classification**:
   - LOW: Score 4-5
   - MODERATE: Score 6-7
   - HIGH: Score 8-10
3. **Age-based Recommendations**: Special considerations for elderly patients (>78 years)

## Future Enhancements

- [ ] Full CDS Hooks API implementation
- [ ] FHIR resource mapping (Observation, Condition, MedicationRequest)
- [ ] SMART on FHIR authorization
- [ ] Integration with EHR systems
- [ ] Extended clinical recommendations database
- [ ] Multi-language support

## References

- DN4 Questionnaire: Bouhassira D, et al. Pain 2005
- CDS Hooks: https://cds-hooks.org/
- SMART on FHIR: https://smarthealthit.org/
- Kogito: https://kogito.kie.org/

## Authors

Universidad de Sevilla - Health Service Architecture Course