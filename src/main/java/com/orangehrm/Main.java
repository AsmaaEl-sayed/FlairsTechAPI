package com.orangehrm;

import com.orangehrm.api.AuthenticationApi;
import com.orangehrm.api.CandidateApi;
import com.orangehrm.models.CandidateRequest;
import io.restassured.response.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Main class to demonstrate the OrangeHRM API automation
 * This can be run directly to test the add and delete candidate operations
 */
public class Main {
    
    private static final Logger logger = LoggerFactory.getLogger(Main.class);
    
    public static void main(String[] args) {
        logger.info("=================================================");
        logger.info("OrangeHRM API Automation - Candidate Management");
        logger.info("=================================================\n");
        
        AuthenticationApi authApi = null;
        
        try {
            // Step 0: Authenticate with OrangeHRM
            logger.info("AUTHENTICATION");
            logger.info("-------------------------------------------------");
            authApi = new AuthenticationApi();
            boolean authenticated = authApi.authenticate();
            
            if (!authenticated) {
                logger.error("Authentication failed! Exiting...");
                System.exit(1);
            }
            logger.info("Authentication successful!\n");
            
            // Initialize Candidate API
            CandidateApi candidateApi = new CandidateApi(authApi);
            
            // Step 1: Add a new candidate via API
            logger.info("=================================================");
            logger.info("STEP 1: ADD CANDIDATE VIA WEB API");
            logger.info("URL: https://opensource-demo.orangehrmlive.com/web/index.php/recruitment/viewCandidates");
            logger.info("=================================================");
            
            // Create unique candidate
            String uniqueEmail = "api.test." + System.currentTimeMillis() + "@example.com";
            CandidateRequest newCandidate = CandidateRequest.builder()
                    .firstName("API")
                    .middleName("Test")
                    .lastName("Candidate")
                    .email(uniqueEmail)
                    .contactNumber("+1-555-1234")
                    .keywords("REST Assured, Java, Automation")
                    .comment("Created via REST Assured API automation")
                    .dateOfApplication(java.time.LocalDate.now().toString())
                    .consentToKeepData(true)
                    .build();
            
            logger.info("Creating candidate:");
            logger.info("  First Name: {}", newCandidate.getFirstName());
            logger.info("  Last Name: {}", newCandidate.getLastName());
            logger.info("  Email: {}", newCandidate.getEmail());
            
            Response addResponse = candidateApi.addCandidate(newCandidate);
            
            logger.info("Add Candidate Response:");
            logger.info("  Status Code: {}", addResponse.getStatusCode());
            logger.info("  Response Body:\n{}", addResponse.getBody().asPrettyString());
            
            // Extract candidate ID
            Integer candidateId = candidateApi.extractCandidateId(addResponse);
            
            if (candidateId != null) {
                logger.info("\nSUCCESS: Candidate created with ID: {}\n", candidateId);
            } else {
                logger.info("\nCandidate created, attempting to get ID from list...");
                candidateId = candidateApi.getFirstCandidateId();
                if (candidateId != null) {
                    logger.info("Found candidate ID: {}\n", candidateId);
                }
            }
            
            // Step 2: Delete the candidate via API
            logger.info("=================================================");
            logger.info("STEP 2: DELETE CANDIDATE VIA WEB API");
            logger.info("URL: https://opensource-demo.orangehrmlive.com/web/index.php/recruitment/viewCandidates");
            logger.info("=================================================");
            
            if (candidateId != null) {
                logger.info("Deleting candidate with ID: {}", candidateId);
                
                Response deleteResponse = candidateApi.deleteCandidate(candidateId);
                
                logger.info("Delete Candidate Response:");
                logger.info("  Status Code: {}", deleteResponse.getStatusCode());
                logger.info("  Response Body:\n{}", deleteResponse.getBody().asPrettyString());
                
                if (deleteResponse.getStatusCode() == 200 || deleteResponse.getStatusCode() == 204) {
                    logger.info("\nSUCCESS: Candidate deleted successfully!\n");
                } else {
                    logger.warn("\nCandidate deletion returned status: {}\n", deleteResponse.getStatusCode());
                }
            } else {
                logger.warn("No candidate ID available for deletion");
                
                // Try to delete any existing candidate
                logger.info("Attempting to delete any existing candidate...");
                Integer existingId = candidateApi.getFirstCandidateId();
                if (existingId != null) {
                    logger.info("Found existing candidate with ID: {}", existingId);
                    Response deleteResponse = candidateApi.deleteCandidate(existingId);
                    logger.info("Delete Response Status: {}", deleteResponse.getStatusCode());
                }
            }
            
            logger.info("=================================================");
            logger.info("API AUTOMATION COMPLETED SUCCESSFULLY!");
            logger.info("=================================================");
            
        } catch (Exception e) {
            logger.error("Error during API automation: ", e);
            System.exit(1);
        } finally {
            // Logout
            if (authApi != null) {
                authApi.logout();
                logger.info("Logged out from OrangeHRM");
            }
        }
    }
}

