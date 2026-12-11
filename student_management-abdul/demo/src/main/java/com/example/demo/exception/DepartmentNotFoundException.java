package com.example.demo.exception;

public class DepartmentNotFoundException extends RuntimeException {

    public DepartmentNotFoundException(CharSequence message) {
        super(message == null ? null : message.toString());
    }

}
