package us.dit.muit.hsa.neurologicalassessment;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class Dn4DecisionIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    public void testPatientWithHighNeuropathicPain() {
        // GIVEN: Paciente mayor de 78 años con todos los síntomas
        String requestJson = """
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
                """;

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<String> request = new HttpEntity<>(requestJson, headers);

        // WHEN: Llamamos al servicio de decisión
        ResponseEntity<String> response = restTemplate.postForEntity(
                "/Dn4Decision", request, String.class);

        // THEN: Verificamos los resultados esperados
        assertEquals(200, response.getStatusCodeValue());
        String body = response.getBody();

        assertNotNull(body);
        assertTrue(body.contains("\"ScoreCalc\":10"));
        assertTrue(body.contains("\"IsNeuropathic\":true"));
        assertTrue(body.contains("\"severity\":\"HIGH\""));
        assertTrue(body.contains("\"followUp\":\"STUDY GROUP\""));
    }

    @Test
    public void testPatientWithNoNeuropathicSymptoms() {
        // GIVEN: Paciente joven sin síntomas
        String requestJson = """
                {
                    "DN4": {
                        "burningPain": false,
                        "painfulCold": false,
                        "electricShock": false,
                        "tingling": false,
                        "pinsAndNeedles": false,
                        "numbness": false,
                        "itching": false,
                        "touchHypoesthesia": false,
                        "prickHypoesthesia": false,
                        "brushingPain": false
                    },
                    "PatientContext": {
                        "age": 35
                    }
                }
                """;

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<String> request = new HttpEntity<>(requestJson, headers);

        // WHEN
        ResponseEntity<String> response = restTemplate.postForEntity(
                "/Dn4Decision", request, String.class);

        // THEN
        assertEquals(200, response.getStatusCodeValue());
        String body = response.getBody();

        assertNotNull(body);
        assertTrue(body.contains("\"ScoreCalc\":0"));
        assertTrue(body.contains("\"IsNeuropathic\":false"));
    }
}
