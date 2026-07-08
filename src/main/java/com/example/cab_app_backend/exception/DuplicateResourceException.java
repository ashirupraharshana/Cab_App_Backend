package com.example.cab_app_backend.exception;

public class DuplicateResourceException extends RuntimeException{

public DuplicateResourceException(String message){
    super(message);
}
}
