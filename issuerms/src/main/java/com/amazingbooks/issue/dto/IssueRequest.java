package com.amazingbooks.issue.dto;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class IssueRequest {

    @NotBlank
    private String isbn;

    @NotBlank
    private String custId;

    @Min(1)
    private int noOfCopies;
}
