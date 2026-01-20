package com.example.scaler.orderservice.exceptions;

public class NoActiveCartFoundException extends Exception{
    
    public NoActiveCartFoundException(String message){
        super(message);
    }
}
