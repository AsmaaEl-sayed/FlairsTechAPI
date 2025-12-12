package com.orangehrm.api;

import com.orangehrm.models.Candidate;
import com.orangehrm.models.CandidateRequest;
import com.orangehrm.models.DeleteRequest;
import io.restassured.response.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

/**
 * Candidate API operations for OrangeHRM Recruitment module
 * Handles CRUD operations for candidates
 */
public class CandidateApi extends BaseApi {
    
    private static final Logger logger = LoggerFactory.getLogger(CandidateApi.class);
    private static final String CANDIDATES_ENDPOINT = "/recruitment/candidates";
    
    public CandidateApi(AuthenticationApi authApi) {
        super(authApi);
    }
    
    /**
     * Get all candidates
     * 
     * @return Response containing list of candidates
     */
    public Response getAllCandidates() {
        logger.info("Fetching all candidates");
        Response response = get(CANDIDATES_ENDPOINT);
        logResponse(response);
        return response;
    }
    
    /**
     * Get all candidates with pagination
     * 
     * @param limit number of records to fetch
     * @param offset starting position
     * @return Response containing list of candidates
     */
    public Response getCandidates(int limit, int offset) {
        logger.info("Fetching candidates with limit: {} and offset: {}", limit, offset);
        String endpoint = String.format("%s?limit=%d&offset=%d", CANDIDATES_ENDPOINT, limit, offset);
        Response response = get(endpoint);
        logResponse(response);
        return response;
    }
    
    /**
     * Get candidate by ID
     * 
     * @param candidateId the candidate ID
     * @return Response containing candidate details
     */
    public Response getCandidateById(int candidateId) {
        logger.info("Fetching candidate with ID: {}", candidateId);
        Response response = get(CANDIDATES_ENDPOINT + "/" + candidateId);
        logResponse(response);
        return response;
    }
    
    /**
     * Add a new candidate
     * 
     * @param candidateRequest the candidate data
     * @return Response containing created candidate
     */
    public Response addCandidate(CandidateRequest candidateRequest) {
        logger.info("Adding new candidate: {} {}", 
                candidateRequest.getFirstName(), 
                candidateRequest.getLastName());
        
        Response response = post(CANDIDATES_ENDPOINT, candidateRequest);
        logResponse(response);
        
        if (response.getStatusCode() == 200 || response.getStatusCode() == 201) {
            logger.info("Candidate added successfully");
        } else {
            logger.error("Failed to add candidate. Status: {}", response.getStatusCode());
        }
        
        return response;
    }
    
    /**
     * Add a sample test candidate
     * 
     * @return Response containing created candidate
     */
    public Response addSampleCandidate() {
        CandidateRequest sampleCandidate = CandidateRequest.createSampleCandidate();
        return addCandidate(sampleCandidate);
    }
    
    /**
     * Add a candidate with basic details
     * 
     * @param firstName candidate first name
     * @param lastName candidate last name
     * @param email candidate email
     * @return Response containing created candidate
     */
    public Response addCandidate(String firstName, String lastName, String email) {
        CandidateRequest candidate = CandidateRequest.createCandidate(firstName, lastName, email);
        return addCandidate(candidate);
    }
    
    /**
     * Delete a candidate by ID
     * 
     * @param candidateId the candidate ID to delete
     * @return Response from delete operation
     */
    public Response deleteCandidate(int candidateId) {
        logger.info("Deleting candidate with ID: {}", candidateId);
        
        // OrangeHRM uses bulk delete endpoint with IDs in request body
        DeleteRequest deleteRequest = DeleteRequest.forSingleId(candidateId);
        Response response = delete(CANDIDATES_ENDPOINT, deleteRequest);
        logResponse(response);
        
        if (response.getStatusCode() == 200 || response.getStatusCode() == 204) {
            logger.info("Candidate deleted successfully");
        } else {
            logger.error("Failed to delete candidate. Status: {}", response.getStatusCode());
        }
        
        return response;
    }
    
    /**
     * Delete multiple candidates
     * 
     * @param candidateIds list of candidate IDs to delete
     * @return Response from delete operation
     */
    public Response deleteCandidates(List<Integer> candidateIds) {
        logger.info("Deleting {} candidates", candidateIds.size());
        
        DeleteRequest deleteRequest = DeleteRequest.forIdList(candidateIds);
        Response response = delete(CANDIDATES_ENDPOINT, deleteRequest);
        logResponse(response);
        
        if (response.getStatusCode() == 200 || response.getStatusCode() == 204) {
            logger.info("Candidates deleted successfully");
        } else {
            logger.error("Failed to delete candidates. Status: {}", response.getStatusCode());
        }
        
        return response;
    }
    
    /**
     * Delete multiple candidates by IDs
     * 
     * @param ids variable number of candidate IDs
     * @return Response from delete operation
     */
    public Response deleteCandidates(Integer... ids) {
        DeleteRequest deleteRequest = DeleteRequest.forMultipleIds(ids);
        return delete(CANDIDATES_ENDPOINT, deleteRequest);
    }
    
    /**
     * Extract candidate ID from add candidate response
     * 
     * @param response the response from addCandidate
     * @return candidate ID or null if not found
     */
    public Integer extractCandidateId(Response response) {
        try {
            // Try to get ID from data object
            Integer id = response.jsonPath().getInt("data.id");
            if (id != null) {
                logger.info("Extracted candidate ID: {}", id);
                return id;
            }
        } catch (Exception e) {
            logger.debug("Could not extract candidate ID from 'data.id'");
        }
        
        try {
            // Try alternative path
            Integer id = response.jsonPath().getInt("id");
            if (id != null) {
                logger.info("Extracted candidate ID: {}", id);
                return id;
            }
        } catch (Exception e) {
            logger.debug("Could not extract candidate ID from 'id'");
        }
        
        logger.warn("Could not extract candidate ID from response");
        return null;
    }
    
    /**
     * Get the first candidate ID from the list of all candidates
     * Useful for testing delete operation
     * 
     * @return candidate ID or null if no candidates exist
     */
    public Integer getFirstCandidateId() {
        Response response = getCandidates(1, 0);
        try {
            List<Integer> ids = response.jsonPath().getList("data.id", Integer.class);
            if (ids != null && !ids.isEmpty()) {
                return ids.get(0);
            }
        } catch (Exception e) {
            logger.error("Error getting first candidate ID: ", e);
        }
        return null;
    }
    
    /**
     * Get all candidate IDs
     * 
     * @return list of candidate IDs
     */
    public List<Integer> getAllCandidateIds() {
        Response response = getAllCandidates();
        try {
            return response.jsonPath().getList("data.id", Integer.class);
        } catch (Exception e) {
            logger.error("Error getting candidate IDs: ", e);
            return List.of();
        }
    }
}

