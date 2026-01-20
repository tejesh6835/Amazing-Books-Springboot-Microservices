package com.amazingbooks.issue.api;

import com.amazingbooks.issue.dto.IssueRequest;
import com.amazingbooks.issue.model.IssueRecord;
import com.amazingbooks.issue.service.IssueService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import java.util.Map;
import javax.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/issues")
@Tag(name = "Issue Management", description = "APIs for issuing, listing, and managing book issues")
public class IssueController {

    private final IssueService service;

    public IssueController(IssueService service) {
        this.service = service;
    }

    @Operation(
            summary = "Get all issued books",
            description = "Returns a list of all book issue records"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Issues retrieved successfully")
    })
    @GetMapping
    public List<IssueRecord> list() {
        return service.list();
    }

    @Operation(
            summary = "Issue a book",
            description = "Issues a book to a customer after validating availability"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Book issued successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request or insufficient copies"),
            @ApiResponse(responseCode = "404", description = "Book not found"),
            @ApiResponse(responseCode = "500", description = "Book service unavailable")
    })
    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping
    public IssueRecord issue(
            @Valid
            @RequestBody
            @Parameter(description = "Issue request payload", required = true)
            IssueRequest req) {

        return service.issue(
                req.getIsbn(),
                req.getCustId(),
                req.getNoOfCopies()
        );
    }

    @Operation(
            summary = "Cancel an issue",
            description = "Cancels an issued book using issue ID"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Issue cancelled successfully"),
            @ApiResponse(responseCode = "404", description = "Issue not found")
    })
    @DeleteMapping
    public Map<String, Object> cancel(
            @RequestParam
            @Parameter(description = "Issue ID to cancel", required = true)
            long id) {

        service.cancel(id);
        return Map.of("status", "CANCELLED", "id", id);
    }

    @Operation(
            summary = "Get issues by customer",
            description = "Returns all issues associated with a customer ID"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Customer issues retrieved successfully")
    })
    @GetMapping("/customer/{custId}")
    public List<IssueRecord> getByCustomer(
            @PathVariable
            @Parameter(description = "Customer ID", required = true)
            String custId) {

        return service.getIssuesByCustomer(custId);
    }

    @Operation(
            summary = "Delete all issues for a book",
            description = "Deletes all issue records associated with a given ISBN"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Issues deleted successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid ISBN")
    })
    @DeleteMapping("/book/{isbn}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteIssuesByBook(
            @PathVariable
            @Parameter(description = "Book ISBN", required = true)
            String isbn) {

        service.deleteIssuesByBook(isbn);
    }

    @Operation(
            summary = "Delete issue by ID",
            description = "Deletes a single issue record using issue ID"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Issue deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Issue not found")
    })
    @DeleteMapping("/{issueId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteIssueById(
            @PathVariable
            @Parameter(description = "Issue ID", required = true)
            Long issueId) {

        service.deleteIssueById(issueId);
    }

    @DeleteMapping("/customer/{custId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteIssuesByCustomer(@PathVariable String custId) {
        service.deleteIssuesByCustomer(custId);
    }

}
