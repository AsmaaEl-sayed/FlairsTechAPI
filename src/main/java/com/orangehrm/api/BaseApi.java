package com.orangehrm.api;

import com.orangehrm.config.ConfigManager;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static io.restassured.RestAssured.given;

/**
 * Base API class providing common functionality for all API operations
 * Uses the orangehrm session cookie for authentication
 */
public abstract class BaseApi {
    
    protected static final Logger logger = LoggerFactory.getLogger(BaseApi.class);
    protected static final String SESSION_COOKIE_NAME = "orangehrm";
    
    protected final ConfigManager config;
    protected final AuthenticationApi authApi;
    protected final String apiBasePath;
    
    public BaseApi(AuthenticationApi authApi) {
        this.config = ConfigManager.getInstance();
        this.authApi = authApi;
        RestAssured.baseURI = config.getBaseUrl();
        this.apiBasePath = "/web/index.php/api/v2";
    }
    
    /**
     * Get base request specification with authentication cookie
     * Uses the orangehrm session cookie for API authentication
     */
    protected RequestSpecification getAuthenticatedRequest() {
        String sessionId = authApi.getSessionId();
        
        if (sessionId == null || sessionId.isEmpty()) {
            logger.warn("No session ID available for authentication!");
        } else {
            logger.debug("Using session ID: {}...", sessionId.substring(0, Math.min(10, sessionId.length())));
        }
        
        return given()
                .relaxedHTTPSValidation()
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .cookie(SESSION_COOKIE_NAME, sessionId);
    }
    
    /**
     * Build full endpoint path
     */
    protected String buildEndpoint(String endpoint) {
        if (endpoint.startsWith("/")) {
            return apiBasePath + endpoint;
        }
        return apiBasePath + "/" + endpoint;
    }
    
    /**
     * Perform GET request
     */
    protected Response get(String endpoint) {
        String fullPath = buildEndpoint(endpoint);
        logger.info("GET: {}", fullPath);
        Response response = getAuthenticatedRequest()
                .when()
                .get(fullPath)
                .then()
                .extract()
                .response();
        logger.info("Status Code: {}", response.getStatusCode());
        return response;
    }
    
    /**
     * Perform POST request with body
     */
    protected Response post(String endpoint, Object body) {
        String fullPath = buildEndpoint(endpoint);
        logger.info("POST: {}", fullPath);
        Response response = getAuthenticatedRequest()
                .body(body)
                .when()
                .post(fullPath)
                .then()
                .extract()
                .response();
        logger.info("Status Code: {}", response.getStatusCode());
        return response;
    }
    
    /**
     * Perform PUT request with body
     */
    protected Response put(String endpoint, Object body) {
        String fullPath = buildEndpoint(endpoint);
        logger.info("PUT: {}", fullPath);
        Response response = getAuthenticatedRequest()
                .body(body)
                .when()
                .put(fullPath)
                .then()
                .extract()
                .response();
        logger.info("Status Code: {}", response.getStatusCode());
        return response;
    }
    
    /**
     * Perform DELETE request
     */
    protected Response delete(String endpoint) {
        String fullPath = buildEndpoint(endpoint);
        logger.info("DELETE: {}", fullPath);
        Response response = getAuthenticatedRequest()
                .when()
                .delete(fullPath)
                .then()
                .extract()
                .response();
        logger.info("Status Code: {}", response.getStatusCode());
        return response;
    }
    
    /**
     * Perform DELETE request with body
     */
    protected Response delete(String endpoint, Object body) {
        String fullPath = buildEndpoint(endpoint);
        logger.info("DELETE with body: {}", fullPath);
        Response response = getAuthenticatedRequest()
                .body(body)
                .when()
                .delete(fullPath)
                .then()
                .extract()
                .response();
        logger.info("Status Code: {}", response.getStatusCode());
        return response;
    }
    
    /**
     * Log response details
     */
    protected void logResponse(Response response) {
        logger.info("Status Code: {}", response.getStatusCode());
        logger.debug("Response Body: {}", response.getBody().asString());
    }
}
