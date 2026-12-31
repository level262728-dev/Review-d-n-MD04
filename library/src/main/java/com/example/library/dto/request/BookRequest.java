package com.example.library.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookRequest {

    @NotBlank(message = "Tên sách không được để trống")
    @Size(max = 200, message = "Tên sách tối đa 200 ký tự")
    private String title;

    @NotBlank(message = "Tác giả không được để trống")
    @Size(max = 100, message = "Tác giả tối đa 100 ký tự")
    private String author;

    @Pattern(regexp = "^$|(\\d{10}|\\d{13})$", message = "ISBN phải gồm 10 hoặc 13 chữ số")
    private String isbn;

    @Size(max = 100, message = "Nhà xuất bản tối đa 100 ký tự")
    private String publisher;

    @Min(value = 1900, message = "Năm xuất bản không hợp lệ")
    @Max(value = 2100, message = "Năm xuất bản không hợp lệ")
    private Integer publishYear;

    @NotNull(message = "Giá phải lớn hơn hoặc bằng 0")
    @DecimalMin(value = "0.0", inclusive = true, message = "Giá phải lớn hơn hoặc bằng 0")
    private BigDecimal price;

    @NotNull(message = "Số lượng phải lớn hơn hoặc bằng 0")
    @Min(value = 0, message = "Số lượng phải lớn hơn hoặc bằng 0")
    private Integer quantity;
}