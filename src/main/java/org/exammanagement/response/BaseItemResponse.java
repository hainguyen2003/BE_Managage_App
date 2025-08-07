package org.exammanagement.response;

import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class BaseItemResponse<T> extends BaseResponse {
    private T data;

    public void setSuccess(T data) {
        super.setSuccess(true);
        this.data = data;
    }
}
