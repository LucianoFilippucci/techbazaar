package it.lucianofilippucci.techbazaar.helpers.DTO;

import com.fasterxml.jackson.annotation.JsonGetter;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonSetter;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class ProductReviewRequest {

    @JsonProperty("reviewId")
    private String reviewId;
    @JsonGetter
    public String getReviewId() {return reviewId;}
    @JsonSetter
    public void setReviewId(String reviewId) {this.reviewId = reviewId;}


    @JsonProperty("title")
    private String title;
    @JsonGetter
    public String getTitle() {return title;}
    @JsonSetter
    public void setTitle(String title) {this.title = title;}

    @JsonProperty("body")
    private String body;
    @JsonGetter
    public String getBody() {return body;}
    @JsonSetter
    public void setBody(String body) {this.body = body;}

    @JsonProperty("rating")
    private int rating;
    @JsonGetter
    public int getRating() {return rating;}
    @JsonSetter
    public void setRating(int rating) {this.rating = rating;}


    @JsonProperty("likes")
    private int likes;
    @JsonGetter
    public int getLikes() {return likes;}
    @JsonSetter
    public void setLikes(int likes) {this.likes = likes;}

    @JsonProperty("username")
    private String username;
    @JsonGetter
    public String getUsername() {return username;}
    @JsonSetter
    public void setUsername(String username) {this.username = username;}

    @JsonProperty("createdAt")
    private LocalDateTime createdAt;
    @JsonGetter
    public LocalDateTime getCreatedAt() {return createdAt;}
    @JsonSetter
    public void setCreatedAt(LocalDateTime createdAt) {this.createdAt = createdAt;}

    @JsonProperty("updatedAt")
    private LocalDateTime updatedAt;
    @JsonGetter
    public LocalDateTime getUpdatedAt() {return updatedAt;}
    @JsonSetter
    public void setUpdatedAt(LocalDateTime updatedAt) {this.updatedAt = updatedAt;}

}
