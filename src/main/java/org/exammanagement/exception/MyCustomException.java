package org.exammanagement.exception;

public class MyCustomException extends RuntimeException{
    public MyCustomException(String mes){
        super(mes);
    }
}
