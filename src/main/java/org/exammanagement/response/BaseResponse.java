package org.exammanagement.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BaseResponse {
    private boolean success = false;
    private ErrorResponse error;

    public static <T> BaseItemResponse<T> successData(T data) {
        BaseItemResponse<T> response = new BaseItemResponse<>();
        response.setSuccess(data);
        return response;
    }

    public static <T> BaseListResponse<T> successList(List<T> items, Integer total) {
        BaseListResponse<T> response = new BaseListResponse<>();
        response.setSuccess(items, total);
        return response;
    }

    public static BaseResponse error(int code, String msg) {
        BaseResponse baseResponse = new BaseResponse();
        baseResponse.setSuccess(false);
        ErrorResponse error = new ErrorResponse();
        error.setCode(code);
        error.setMessage(msg);
        baseResponse.setError(error);
        return baseResponse;
    }

    public static BaseResponse error(int code, String msg, List<ErrorDetail> errors) {
        BaseResponse baseResponse = new BaseResponse();
        baseResponse.setSuccess(false);
        ErrorResponse error = new ErrorResponse();
        error.setCode(code);
        error.setMessage(msg);
        error.setErrors(errors);
        baseResponse.setError(error);
        return baseResponse;
    }
    public static BaseResponse successMessage(String message) {
        BaseResponse baseResponse = new BaseResponse();
        baseResponse.setSuccess(true);
        return baseResponse;
    }


}
