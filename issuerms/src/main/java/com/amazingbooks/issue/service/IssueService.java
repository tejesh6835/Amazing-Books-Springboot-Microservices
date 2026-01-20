package com.amazingbooks.issue.service;

import com.amazingbooks.issue.client.BookClient;
import com.amazingbooks.issue.dto.BookDto;
import com.amazingbooks.issue.model.IssueRecord;
import com.amazingbooks.issue.repo.IssueRepository;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;

@Service
public class IssueService {

    private final IssueRepository repo;
    private final BookClient bookClient;

    public IssueService(IssueRepository repo, BookClient bookClient) {
        this.repo = repo;
        this.bookClient = bookClient;
    }

    @Autowired
    @Lazy
    private IssueService self;

    public List<IssueRecord> list() {
        List<IssueRecord> issues = repo.findAll();

        if (issues.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "No issues found"
            );
        }

        return issues;
    }

    @Transactional
    public IssueRecord issue(String isbn, String custId, int copies) {

        if (copies <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "copies must be greater than 0"
            );
        }

        BookDto book = self.getBook(isbn);

        int available = book.getTotalCopies() - book.getIssuedCopies();
        if (copies > available) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Not enough copies. Available=" + available
            );
        }

        IssueRecord record = IssueRecord.builder()
                .isbn(isbn)
                .custId(custId)
                .noOfCopies(copies)
                .createdAt(LocalDateTime.now())
                .build();

        repo.save(record);
        self.issueRemote(isbn, copies);

        return record;
    }

    @Transactional
    public void cancel(long id) {
        IssueRecord r = repo.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Issue not found: " + id
                        )
                );

        repo.delete(r);
        self.returnRemote(r.getIsbn(), r.getNoOfCopies());
    }

    @CircuitBreaker(name = "bookms", fallbackMethod = "getBookFallback")
    @Retry(name = "bookms")
    public BookDto getBook(String isbn) {
        try {
            return bookClient.getBook(isbn);
        } catch (ResponseStatusException ex) {
            throw ex;
        } catch (feign.RetryableException ex) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Book service is currently unavailable. Please try again later."
            );
        } catch (Exception ex) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Book service is currently unavailable. Please try again later."
            );
        }
    }

    @CircuitBreaker(name = "bookms", fallbackMethod = "issueRemoteFallback")
    @Retry(name = "bookms")
    public void issueRemote(String isbn, int copies) {
        try {
            bookClient.issueCopies(isbn, copies);
        } catch (ResponseStatusException ex) {
            throw ex;
        } catch (feign.RetryableException ex) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Book service is currently unavailable. Please try again later."
            );
        } catch (Exception ex) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Book service is currently unavailable. Please try again later."
            );
        }
    }

    @CircuitBreaker(name = "bookms", fallbackMethod = "returnRemoteFallback")
    @Retry(name = "bookms")
    public void returnRemote(String isbn, int copies) {
        try {
            bookClient.returnCopies(isbn, copies);
        } catch (ResponseStatusException ex) {
            throw ex;
        } catch (feign.RetryableException ex) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Book service is currently unavailable. Please try again later."
            );
        } catch (Exception ex) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Book service is currently unavailable. Please try again later."
            );
        }
    }

    public List<IssueRecord> getIssuesByCustomer(String custId) {

        List<IssueRecord> issues = repo.findByCustId(custId);

        if (issues.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "No issues found for customer: " + custId
            );
        }

        return issues;
    }

    @Transactional
    public void deleteIssuesByBook(String isbn) {
        List<IssueRecord> issues = repo.findByIsbn(isbn);

        if (issues.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "No issues found for book: " + isbn
            );
        }

        int totalCopies = issues.stream()
                .mapToInt(IssueRecord::getNoOfCopies)
                .sum();

        repo.deleteAll(issues);

        if (totalCopies > 0) {
            self.returnRemote(isbn, totalCopies);
        }
    }

    @Transactional
    public void deleteIssueById(Long issueId) {
        IssueRecord issue = repo.findById(issueId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Issue not found"
                        )
                );

        repo.delete(issue);
        self.returnRemote(issue.getIsbn(), issue.getNoOfCopies());
    }

    @Transactional
    public void deleteIssuesByCustomer(String custId) {

        List<IssueRecord> issues = repo.findByCustId(custId);

        if (issues.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "No issues found for customer: " + custId
            );
        }

        issues.stream()
                .collect(java.util.stream.Collectors.groupingBy(
                        IssueRecord::getIsbn,
                        java.util.stream.Collectors.summingInt(IssueRecord::getNoOfCopies)
                ))
                .forEach((bookIsbn, copies) -> self.returnRemote(bookIsbn, copies));

        repo.deleteAll(issues);
    }

    private BookDto getBookFallback(String isbn, Throwable ex) {
        throw new ResponseStatusException(
                HttpStatus.SERVICE_UNAVAILABLE,
                "Book service is currently unavailable. Please try again later."
        );
    }

    private void issueRemoteFallback(String isbn, int copies, Throwable ex) {
        throw new ResponseStatusException(
                HttpStatus.SERVICE_UNAVAILABLE,
                "Book service is currently unavailable. Please try again later."
        );
    }

    private void returnRemoteFallback(String isbn, int copies, Throwable ex) {
        throw new ResponseStatusException(
                HttpStatus.SERVICE_UNAVAILABLE,
                "Book service is currently unavailable. Please try again later."
        );
    }

}
