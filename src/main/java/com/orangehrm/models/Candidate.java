package com.orangehrm.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Candidate model representing a recruitment candidate in OrangeHRM
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class Candidate {
    
    @JsonProperty("id")
    private Integer id;
    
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
    
    @JsonProperty("status")
    private CandidateStatus status;
    
    @JsonProperty("vacancy")
    private Vacancy vacancy;
    
    // Default constructor
    public Candidate() {}
    
    // Getters and Setters
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    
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
    
    public CandidateStatus getStatus() { return status; }
    public void setStatus(CandidateStatus status) { this.status = status; }
    
    public Vacancy getVacancy() { return vacancy; }
    public void setVacancy(Vacancy vacancy) { this.vacancy = vacancy; }
    
    /**
     * Nested class for candidate status
     */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class CandidateStatus {
        @JsonProperty("id")
        private Integer id;
        
        @JsonProperty("label")
        private String label;
        
        public CandidateStatus() {}
        
        public CandidateStatus(Integer id, String label) {
            this.id = id;
            this.label = label;
        }
        
        public Integer getId() { return id; }
        public void setId(Integer id) { this.id = id; }
        
        public String getLabel() { return label; }
        public void setLabel(String label) { this.label = label; }
    }
    
    /**
     * Nested class for vacancy reference
     */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Vacancy {
        @JsonProperty("id")
        private Integer id;
        
        @JsonProperty("name")
        private String name;
        
        @JsonProperty("status")
        private Boolean status;
        
        public Vacancy() {}
        
        public Vacancy(Integer id, String name, Boolean status) {
            this.id = id;
            this.name = name;
            this.status = status;
        }
        
        public Integer getId() { return id; }
        public void setId(Integer id) { this.id = id; }
        
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        
        public Boolean getStatus() { return status; }
        public void setStatus(Boolean status) { this.status = status; }
    }
}
