package com.orangehrm.models;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Request model for creating/updating a candidate
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CandidateRequest {
    
    @JsonProperty("firstName")
    private String firstName;
    
    @JsonProperty("middleName")
    private String middleName;
    
    @JsonProperty("lastName")
    private String lastName;
    
    @JsonProperty("email")
    private String email;
    
    @JsonProperty("contactNumber")
    private String contactNumber;
    
    @JsonProperty("keywords")
    private String keywords;
    
    @JsonProperty("comment")
    private String comment;
    
    @JsonProperty("dateOfApplication")
    private String dateOfApplication;
    
    @JsonProperty("consentToKeepData")
    private Boolean consentToKeepData;
    
    @JsonProperty("vacancyId")
    private Integer vacancyId;
    
    // Default constructor
    public CandidateRequest() {}
    
    // All args constructor
    public CandidateRequest(String firstName, String middleName, String lastName, String email,
                           String contactNumber, String keywords, String comment,
                           String dateOfApplication, Boolean consentToKeepData, Integer vacancyId) {
        this.firstName = firstName;
        this.middleName = middleName;
        this.lastName = lastName;
        this.email = email;
        this.contactNumber = contactNumber;
        this.keywords = keywords;
        this.comment = comment;
        this.dateOfApplication = dateOfApplication;
        this.consentToKeepData = consentToKeepData;
        this.vacancyId = vacancyId;
    }
    
    // Getters and Setters
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    
    public String getMiddleName() { return middleName; }
    public void setMiddleName(String middleName) { this.middleName = middleName; }
    
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    public String getContactNumber() { return contactNumber; }
    public void setContactNumber(String contactNumber) { this.contactNumber = contactNumber; }
    
    public String getKeywords() { return keywords; }
    public void setKeywords(String keywords) { this.keywords = keywords; }
    
    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }
    
    public String getDateOfApplication() { return dateOfApplication; }
    public void setDateOfApplication(String dateOfApplication) { this.dateOfApplication = dateOfApplication; }
    
    public Boolean getConsentToKeepData() { return consentToKeepData; }
    public void setConsentToKeepData(Boolean consentToKeepData) { this.consentToKeepData = consentToKeepData; }
    
    public Integer getVacancyId() { return vacancyId; }
    public void setVacancyId(Integer vacancyId) { this.vacancyId = vacancyId; }
    
    // Builder pattern
    public static Builder builder() {
        return new Builder();
    }
    
    public static class Builder {
        private String firstName;
        private String middleName;
        private String lastName;
        private String email;
        private String contactNumber;
        private String keywords;
        private String comment;
        private String dateOfApplication;
        private Boolean consentToKeepData;
        private Integer vacancyId;
        
        public Builder firstName(String firstName) { this.firstName = firstName; return this; }
        public Builder middleName(String middleName) { this.middleName = middleName; return this; }
        public Builder lastName(String lastName) { this.lastName = lastName; return this; }
        public Builder email(String email) { this.email = email; return this; }
        public Builder contactNumber(String contactNumber) { this.contactNumber = contactNumber; return this; }
        public Builder keywords(String keywords) { this.keywords = keywords; return this; }
        public Builder comment(String comment) { this.comment = comment; return this; }
        public Builder dateOfApplication(String dateOfApplication) { this.dateOfApplication = dateOfApplication; return this; }
        public Builder consentToKeepData(Boolean consentToKeepData) { this.consentToKeepData = consentToKeepData; return this; }
        public Builder vacancyId(Integer vacancyId) { this.vacancyId = vacancyId; return this; }
        
        public CandidateRequest build() {
            return new CandidateRequest(firstName, middleName, lastName, email, contactNumber,
                    keywords, comment, dateOfApplication, consentToKeepData, vacancyId);
        }
    }
    
    /**
     * Create a sample candidate request with test data
     */
    public static CandidateRequest createSampleCandidate() {
        return CandidateRequest.builder()
                .firstName("John")
                .middleName("Robert")
                .lastName("TestCandidate")
                .email("john.test." + System.currentTimeMillis() + "@example.com")
                .contactNumber("+1234567890")
                .keywords("Java, Automation, Testing")
                .comment("Test candidate created via REST Assured automation")
                .dateOfApplication(java.time.LocalDate.now().toString())
                .consentToKeepData(true)
                .build();
    }
    
    /**
     * Create a candidate with custom first and last name
     */
    public static CandidateRequest createCandidate(String firstName, String lastName, String email) {
        return CandidateRequest.builder()
                .firstName(firstName)
                .lastName(lastName)
                .email(email)
                .dateOfApplication(java.time.LocalDate.now().toString())
                .consentToKeepData(true)
                .build();
    }
}
