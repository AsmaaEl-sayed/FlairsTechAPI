package com.orangehrm.api;

import com.orangehrm.config.ConfigManager;
import io.restassured.RestAssured;
import io.restassured.config.RedirectConfig;
import io.restassured.config.RestAssuredConfig;
import io.restassured.http.ContentType;
import io.restassured.http.Cookie;
import io.restassured.http.Cookies;
import io.restassured.response.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import static io.restassured.RestAssured.given;

/**
 * Authentication API handler for OrangeHRM
 */
public class AuthenticationApi {
    
    private static final Logger logger = LoggerFactory.getLogger(AuthenticationApi.class);
    private static final String SESSION_COOKIE_NAME = "orangehrm";
    
    private final ConfigManager config;
    private Cookies sessionCookies;
    private String sessionId;  // The orangehrm session cookie value
    private String username;
    private String password;
    private boolean authenticated = false;
    
    public AuthenticationApi() {
        this.config = ConfigManager.getInstance();
        RestAssured.baseURI = config.getBaseUrl();
    }
    
    public boolean authenticate() {
        return authenticate(config.getUsername(), config.getPassword());
    }
    
    public boolean authenticate(String username, String password) {
        this.username = username;
        this.password = password;
        
        logger.info("Initiating authentication for user: {}", username);
        
        try {
            // Step 1: Get login page and extract CSRF token
            Response loginPageResponse = given()
                    .relaxedHTTPSValidation()
                    .config(RestAssuredConfig.config()
                            .redirect(RedirectConfig.redirectConfig().followRedirects(true)))
                    .when()
                    .get("/web/index.php/auth/login")
                    .then()
                    .extract()
                    .response();
            
            sessionCookies = loginPageResponse.getDetailedCookies();
            String html = loginPageResponse.getBody().asString();
            String csrfToken = extractCsrfToken(html);
            
            // Extract initial session ID
            extractSessionId(sessionCookies);
            
            logger.info("Login page status: {}, session cookie: {}", 
                       loginPageResponse.getStatusCode(), sessionId != null ? "Yes" : "No");
            logger.info("CSRF Token extracted: {}", csrfToken != null ? "Yes" : "No");
            
            if (csrfToken == null) {
                logger.error("Could not extract CSRF token from login page");
                return false;
            }
            
            // Step 2: Submit login with CSRF token using form-urlencoded
            Response loginResponse = given()
                    .relaxedHTTPSValidation()
                    .cookies(sessionCookies)
                    .config(RestAssuredConfig.config()
                            .redirect(RedirectConfig.redirectConfig().followRedirects(false)))
                    .contentType(ContentType.URLENC)
                    .formParam("_token", csrfToken)
                    .formParam("username", username)
                    .formParam("password", password)
                    .when()
                    .post("/web/index.php/auth/validate")
                    .then()
                    .extract()
                    .response();
            
            int loginStatus = loginResponse.getStatusCode();
            String redirectLocation = loginResponse.getHeader("Location");
            logger.info("Login response status: {}", loginStatus);
            logger.info("Redirect location: {}", redirectLocation);
            
            // Merge cookies and extract session ID
            sessionCookies = mergeCookies(sessionCookies, loginResponse.getDetailedCookies());
            extractSessionId(sessionCookies);
            
            // Check if redirect goes to dashboard (success) or back to login (failure)
            if (loginStatus == 302 && redirectLocation != null) {
                if (redirectLocation.contains("dashboard")) {
                    // Success! Follow redirect to get all session cookies
                    Response dashboardResponse = given()
                            .relaxedHTTPSValidation()
                            .cookies(sessionCookies)
                            .when()
                            .get(redirectLocation)
                            .then()
                            .extract()
                            .response();
                    
                    sessionCookies = mergeCookies(sessionCookies, dashboardResponse.getDetailedCookies());
                    extractSessionId(sessionCookies);
                    
                    authenticated = true;
                    logger.info("Authentication successful! Session ID: {}...", 
                               sessionId != null ? sessionId.substring(0, Math.min(10, sessionId.length())) : "null");
                    return true;
                } else if (redirectLocation.contains("login")) {
                    logger.error("Authentication failed - redirected back to login");
                    return false;
                }
            }
            
            logger.error("Authentication failed");
            return false;
            
        } catch (Exception e) {
            logger.error("Authentication error: ", e);
            return false;
        }
    }
    
    /**
     * Extract the orangehrm session cookie value
     */
    private void extractSessionId(Cookies cookies) {
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if (SESSION_COOKIE_NAME.equals(cookie.getName())) {
                    sessionId = cookie.getValue();
                    logger.debug("Extracted session ID: {}...", 
                               sessionId.substring(0, Math.min(10, sessionId.length())));
                    return;
                }
            }
        }
    }
    
    /**
     * Extract CSRF token from login page HTML
     */
    private String extractCsrfToken(String html) {
        java.util.regex.Pattern pattern = java.util.regex.Pattern.compile(
            ":token=\"&quot;([^&]+)&quot;\"",
            java.util.regex.Pattern.CASE_INSENSITIVE
        );
        java.util.regex.Matcher matcher = pattern.matcher(html);
        if (matcher.find()) {
            return matcher.group(1);
        }
        
        // Fallback patterns
        String[] fallbackPatterns = {
            ":token=\"([^\"]+)\"",
            "name=\"_token\"[^>]*value=\"([^\"]+)\"",
            "value=\"([^\"]+)\"[^>]*name=\"_token\""
        };
        
        for (String p : fallbackPatterns) {
            pattern = java.util.regex.Pattern.compile(p, java.util.regex.Pattern.CASE_INSENSITIVE);
            matcher = pattern.matcher(html);
            if (matcher.find()) {
                return matcher.group(1).replace("&quot;", "");
            }
        }
        
        return null;
    }
    
    private Cookies mergeCookies(Cookies existing, Cookies newCookies) {
        if (newCookies == null || newCookies.asList().isEmpty()) {
            return existing;
        }
        if (existing == null || existing.asList().isEmpty()) {
            return newCookies;
        }
        
        Map<String, Cookie> cookieMap = new HashMap<>();
        for (Cookie c : existing) {
            cookieMap.put(c.getName(), c);
        }
        for (Cookie c : newCookies) {
            cookieMap.put(c.getName(), c);
        }
        return new Cookies(new ArrayList<>(cookieMap.values()));
    }
    
    /**
     * Get the session ID (orangehrm cookie value)
     */
    public String getSessionId() {
        return sessionId;
    }
    
    public Cookies getSessionCookies() {
        return sessionCookies;
    }
    
    public String getUsername() {
        return username;
    }
    
    public String getPassword() {
        return password;
    }
    
    public boolean isAuthenticated() {
        return authenticated;
    }
    
    public void logout() {
        if (sessionCookies != null) {
            try {
                given()
                    .relaxedHTTPSValidation()
                    .cookies(sessionCookies)
                    .when()
                    .get("/web/index.php/auth/logout");
                logger.info("Logged out");
            } catch (Exception e) {
                logger.warn("Logout error: ", e);
            } finally {
                sessionCookies = null;
                sessionId = null;
                authenticated = false;
            }
        }
    }
}
