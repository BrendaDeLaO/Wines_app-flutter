package pe.edu.vallegrande.wines.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public class CompleteTastingEventRequest {
    @JsonProperty("event")
    private TastingEvent event;

    @JsonProperty("location")
    private LocationRequest location;

    // Getters/Setters
    public TastingEvent getEvent() { return event; }
    public void setEvent(TastingEvent event) { this.event = event; }
    public LocationRequest getLocation() { return location; }
    public void setLocation(LocationRequest location) { this.location = location; }

    // Subclase para Location (simple, sin JPA)
    public static class LocationRequest {
        @JsonProperty("address")
        private String address;

        @JsonProperty("ubigeo")
        private String ubigeo;

        @JsonProperty("latitude")
        private Double latitude;

        @JsonProperty("longitude")
        private Double longitude;

        @JsonProperty("additionalDetails")
        private String additionalDetails;

        // Getters/Setters para LocationRequest
        public String getAddress() { return address; }
        public void setAddress(String address) { this.address = address; }
        public String getUbigeo() { return ubigeo; }
        public void setUbigeo(String ubigeo) { this.ubigeo = ubigeo; }
        public Double getLatitude() { return latitude; }
        public void setLatitude(Double latitude) { this.latitude = latitude; }
        public Double getLongitude() { return longitude; }
        public void setLongitude(Double longitude) { this.longitude = longitude; }
        public String getAdditionalDetails() { return additionalDetails; }
        public void setAdditionalDetails(String additionalDetails) { this.additionalDetails = additionalDetails; }
    }
}