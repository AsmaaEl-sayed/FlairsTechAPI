package com.orangehrm.models;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Arrays;
import java.util.List;

/**
 * Request model for deleting candidates (bulk delete support)
 */
public class DeleteRequest {
    
    @JsonProperty("ids")
    private List<Integer> ids;
    
    // Default constructor
    public DeleteRequest() {}
    
    // All args constructor
    public DeleteRequest(List<Integer> ids) {
        this.ids = ids;
    }
    
    // Getter and Setter
    public List<Integer> getIds() { return ids; }
    public void setIds(List<Integer> ids) { this.ids = ids; }
    
    // Builder pattern
    public static Builder builder() {
        return new Builder();
    }
    
    public static class Builder {
        private List<Integer> ids;
        
        public Builder ids(List<Integer> ids) { this.ids = ids; return this; }
        
        public DeleteRequest build() {
            return new DeleteRequest(ids);
        }
    }
    
    /**
     * Create delete request for single candidate
     */
    public static DeleteRequest forSingleId(Integer id) {
        return DeleteRequest.builder()
                .ids(Arrays.asList(id))
                .build();
    }
    
    /**
     * Create delete request for multiple candidates
     */
    public static DeleteRequest forMultipleIds(Integer... ids) {
        return DeleteRequest.builder()
                .ids(Arrays.asList(ids))
                .build();
    }
    
    /**
     * Create delete request for list of candidate IDs
     */
    public static DeleteRequest forIdList(List<Integer> ids) {
        return DeleteRequest.builder()
                .ids(ids)
                .build();
    }
}
