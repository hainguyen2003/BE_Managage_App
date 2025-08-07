package org.exammanagement.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Data
public class BaseListResponse<T> extends BaseResponse {
    private DataList<T> data;

    public void setSuccess(List<T> items, Integer total) {
        super.setSuccess(true);
        this.data = new DataList<>(items, total);
    }

    @Data
    @AllArgsConstructor
    public static class DataList<T> {
        private List<T> items;
        private Integer total;
    }
}
