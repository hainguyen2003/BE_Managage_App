package org.exammanagement.exception;

import lombok.Data;

@Data
public class DataExistException extends RuntimeException{
    public DataExistException(String message){
        super(message);
    }
}
