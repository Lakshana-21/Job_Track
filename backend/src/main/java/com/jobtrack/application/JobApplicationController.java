package com.jobtrack.application;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.EnumMap;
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
    public JobApplication create(@Valid @RequestBody JobApplication application) {
        application.setStatus(application.getStatus() == null ? ApplicationStatus.APPLIED : application.getStatus());
        return repository.save(application);
    }

    @PutMapping("/{id}")
    public JobApplication update(@PathVariable Long id, @Valid @RequestBody JobApplication input) {
        JobApplication current = get(id);
        current.setCompany(input.getCompany());
        current.setRole(input.getRole());
        current.setLocation(input.getLocation());
        current.setStatus(input.getStatus());
        current.setAppliedDate(input.getAppliedDate());
        current.setNotes(input.getNotes());
        return repository.save(current);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        if (!repository.existsById(id)) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Application not found");
        repository.deleteById(id);
    }

    @GetMapping("/dashboard")
    public Map<String, Long> dashboard() {
        Map<String, Long> counts = new EnumMap<>(ApplicationStatus.class);
        for (ApplicationStatus status : ApplicationStatus.values()) counts.put(status.name(), repository.countByStatus(status));
        counts.put("TOTAL", repository.count());
        return counts;
    }
}
