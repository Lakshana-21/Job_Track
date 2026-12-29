package com.jobtrack.application;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/applications")
@CrossOrigin(origins = {"http://localhost:5173", "http://127.0.0.1:5173"})
public class JobApplicationController {
    private final JobApplicationRepository repository;

    public JobApplicationController(JobApplicationRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<JobApplication> list(@RequestParam(required = false) String search,
                                     @RequestParam(required = false) ApplicationStatus status) {
        if (search != null && !search.isBlank()) {
            return repository.findByCompanyContainingIgnoreCaseOrRoleContainingIgnoreCaseOrderByAppliedDateDesc(search.trim(), search.trim())
                    .stream().filter(a -> status == null || a.getStatus() == status).toList();
        }
        return status == null ? repository.findAllByOrderByAppliedDateDesc()
                : repository.findByStatusOrderByAppliedDateDesc(status);
    }

    @GetMapping("/{id}")
    public JobApplication get(@PathVariable Long id) {
        return repository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Application not found"));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public JobApplication create(@Valid @RequestBody JobApplicationRequest request) {
        return repository.save(toEntity(request));
    }

    @PutMapping("/{id}")
    public JobApplication update(@PathVariable Long id, @Valid @RequestBody JobApplicationRequest request) {
        JobApplication current = get(id);
        current.setCompany(request.company());
        current.setRole(request.role());
        current.setLocation(request.location());
        current.setStatus(request.status());
        current.setAppliedDate(request.appliedDate());
        current.setNotes(request.notes());
        return repository.save(current);
    }

    private JobApplication toEntity(JobApplicationRequest request) {
        JobApplication application = new JobApplication();
        application.setCompany(request.company());
        application.setRole(request.role());
        application.setLocation(request.location());
        application.setStatus(request.status());
        application.setAppliedDate(request.appliedDate());
        application.setNotes(request.notes());
        return application;
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        if (!repository.existsById(id)) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Application not found");
        repository.deleteById(id);
    }

    @GetMapping("/dashboard")
    public Map<String, Long> dashboard() {
        Map<String, Long> counts = new LinkedHashMap<>();
        for (ApplicationStatus status : ApplicationStatus.values()) counts.put(status.name(), repository.countByStatus(status));
        counts.put("TOTAL", repository.count());
        return counts;
    }
}
