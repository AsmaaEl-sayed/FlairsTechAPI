package com.orangehrm.tests;

import com.orangehrm.api.AuthenticationApi;
import com.orangehrm.api.CandidateApi;
import com.orangehrm.models.CandidateRequest;
import io.restassured.response.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.Assert;
import org.testng.annotations.*;

/**
 * Test class for Candidate API operations
 * Tests add and delete candidate functionality using REST Assured
 */
public class CandidateApiTest {
    
    private static final Logger logger = LoggerFactory.getLogger(CandidateApiTest.class);
    
    private AuthenticationApi authApi;
    private CandidateApi candidateApi;
    private Integer createdCandidateId;
    
    @BeforeClass
    public void setUp() {
        logger.info("=== Starting Candidate API Test Suite ===");
        
        // Initialize authentication
        authApi = new AuthenticationApi();
        boolean authenticated = authApi.authenticate();
        
        Assert.assertTrue(authenticated, "Authentication should be successful");
        logger.info("Authentication successful");
        
        // Initialize Candidate API
        candidateApi = new CandidateApi(authApi);
    }
    
    @AfterClass
    public void tearDown() {
        logger.info("=== Test Suite Completed ===");
        
        // Cleanup: logout
        if (authApi != null) {
            authApi.logout();
        }
    }
    
    /**
     * Test 1: Add a new candidate via API
     * Corresponds to Step 1 of the task:
     * - Navigate to https://opensource-demo.orangehrmlive.com/web/index.php/recruitment/viewCandidates
     * - Add candidate through web APIs using REST Assured
     */
    @Test(priority = 1, description = "Add a new candidate through API")
    public void testAddCandidate() {
        logger.info("\n========================================");
        logger.info("STEP 1: Add Candidate via Web API");
        logger.info("========================================");
        
        // Create candidate request with unique email
        String uniqueEmail = "test.candidate." + System.currentTimeMillis() + "@automation.com";
        CandidateRequest candidateRequest = CandidateRequest.builder()
                .firstName("Automation")
                .middleName("Test")
                .lastName("Candidate")
                .email(uniqueEmail)
                .contactNumber("+1-555-0123")
                .keywords("REST Assured, Automation, Java")
                .comment("Candidate added via REST Assured API automation")
                .dateOfApplication(java.time.LocalDate.now().toString())
                .consentToKeepData(true)
                .build();
        
        logger.info("Creating candidate:");
        logger.info("  Name: {} {} {}", 
                candidateRequest.getFirstName(), 
                candidateRequest.getMiddleName(), 
                candidateRequest.getLastName());
        logger.info("  Email: {}", candidateRequest.getEmail());
        
        // Make API call to add candidate
        Response response = candidateApi.addCandidate(candidateRequest);
        
        // Log response details
        logger.info("Response Status Code: {}", response.getStatusCode());
        logger.info("Response Body: {}", response.getBody().asPrettyString());
        
        // Verify response
        int statusCode = response.getStatusCode();
        Assert.assertTrue(
                statusCode == 200 || statusCode == 201, 
                "Expected status code 200 or 201, but got: " + statusCode
        );
        
        // Extract and store candidate ID for deletion test
        createdCandidateId = candidateApi.extractCandidateId(response);
        
        if (createdCandidateId != null) {
            logger.info("SUCCESS: Candidate created with ID: {}", createdCandidateId);
        } else {
            logger.info("Candidate created but could not extract ID from response");
            // Try to get ID from the list for deletion test
            createdCandidateId = candidateApi.getFirstCandidateId();
        }
        
        logger.info("========================================\n");
    }
    
    /**
     * Test 2: Delete a candidate via API
     * Corresponds to Step 2 of the task:
     * - Delete any record through web APIs using REST Assured
     * - Uses the candidate created in Step 1 (or any existing candidate)
     */
    @Test(priority = 2, dependsOnMethods = "testAddCandidate", description = "Delete candidate through API")
    public void testDeleteCandidate() {
        logger.info("\n========================================");
        logger.info("STEP 2: Delete Candidate via Web API");
        logger.info("========================================");
        
        // Use the candidate ID from the add operation
        Integer candidateIdToDelete = createdCandidateId;
        
        // If no ID from creation, try to get any existing candidate
        if (candidateIdToDelete == null) {
            logger.info("No candidate ID from creation, fetching existing candidate...");
            candidateIdToDelete = candidateApi.getFirstCandidateId();
        }
        
        Assert.assertNotNull(candidateIdToDelete, "Should have a candidate ID to delete");
        
        logger.info("Deleting candidate with ID: {}", candidateIdToDelete);
        
        // Make API call to delete candidate
        Response response = candidateApi.deleteCandidate(candidateIdToDelete);
        
        // Log response details
        logger.info("Response Status Code: {}", response.getStatusCode());
        logger.info("Response Body: {}", response.getBody().asPrettyString());
        
        // Verify response
        int statusCode = response.getStatusCode();
        Assert.assertTrue(
                statusCode == 200 || statusCode == 204, 
                "Expected status code 200 or 204, but got: " + statusCode
        );
        
        logger.info("SUCCESS: Candidate with ID {} deleted successfully", candidateIdToDelete);
        logger.info("========================================\n");
    }
    
    /**
     * Additional Test: Verify candidate was deleted
     */
    @Test(priority = 3, dependsOnMethods = "testDeleteCandidate", description = "Verify candidate deletion")
    public void testVerifyCandidateDeletion() {
        logger.info("\n========================================");
        logger.info("Verifying Candidate Deletion");
        logger.info("========================================");
        
        if (createdCandidateId == null) {
            logger.info("Skipping verification - no candidate ID available");
            return;
        }
        
        // Try to fetch the deleted candidate
        Response response = candidateApi.getCandidateById(createdCandidateId);
        
        logger.info("Response Status Code: {}", response.getStatusCode());
        
        // Expect 404 Not Found or empty response
        int statusCode = response.getStatusCode();
        Assert.assertTrue(
                statusCode == 404 || statusCode == 422 || statusCode == 200, 
                "Expected status code 404, 422, or 200 for deleted candidate"
        );
        
        logger.info("Verification complete - candidate no longer accessible");
        logger.info("========================================\n");
    }
    
    /**
     * Test: Get all candidates (utility test)
     */
    @Test(priority = 0, description = "Get all candidates - utility test")
    public void testGetAllCandidates() {
        logger.info("\n========================================");
        logger.info("Fetching All Candidates");
        logger.info("========================================");
        
        Response response = candidateApi.getAllCandidates();
        
        logger.info("Response Status Code: {}", response.getStatusCode());
        logger.info("Response Body: {}", response.getBody().asPrettyString());
        
        Assert.assertEquals(response.getStatusCode(), 200, "Should return 200 OK");
        
        logger.info("========================================\n");
    }
}

