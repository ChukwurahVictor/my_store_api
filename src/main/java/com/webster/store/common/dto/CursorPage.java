package com.webster.store.common.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class CursorPage<T> {
    private List<T> items;
    private String nextCursor;
    private boolean hasNext;
    private int size;
}
