package com.example.student_service.exception;

public class DuplicateStudentException extends RuntimeException {
    public  DuplicateStudentException(String message){
        super(message);
    }
}
