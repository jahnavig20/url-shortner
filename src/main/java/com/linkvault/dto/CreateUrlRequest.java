package com.linkvault.dto;

import java.time.LocalDateTime;

public class CreateUrlRequest {
    
    private String originalUrl;
    private LocalDateTime expireAt;

    public CreateUrlRequest(){

    }

    public CreateUrlRequest(String originalUrl, LocalDateTime expireAt){

        this.originalUrl = originalUrl;
        this.expireAt = expireAt;
    }

    public String getOriginalUrl(){
        return originalUrl;
    }

    public void setOriginalUrl(String originalUrl){
        this.originalUrl = originalUrl;
    }

    public LocalDateTime getExpireAt(){
        return expireAt;
    }

    public void setExpiresAt(LocalDateTime expireAt){
        this.expireAt = expireAt;
    }
}
